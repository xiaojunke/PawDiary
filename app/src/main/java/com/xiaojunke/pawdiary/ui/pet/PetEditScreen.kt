package com.xiaojunke.pawdiary.ui.pet

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.data.model.Pet
import com.xiaojunke.pawdiary.ui.components.PetAvatar
import com.xiaojunke.pawdiary.ui.components.SelectChip
import com.xiaojunke.pawdiary.util.ImageStore

/**
 * 宠物档案编辑页（新增 / 编辑共用）：
 * 头像优先相册选图（PickVisualMedia 不需要存储权限），也支持拍照（TakePicture + FileProvider）；
 * 相机不可用或拍照失败时回退到相册选择。保存前校验名字非空、生日格式合法。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetEditScreen(
    petId: Long,
    onBack: () -> Unit,
    vm: PetEditViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var pendingCameraPath by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(petId) { vm.load(petId) }
    LaunchedEffect(state.saved, state.deleted) {
        if (state.saved || state.deleted) onBack()
    }

    // 相册选图：系统照片选择器，免存储权限
    val albumLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) vm.setAvatarFromUri(uri)
    }

    fun pickFromAlbum() {
        albumLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    // 拍照：输出到 FileProvider 提供的 content:// Uri
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val path = pendingCameraPath
        pendingCameraPath = null
        if (success && path != null) {
            vm.setAvatarFromCamera(path)
        } else {
            Toast.makeText(context, context.getString(R.string.pet_photo_cancelled), Toast.LENGTH_SHORT).show()
        }
    }

    fun takePhoto() {
        try {
            val file = ImageStore.newAvatarFile(context, "pet")
            pendingCameraPath = file.absolutePath
            cameraLauncher.launch(ImageStore.toFileProviderUri(context, file))
        } catch (e: Exception) {
            // 模拟器或设备没有相机应用：回退相册
            pendingCameraPath = null
            Toast.makeText(context, context.getString(R.string.pet_camera_fallback), Toast.LENGTH_SHORT).show()
            pickFromAlbum()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (state.isEdit) R.string.pet_edit_title else R.string.pet_add_title
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (state.loading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.avatarBusy) {
                CircularProgressIndicator(modifier = Modifier.size(40.dp), strokeWidth = 3.dp)
            } else {
                PetAvatar(path = state.avatar, size = 96.dp)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                OutlinedButton(onClick = { pickFromAlbum() }) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(stringResource(R.string.pet_pick_album), modifier = Modifier.padding(start = 6.dp))
                }
                OutlinedButton(onClick = { takePhoto() }) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(stringResource(R.string.pet_take_photo), modifier = Modifier.padding(start = 6.dp))
                }
            }
            Text(
                text = stringResource(R.string.pet_avatar_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(top = 6.dp)
            )

            OutlinedTextField(
                value = state.name,
                onValueChange = { vm.setName(it) },
                label = { Text(stringResource(R.string.pet_name)) },
                singleLine = true,
                isError = state.error == PetEditViewModel.FormError.NAME_EMPTY,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
            if (state.error == PetEditViewModel.FormError.NAME_EMPTY) {
                Text(
                    text = stringResource(R.string.pet_error_name_empty),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            FieldLabel(stringResource(R.string.pet_species))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SelectChip(stringResource(R.string.pet_species_cat), state.species == Pet.SPECIES_CAT, { vm.setSpecies(Pet.SPECIES_CAT) })
                SelectChip(stringResource(R.string.pet_species_dog), state.species == Pet.SPECIES_DOG, { vm.setSpecies(Pet.SPECIES_DOG) })
                SelectChip(stringResource(R.string.pet_species_other), state.species == Pet.SPECIES_OTHER, { vm.setSpecies(Pet.SPECIES_OTHER) })
            }

            OutlinedTextField(
                value = state.breed,
                onValueChange = { vm.setBreed(it) },
                label = { Text(stringResource(R.string.pet_breed)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            FieldLabel(stringResource(R.string.pet_gender))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SelectChip(stringResource(R.string.pet_gender_unknown), state.gender == Pet.GENDER_UNKNOWN, { vm.setGender(Pet.GENDER_UNKNOWN) })
                SelectChip(stringResource(R.string.pet_gender_male), state.gender == Pet.GENDER_MALE, { vm.setGender(Pet.GENDER_MALE) })
                SelectChip(stringResource(R.string.pet_gender_female), state.gender == Pet.GENDER_FEMALE, { vm.setGender(Pet.GENDER_FEMALE) })
            }

            OutlinedTextField(
                value = state.birthday,
                onValueChange = { vm.setBirthday(it) },
                label = { Text(stringResource(R.string.pet_birthday)) },
                placeholder = { Text("2019-05-01") },
                singleLine = true,
                isError = state.error == PetEditViewModel.FormError.BIRTHDAY_INVALID,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
            if (state.error == PetEditViewModel.FormError.BIRTHDAY_INVALID) {
                Text(
                    text = stringResource(R.string.pet_error_birthday),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            Button(
                onClick = { vm.save() },
                enabled = !state.saving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp)
            ) {
                Text(stringResource(R.string.common_save))
            }

            if (state.isEdit) {
                TextButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.pet_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.pet_delete_confirm_title)) },
            text = { Text(stringResource(R.string.pet_delete_confirm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    vm.delete()
                }) {
                    Text(stringResource(R.string.common_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 4.dp)
    )
}
