package com.xiaojunke.pawdiary.data.repo

import com.xiaojunke.pawdiary.data.local.ExpenseDao
import com.xiaojunke.pawdiary.data.local.WeightDao
import com.xiaojunke.pawdiary.data.model.ExpenseRecord
import com.xiaojunke.pawdiary.data.model.WeightRecord

/** 健康页的体重与开销记录。列表排序规则在 DAO：体重升序（画图用），开销倒序（看最新）。 */
class HealthRepository(
    private val weightDao: WeightDao,
    private val expenseDao: ExpenseDao
) {

    fun weights(petId: Long): List<WeightRecord> = weightDao.listByPet(petId)

    fun latestWeight(petId: Long): WeightRecord? = weightDao.latest(petId)

    fun addWeight(record: WeightRecord): Long = weightDao.insert(record)

    fun deleteWeight(id: Long): Int = weightDao.delete(id)

    fun expenses(petId: Long): List<ExpenseRecord> = expenseDao.listByPet(petId)

    fun addExpense(record: ExpenseRecord): Long = expenseDao.insert(record)

    fun deleteExpense(id: Long): Int = expenseDao.delete(id)
}
