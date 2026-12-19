package com.xiaojunke.pawdiary.data.model

/**
 * 开销记录（元）。
 * [category]：1 主粮零食 / 2 医疗保健 / 3 用品玩具 / 4 洗护美容 / 5 其他。
 */
data class ExpenseRecord(
    val id: Long = 0L,
    val petId: Long,
    val category: Int = CATEGORY_FOOD,
    val amount: Double,
    val note: String = "",
    val spentAt: Long
) {
    companion object {
        const val CATEGORY_FOOD = 1
        const val CATEGORY_MEDICAL = 2
        const val CATEGORY_SUPPLIES = 3
        const val CATEGORY_GROOMING = 4
        const val CATEGORY_OTHER = 5

        /** 分类顺序固定，图表与下拉都按这个顺序排 */
        val CATEGORIES = intArrayOf(
            CATEGORY_FOOD, CATEGORY_MEDICAL, CATEGORY_SUPPLIES, CATEGORY_GROOMING, CATEGORY_OTHER
        )
    }
}
