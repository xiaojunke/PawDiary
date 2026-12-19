package com.xiaojunke.pawdiary.data.model

/**
 * “能不能吃”食物词条（只读预置数据）。
 * [safety]：0 禁食 / 1 慎食 / 2 安全。
 * [category] 直接存中文字符串（水果 / 蔬菜 / 肉蛋 / 谷物 / 坚果 / 饮品 / 零食 / 其他），
 * 英文界面展示时用映射表转换，避免数据库里存两份。
 */
data class Food(
    val id: Long = 0L,
    val name: String,
    val alias: String = "",
    val category: String = "",
    val safety: Int = SAFETY_CAUTION,
    val summary: String = "",
    val detail: String = ""
) {
    companion object {
        const val SAFETY_FORBIDDEN = 0
        const val SAFETY_CAUTION = 1
        const val SAFETY_SAFE = 2
    }
}
