package com.xiaojunke.pawdiary.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * 生日解析与年龄换算的纯函数（可单元测试）。
 * 生日为空串或格式不对时视为“没填”，不抛异常。
 */
object AgeCalc {

    private val BIRTHDAY_REGEX = Regex("^\\d{4}[-/.]\\d{1,2}[-/.]\\d{1,2}$")

    /**
     * 把用户输入的生日规整为 yyyy-MM-dd；非法日期（2 月 30 日等）、未来日期一律返回 null。
     */
    fun normalizeBirthday(input: String, now: Long = System.currentTimeMillis()): String? {
        val text = input.trim()
        if (!BIRTHDAY_REGEX.matches(text)) return null
        val parts = text.split('-', '/', '.')
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null

        val cal = Calendar.getInstance()
        cal.isLenient = false
        return try {
            cal.set(year, month - 1, day, 0, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
            // isLenient=false 能把 2-30 判掉；再确认回读一致
            if (cal.get(Calendar.YEAR) != year ||
                cal.get(Calendar.MONTH) != month - 1 ||
                cal.get(Calendar.DAY_OF_MONTH) != day
            ) return null
            if (cal.timeInMillis > now) return null
            String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 按生日算到 now 的整月数；生日为空、非法或晚于 now 返回 null。
     */
    fun ageInMonths(birthday: String, now: Long = System.currentTimeMillis()): Int? {
        val text = birthday.trim()
        if (text.isEmpty()) return null
        val parts = text.split('-')
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null

        val cal = Calendar.getInstance()
        cal.timeInMillis = now
        val nowY = cal.get(Calendar.YEAR)
        val nowM = cal.get(Calendar.MONTH) + 1
        val nowD = cal.get(Calendar.DAY_OF_MONTH)

        var months = (nowY - y) * 12 + (nowM - m)
        if (nowD < d) months -= 1
        if (months < 0) return null
        return months
    }

    /** 整月数拆成（岁, 月），如 26 个月 → (2, 2) */
    fun splitAge(months: Int): Pair<Int, Int> = months / 12 to months % 12
}
