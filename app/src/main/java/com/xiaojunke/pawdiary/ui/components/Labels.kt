package com.xiaojunke.pawdiary.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.data.model.ExpenseRecord
import com.xiaojunke.pawdiary.data.model.Food
import com.xiaojunke.pawdiary.data.model.Pet
import com.xiaojunke.pawdiary.data.model.Reminder
import com.xiaojunke.pawdiary.util.AgeCalc
import com.xiaojunke.pawdiary.util.DateUtils

/**
 * 枚举值 → 本地化文案的统一映射。
 * 数据库里存的是数字或中文分类键，界面文案全部走 strings.xml，中英文切换后自动跟着变。
 */

@Composable
fun speciesText(species: Int): String = when (species) {
    Pet.SPECIES_CAT -> stringResource(R.string.pet_species_cat)
    Pet.SPECIES_DOG -> stringResource(R.string.pet_species_dog)
    else -> stringResource(R.string.pet_species_other)
}

@Composable
fun genderText(gender: Int): String = when (gender) {
    Pet.GENDER_MALE -> stringResource(R.string.pet_gender_male)
    Pet.GENDER_FEMALE -> stringResource(R.string.pet_gender_female)
    else -> stringResource(R.string.pet_gender_unknown)
}

@Composable
fun reminderTypeText(type: Int): String = when (type) {
    Reminder.TYPE_VACCINE -> stringResource(R.string.remind_type_vaccine)
    Reminder.TYPE_DEWORM -> stringResource(R.string.remind_type_deworm)
    else -> stringResource(R.string.remind_type_other)
}

/** 到期日文案：已逾期 N 天 / 今天 / 还有 N 天 */
@Composable
fun dueText(dueAt: Long, now: Long = System.currentTimeMillis()): String {
    val days = DateUtils.dueDays(dueAt, now)
    return when {
        days < 0 -> stringResource(R.string.remind_overdue_days, -days)
        days == 0 -> stringResource(R.string.remind_due_today)
        else -> stringResource(R.string.remind_due_in_days, days)
    }
}

@Composable
fun expenseCategoryText(category: Int): String = when (category) {
    ExpenseRecord.CATEGORY_FOOD -> stringResource(R.string.expense_cat_food)
    ExpenseRecord.CATEGORY_MEDICAL -> stringResource(R.string.expense_cat_medical)
    ExpenseRecord.CATEGORY_SUPPLIES -> stringResource(R.string.expense_cat_supplies)
    ExpenseRecord.CATEGORY_GROOMING -> stringResource(R.string.expense_cat_grooming)
    else -> stringResource(R.string.expense_cat_other)
}

/** 食物分类：库里存中文分类名，英文界面用映射表显示英文 */
@Composable
fun foodCategoryText(category: String): String = when (category) {
    "水果" -> stringResource(R.string.food_cat_fruit)
    "蔬菜" -> stringResource(R.string.food_cat_vegetable)
    "肉蛋" -> stringResource(R.string.food_cat_meat)
    "谷物" -> stringResource(R.string.food_cat_grain)
    "坚果" -> stringResource(R.string.food_cat_nut)
    "饮品" -> stringResource(R.string.food_cat_drink)
    "零食" -> stringResource(R.string.food_cat_snack)
    else -> stringResource(R.string.food_cat_other)
}

@Composable
fun safetyText(safety: Int): String = when (safety) {
    Food.SAFETY_FORBIDDEN -> stringResource(R.string.food_safety_forbidden)
    Food.SAFETY_CAUTION -> stringResource(R.string.food_safety_caution)
    else -> stringResource(R.string.food_safety_safe)
}

/** 安全等级配色：禁食红 / 慎食橙 / 安全绿 */
fun safetyColor(safety: Int): Color = when (safety) {
    Food.SAFETY_FORBIDDEN -> Color(0xFFD93025)
    Food.SAFETY_CAUTION -> Color(0xFFE08600)
    else -> Color(0xFF2E8B57)
}

/** 生日 → 年龄文案；没填或格式不对返回 null（界面就不显示年龄） */
@Composable
fun ageText(birthday: String): String? {
    val months = AgeCalc.ageInMonths(birthday) ?: return null
    val (years, restMonths) = AgeCalc.splitAge(months)
    return when {
        years == 0 && restMonths == 0 -> stringResource(R.string.pet_age_lt_month)
        years == 0 -> stringResource(R.string.pet_age_months, restMonths)
        else -> stringResource(R.string.pet_age_years_months, years, restMonths)
    }
}
