package com.xiaojunke.pawdiary.util

import com.xiaojunke.pawdiary.data.model.ExpenseRecord
import com.xiaojunke.pawdiary.data.model.WeightRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** StatsCalculator 纯函数测试：开销区间汇总、分类占比、体重趋势。 */
class StatsCalculatorTest {

    private fun expense(category: Int, amount: Double, time: Long) =
        ExpenseRecord(petId = 1L, category = category, amount = amount, spentAt = time)

    private fun weight(value: Double, time: Long) =
        WeightRecord(petId = 1L, weight = value, recordedAt = time)

    @Test
    fun summarizeExpenses_onlyCountsRecordsInRange() {
        val records = listOf(
            expense(ExpenseRecord.CATEGORY_FOOD, 12.5, 1000L),
            expense(ExpenseRecord.CATEGORY_FOOD, 7.5, 2000L),
            expense(ExpenseRecord.CATEGORY_MEDICAL, 30.0, 3000L),
            expense(ExpenseRecord.CATEGORY_MEDICAL, 99.0, 4000L), // 不在区间内
            expense(ExpenseRecord.CATEGORY_OTHER, 0.0, 1500L)      // 金额为 0 不计
        )
        val summary = StatsCalculator.summarizeExpenses(records, start = 500L, end = 3500L)
        assertEquals(50.0, summary.total, 0.0001)
        assertEquals(20.0, summary.byCategory[ExpenseRecord.CATEGORY_FOOD]!!, 0.0001)
        assertEquals(30.0, summary.byCategory[ExpenseRecord.CATEGORY_MEDICAL]!!, 0.0001)
        assertNull(summary.byCategory[ExpenseRecord.CATEGORY_OTHER])
        assertEquals(0.4f, summary.ratio(ExpenseRecord.CATEGORY_FOOD), 0.0001f)
        assertEquals(0.6f, summary.ratio(ExpenseRecord.CATEGORY_MEDICAL), 0.0001f)
    }

    @Test
    fun summarizeExpenses_ratioIsZeroWhenTotalIsZero() {
        val summary = StatsCalculator.summarizeExpenses(emptyList(), 0L, 1000L)
        assertEquals(0.0, summary.total, 0.0001)
        assertEquals(0f, summary.ratio(ExpenseRecord.CATEGORY_FOOD), 0.0001f)
    }

    @Test
    fun summarizeExpenses_roundsToTwoDecimals() {
        val records = listOf(
            expense(ExpenseRecord.CATEGORY_FOOD, 0.1, 1L),
            expense(ExpenseRecord.CATEGORY_FOOD, 0.2, 2L)
        )
        val summary = StatsCalculator.summarizeExpenses(records, 0L, 10L)
        assertEquals(0.3, summary.total, 0.0001)
    }

    @Test
    fun weightTrend_computesDeltaFromLastTwo() {
        val records = listOf(weight(4.0, 1L), weight(4.2, 2L), weight(4.1, 3L))
        val trend = StatsCalculator.weightTrend(records)
        assertEquals(4.1, trend.latest!!.weight, 0.0001)
        assertEquals(-0.1, trend.delta!!, 0.0001)
        assertEquals("-0.1", trend.deltaText())

        val single = StatsCalculator.weightTrend(listOf(weight(5.0, 1L)))
        assertNull(single.delta)
        assertNull(single.deltaText())

        val empty = StatsCalculator.weightTrend(emptyList())
        assertNull(empty.latest)
    }
}
