package com.xiaojunke.pawdiary.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.xiaojunke.pawdiary.data.model.ExpenseRecord
import com.xiaojunke.pawdiary.data.model.WeightRecord

/**
 * 图表全部用 Compose Canvas 自绘，不引第三方图表库：
 * - 体重折线图：按记录顺序画折线 + 数据点，只有一条记录时只画一个点；
 * - 开销分类条：总量轨道 + 按占比填充的圆角条；
 * - 开销环形图：按分类占比画圆弧，中间留空。
 */

@Composable
fun WeightLineChart(
    records: List<WeightRecord>,
    modifier: Modifier = Modifier
) {
    if (records.isEmpty()) return
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val fillColor = lineColor.copy(alpha = 0.12f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        val w = size.width
        val h = size.height
        val padH = 14.dp.toPx()
        val padV = 14.dp.toPx()

        // 三条横向参考线
        for (i in 0..2) {
            val y = padV + (h - 2 * padV) * i / 2f
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
        }

        val minValue = records.minOf { it.weight }
        val maxValue = records.maxOf { it.weight }
        val span = maxValue - minValue
        val range = if (span < 0.2) 0.6 else span
        val low = minValue - range * 0.2
        val high = maxValue + range * 0.2

        fun xOf(index: Int): Float =
            if (records.size == 1) w / 2f else padH + (w - 2 * padH) * index / (records.size - 1).toFloat()

        fun yOf(value: Double): Float =
            (h - padV - ((value - low) / (high - low)).toFloat() * (h - 2 * padV))

        if (records.size > 1) {
            val line = Path()
            records.forEachIndexed { index, record ->
                val x = xOf(index)
                val y = yOf(record.weight)
                if (index == 0) line.moveTo(x, y) else line.lineTo(x, y)
            }
            val fill = Path().apply {
                addPath(line)
                lineTo(xOf(records.lastIndex), h - padV)
                lineTo(xOf(0), h - padV)
                close()
            }
            drawPath(fill, fillColor)
            drawPath(
                line, lineColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        records.forEachIndexed { index, record ->
            drawCircle(
                color = lineColor,
                radius = if (index == records.lastIndex) 5.dp.toPx() else 3.5.dp.toPx(),
                center = Offset(xOf(index), yOf(record.weight))
            )
        }
    }
}

@Composable
fun CategoryBar(
    ratio: Float,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val radius = size.height / 2f
        drawRoundRect(trackColor, cornerRadius = CornerRadius(radius, radius))
        val safeRatio = ratio.coerceIn(0f, 1f)
        if (safeRatio > 0f) {
            drawRoundRect(
                color = color,
                size = Size(size.width * safeRatio.coerceAtLeast(0.04f), size.height),
                cornerRadius = CornerRadius(radius, radius)
            )
        }
    }
}

@Composable
fun ExpenseDonut(
    slices: List<Pair<Color, Float>>,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Canvas(
        modifier = modifier
            .size(132.dp)
    ) {
        val stroke = 20.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        var start = -90f
        for ((color, value) in slices) {
            val sweep = 360f * value
            if (sweep > 0.5f) {
                drawArc(
                    color = color,
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Butt)
                )
            }
            start += sweep
        }
    }
}

/** 分类配色：固定 5 个颜色对应 5 个开销分类 */
val ExpenseColors: List<Color> = listOf(
    Color(0xFFE8633C),
    Color(0xFFF2A541),
    Color(0xFF5B8DEF),
    Color(0xFF2E8B57),
    Color(0xFF8E7CC3)
)

fun expenseColor(category: Int): Color {
    val index = ExpenseRecord.CATEGORIES.indexOf(category).let { if (it < 0) 4 else it }
    return ExpenseColors[index % ExpenseColors.size]
}
