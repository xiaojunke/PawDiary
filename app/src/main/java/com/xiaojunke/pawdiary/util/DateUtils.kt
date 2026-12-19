package com.xiaojunke.pawdiary.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 日期时间与“到期日”换算的纯函数集合（不依赖 Android，方便单元测试）。
 * 约定：日期字符串统一 yyyy-MM-dd，时间字符串 HH:mm，时间戳单位毫秒。
 */
object DateUtils {

    private const val PATTERN_DATE = "yyyy-MM-dd"
    private const val PATTERN_DATE_TIME = "yyyy-MM-dd HH:mm"
    const val DAY_MS = 24L * 60 * 60 * 1000

    fun today(now: Long = System.currentTimeMillis()): String = formatDate(now)

    fun formatDate(ms: Long): String =
        SimpleDateFormat(PATTERN_DATE, Locale.US).format(Date(ms))

    fun formatDateTime(ms: Long): String =
        SimpleDateFormat(PATTERN_DATE_TIME, Locale.US).format(Date(ms))

    fun formatTime(ms: Long): String =
        SimpleDateFormat("HH:mm", Locale.US).format(Date(ms))

    /** 显示给用户看的简短时间：今天只显示 HH:mm，其它显示 MM-dd HH:mm */
    fun formatSmart(ms: Long, now: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("MM-dd HH:mm", Locale.US)
        return sdf.format(Date(ms))
    }

    /** 解析日期 + 时间为时间戳；格式不对或日期不存在返回 null */
    fun parseDateTime(date: String, time: String): Long? {
        val text = "${date.trim()} ${time.trim()}"
        return try {
            val sdf = SimpleDateFormat(PATTERN_DATE_TIME, Locale.US)
            sdf.isLenient = false
            sdf.parse(text)?.time
        } catch (e: Exception) {
            null
        }
    }

    /** 某时间戳所在自然日的 0 点 */
    fun startOfDay(ms: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = ms
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * 到期日与今天相差的自然日数：
     * 负数 = 已逾期 N 天，0 = 今天，正数 = 还有 N 天。
     */
    fun dueDays(dueAt: Long, now: Long = System.currentTimeMillis()): Int {
        val diff = startOfDay(dueAt) - startOfDay(now)
        return Math.floorDiv(diff, DAY_MS).toInt()
    }

    /** 今天 00:00 到明天 00:00 的时间戳范围 [start, end) */
    fun todayRange(now: Long = System.currentTimeMillis()): LongRange {
        val start = startOfDay(now)
        return start until start + DAY_MS
    }

    /** 本月 1 日 00:00 到下月 1 日 00:00 的时间戳范围 [start, end) */
    fun monthRange(now: Long = System.currentTimeMillis()): LongRange {
        val cal = Calendar.getInstance()
        cal.timeInMillis = now
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        return start until cal.timeInMillis
    }
}
