package com.xiaojunke.pawdiary.util

import com.xiaojunke.pawdiary.data.model.ExpenseRecord
import com.xiaojunke.pawdiary.data.model.WeightRecord
import java.util.Locale

/**
 * 体重 / 开销统计的纯函数（不依赖 Android，可单元测试）。
 * 金额一律四舍五入到分，避免浮点误差显示成 12.300000000000001。
 */
object StatsCalculator {

    /** 某个月的开销汇总：合计 + 每个分类的金额（没花过的分类不出现在 map 里） */
    data class ExpenseSummary(
        val total: Double,
        val byCategory: Map<Int, Double>
    ) {
        /** 某分类占合计的比例 0..1，合计为 0 时返回 0 */
        fun ratio(category: Int): Float {
            if (total <= 0.0) return 0f
            val amount = byCategory[category] ?: 0.0
            return (amount / total).toFloat()
        }
    }

    /**
     * 汇总 [start, end) 区间内的开销，按分类累加。
     */
    fun summarizeExpenses(
        records: List<ExpenseRecord>,
        start: Long,
        end: Long
    ): ExpenseSummary {
        var total = 0.0
        val byCategory = LinkedHashMap<Int, Double>()
        for (record in records) {
            if (record.spentAt < start || record.spentAt >= end) continue
            if (record.amount <= 0.0) continue
            total += record.amount
            byCategory[record.category] = (byCategory[record.category] ?: 0.0) + record.amount
        }
        return ExpenseSummary(
            total = round2(total),
            byCategory = byCategory.mapValues { round2(it.value) }
        )
    }

    /** 体重趋势：最新一条、上一条、两者的差值（正数增重 / 负数减重 / null 表示不足两条） */
    data class WeightTrend(
        val latest: WeightRecord?,
        val previous: WeightRecord?,
        val delta: Double?
    ) {
        fun deltaText(): String? {
            val d = delta ?: return null
            val sign = if (d > 0) "+" else ""
            return sign + String.format(Locale.US, "%.1f", d)
        }
    }

    /**
     * 传入的记录按 recordedAt 升序排列（DAO 已排序）。
     */
    fun weightTrend(records: List<WeightRecord>): WeightTrend {
        if (records.isEmpty()) return WeightTrend(null, null, null)
        val latest = records.last()
        val previous = if (records.size >= 2) records[records.size - 2] else null
        val delta = previous?.let { round2(latest.weight - it.weight) }
        return WeightTrend(latest, previous, delta)
    }

    fun round2(value: Double): Double = Math.round(value * 100.0) / 100.0

    fun formatMoney(value: Double): String = String.format(Locale.US, "%.2f", value)

    fun formatWeight(value: Double): String = String.format(Locale.US, "%.1f", value)
}
