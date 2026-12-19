package com.xiaojunke.pawdiary.ui.pet

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaojunke.pawdiary.PawApplication
import com.xiaojunke.pawdiary.data.model.Pet
import com.xiaojunke.pawdiary.util.AgeCalc
import com.xiaojunke.pawdiary.util.ImageStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 宠物档案编辑 ViewModel：新增 / 编辑共用；头像支持相册选图与拍照，
 * 图片统一复制到 filesDir/avatars/ 后只把路径存进数据库。
 */
class PetEditViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as PawApplication).container

    data class PetFormState(
        val loading: Boolean = true,
        val petId: Long = 0L,
        val name: String = "",
        val species: Int = Pet.SPECIES_CAT,
        val breed: String = "",
        val gender: Int = Pet.GENDER_UNKNOWN,
        val birthday: String = "",
        val avatar: String = "",
        val error: FormError? = null,
        val saving: Boolean = false,
        val saved: Boolean = false,
        val deleted: Boolean = false,
        val avatarBusy: Boolean = false
    ) {
        val isEdit: Boolean get() = petId != 0L
    }

    enum class FormError { NAME_EMPTY, BIRTHDAY_INVALID }

    private val _state = MutableStateFlow(PetFormState())
    val state: StateFlow<PetFormState> = _state

    private var username: String = ""
    private var createdAt: Long = 0L
    private var originalAvatar: String = ""

    fun load(petId: Long) {
        viewModelScope.launch {
            val user = container.session.session.filterNotNull().first().username
            username = user
            if (petId == 0L) {
                _state.value = PetFormState(loading = false)
            } else {
                val pet = withContext(Dispatchers.IO) { container.petRepository.getPet(petId) }
                if (pet == null) {
                    _state.value = PetFormState(loading = false)
                } else {
                    createdAt = pet.createdAt
                    originalAvatar = pet.avatar
                    _state.value = PetFormState(
                        loading = false,
                        petId = pet.id,
                        name = pet.name,
                        species = pet.species,
                        breed = pet.breed,
                        gender = pet.gender,
                        birthday = pet.birthday,
                        avatar = pet.avatar
                    )
                }
            }
        }
    }

    fun setName(value: String) = _state.update { it.copy(name = value, error = null) }

    fun setSpecies(value: Int) = _state.update { it.copy(species = value) }

    fun setBreed(value: String) = _state.update { it.copy(breed = value) }

    fun setGender(value: Int) = _state.update { it.copy(gender = value) }

    fun setBirthday(value: String) = _state.update { it.copy(birthday = value, error = null) }

    /** 相册选图：复制到私有目录再更新表单 */
    fun setAvatarFromUri(uri: Uri) {
        _state.update { it.copy(avatarBusy = true) }
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) { ImageStore.copyFromUri(getApplication(), uri) }
            _state.update {
                it.copy(avatar = path ?: it.avatar, avatarBusy = false)
            }
        }
    }

    /** 拍照成功：文件已经由 FileProvider 写到该路径 */
    fun setAvatarFromCamera(path: String) {
        _state.update { it.copy(avatar = path) }
    }

    fun save() {
        val current = _state.value
        if (current.saving) return
        val name = current.name.trim()
        val birthdayInput = current.birthday.trim()

        if (name.isEmpty()) {
            _state.update { it.copy(error = FormError.NAME_EMPTY) }
            return
        }
        val normalizedBirthday = if (birthdayInput.isEmpty()) "" else {
            val normalized = AgeCalc.normalizeBirthday(birthdayInput)
            if (normalized == null) {
                _state.update { it.copy(error = FormError.BIRTHDAY_INVALID) }
                return
            }
            normalized
        }

        _state.update { it.copy(saving = true, error = null) }

        val oldAvatar = originalAvatar
        val newAvatar = current.avatar
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val pet = Pet(
                    id = current.petId,
                    username = username,
                    name = name,
                    species = current.species,
                    breed = current.breed.trim(),
                    gender = current.gender,
                    birthday = normalizedBirthday,
                    avatar = newAvatar,
                    createdAt = createdAt
                )
                container.petRepository.savePet(pet)
                // 换了头像或删了头像：旧文件清掉，避免越攒越多
                if (oldAvatar.isNotEmpty() && oldAvatar != newAvatar) {
                    ImageStore.delete(oldAvatar)
                }
            }
            _state.update { it.copy(saving = false, saved = true) }
        }
    }

    fun delete() {
        val current = _state.value
        if (current.petId == 0L) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                container.petRepository.deletePet(current.petId)
                if (current.avatar.isNotEmpty()) ImageStore.delete(current.avatar)
            }
            _state.update { it.copy(deleted = true) }
        }
    }
}
