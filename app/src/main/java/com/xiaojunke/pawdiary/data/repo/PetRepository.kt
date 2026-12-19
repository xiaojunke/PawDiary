package com.xiaojunke.pawdiary.data.repo

import com.xiaojunke.pawdiary.data.local.CareDao
import com.xiaojunke.pawdiary.data.local.ExpenseDao
import com.xiaojunke.pawdiary.data.local.PetDao
import com.xiaojunke.pawdiary.data.local.ReminderDao
import com.xiaojunke.pawdiary.data.local.WeightDao
import com.xiaojunke.pawdiary.data.model.Pet
import com.xiaojunke.pawdiary.util.DateUtils

/** 宠物档案 + 今日护理打卡。删除宠物时把它的打卡、提醒、体重、开销一起清干净。 */
class PetRepository(
    private val petDao: PetDao,
    private val careDao: CareDao,
    private val reminderDao: ReminderDao,
    private val weightDao: WeightDao,
    private val expenseDao: ExpenseDao
) {

    fun listPets(username: String): List<Pet> = petDao.listByUser(username)

    fun getPet(id: Long): Pet? = petDao.getById(id)

    /** id 为 0 视为新增；返回保存后的 id */
    fun savePet(pet: Pet): Long {
        return if (pet.id == 0L) {
            petDao.insert(pet.copy(createdAt = System.currentTimeMillis()))
        } else {
            petDao.update(pet)
            pet.id
        }
    }

    fun deletePet(id: Long) {
        careDao.deleteByPet(id)
        reminderDao.deleteByPet(id)
        weightDao.deleteByPet(id)
        expenseDao.deleteByPet(id)
        petDao.delete(id)
    }

    fun countPets(username: String): Int = petDao.countByUser(username)

    /** 某只宠物今天已经勾选过的护理项 key 集合 */
    fun todayDoneKeys(petId: Long, date: String = DateUtils.today()): Set<String> =
        careDao.doneKeys(petId, date)

    fun setCareDone(petId: Long, itemKey: String, done: Boolean, date: String = DateUtils.today()) {
        careDao.setDone(petId, itemKey, date, done)
    }
}
