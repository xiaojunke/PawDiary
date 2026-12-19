package com.xiaojunke.pawdiary.ui.navigation

/**
 * 路由集中定义在这里，避免各页面里写散落的字符串。
 * 带 {petId} 这类占位符的，跳转时用 Routes.petEdit(petId) 拼好参数。
 */
object Routes {
    const val HOME = "home"
    const val HEALTH = "health"
    const val TOOLS = "tools"
    const val MINE = "mine"

    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PET_EDIT = "petEdit?petId={petId}"
    const val REMINDER_EDIT = "reminderEdit?reminderId={reminderId}"
    const val FOODS = "foods"
    const val FOOD_DETAIL = "foodDetail/{foodId}"
    const val RADIO = "radio"

    fun petEdit(petId: Long = 0L) = "petEdit?petId=$petId"
    fun reminderEdit(reminderId: Long = 0L) = "reminderEdit?reminderId=$reminderId"
    fun foodDetail(foodId: Long) = "foodDetail/$foodId"
}
