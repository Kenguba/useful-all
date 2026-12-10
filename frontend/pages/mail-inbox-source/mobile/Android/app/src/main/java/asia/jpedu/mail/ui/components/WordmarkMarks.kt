// 字标轮换标记渲染器:按时间索引取 WORDMARK_MARKS 一款,以画廊坐标系(120x40,m 框 left=22.94/top=19/width=21.34)等比映射到实测 m 框绘制
// 数据格式见 WordmarkData.kt;渐变/描边/透明/虚线/图元级变换均按画廊 SVG 原值还原
package asia.jpedu.mail.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser

// 每 5 分钟一款,纯时钟推导(跨启动一致,重组/重绘不重置)
fun currentWordmarkIndex(nowMillis: Long): Int =
    ((nowMillis / 300_000L) % WORDMARK_MARKS.size).toInt()

private class WGrad(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val stops: List<Pair<Float, Color>>)

private class WElem(
    val kind: Char,
    val nums: FloatArray,
    val path: Path?,
    val fill: String,
    val stroke: String,
    val sw: Float,
    val cap: Char,
    val join: Char,
    val alpha: Float,
    val dash: FloatArray?,
    val tr: String
)

private class WMark(val grads: List<WGrad>, val elems: List<WElem>, val centerX: Float)

private fun parseGrads(gLine: String): List<WGrad> = if (gLine.isBlank()) emptyList() else gLine.split(';').map { g ->
    val parts = g.split(',')
    val stops = parts.drop(4).map { val kv = it.split(':'); kv[0].toFloat() to Color(("FF" + kv[1]).toLong(16).toInt()) }
    WGrad(parts[0].toFloat(), parts[1].toFloat(), parts[2].toFloat(), parts[3].toFloat(), stops)
}

private val defaultGrads: List<WGrad> by lazy { parseGrads(WORDMARK_DEFAULT_GRADS) }
private val markCache = arrayOfNulls<WMark>(WORDMARK_MARKS.size)

private fun parseMark(index: Int): WMark {
    markCache[index]?.let { return it }
    val lines = WORDMARK_MARKS[index].trim().split('\n')
    val hasCustomGrad = lines.first().let { it.isNotEmpty() && '\t' !in it }
    val grads = if (hasCustomGrad) parseGrads(lines.first()) else defaultGrads
    val elems = mutableListOf<WElem>()
    for (line in if (hasCustomGrad) lines.drop(1) else lines) {
        if (line.isBlank()) continue
        val f = line.split('\t')
        fun numArr(s: String) = s.split(',').map { it.toFloat() }.toFloatArray()
        when (f[0][0]) {
            'P' -> elems += WElem('P', FloatArray(0), PathParser().parsePathString(f[1]).toPath(), f[2], f[3], f[4].toFloat(),
                f.getOrNull(5)?.firstOrNull() ?: 'b', f.getOrNull(6)?.firstOrNull() ?: 'm',
                f.getOrNull(7)?.toFloat() ?: 1f, f.getOrNull(8)?.takeIf { it != "-" }?.let { numArr(it) },
                f.getOrNull(9) ?: "-")
            'R' -> elems += WElem('R', numArr(f[1]) + f[2].toFloat(), null, f[3], f[4], f[5].toFloat(),
                'b', 'm', f.getOrNull(6)?.toFloat() ?: 1f, null, f.getOrNull(7) ?: "-")
            'C' -> elems += WElem('C', numArr(f[1]), null, f[2], f[3], f[4].toFloat(),
                'b', 'm', f.getOrNull(5)?.toFloat() ?: 1f, null, "-")
            'E' -> elems += WElem('E', numArr(f[1]), null, f[2], f[3], f[4].toFloat(),
                'b', 'm', f.getOrNull(5)?.toFloat() ?: 1f, null, f.getOrNull(6) ?: "-")
            'L' -> elems += WElem('L', numArr(f[1]), null, "-", f[2], f[3].toFloat(),
                f[4].firstOrNull() ?: 'b', 'm', f.getOrNull(5)?.toFloat() ?: 1f, null, "-")
        }
    }
    var minX = Float.POSITIVE_INFINITY
    var maxX = Float.NEGATIVE_INFINITY
    for (e in elems) {
        val pad = if (e.stroke != "-" && e.stroke.isNotEmpty()) e.sw / 2f else 0f
        val tx = if (e.tr.startsWith("t")) e.tr.substring(1).split(',')[0].toFloat() else 0f
        val (l, r) = when (e.kind) {
            'P' -> e.path!!.getBounds().let { it.left to it.right }
            'R' -> e.nums[0] to (e.nums[0] + e.nums[2])
            'C', 'E' -> (e.nums[0] - e.nums[2]) to (e.nums[0] + e.nums[2])
            'L' -> minOf(e.nums[0], e.nums[2]) to maxOf(e.nums[0], e.nums[2])
            else -> continue
        }
        if (l + tx - pad < minX) minX = l + tx - pad
        if (r + tx + pad > maxX) maxX = r + tx + pad
    }
    val cx = if (minX <= maxX) (minX + maxX) / 2f else 33.61f
    val mark = WMark(grads, elems, cx)
    markCache[index] = mark
    return mark
}

private fun paintBrush(spec: String, grads: List<WGrad>, alpha: Float): Brush? = when {
    spec == "-" || spec.isEmpty() -> null
    spec.startsWith("g") -> {
        val g = grads[spec.substring(1).toInt()]
        Brush.linearGradient(
            colorStops = g.stops.map { (off, c) -> off to c.copy(alpha = alpha) }.toTypedArray(),
            start = Offset(g.x1, g.y1),
            end = Offset(g.x2, g.y2)
        )
    }
    spec.startsWith("c") -> SolidColor(Color(("FF" + spec.substring(1)).toLong(16).toInt()).copy(alpha = alpha))
    else -> null
}

private fun capOf(c: Char): StrokeCap = when (c) {
    'r' -> StrokeCap.Round
    's' -> StrokeCap.Square
    else -> StrokeCap.Butt
}

private fun joinOf(c: Char): StrokeJoin = when (c) {
    'r' -> StrokeJoin.Round
    'v' -> StrokeJoin.Bevel
    else -> StrokeJoin.Miter
}

private fun DrawScope.drawElem(e: WElem, grads: List<WGrad>) {
    val block: DrawScope.() -> Unit = {
        val fillBrush = paintBrush(e.fill, grads, e.alpha)
        val strokeBrush = paintBrush(e.stroke, grads, e.alpha)
        val strokeStyle = Stroke(
            width = e.sw, cap = capOf(e.cap), join = joinOf(e.join),
            pathEffect = e.dash?.let { PathEffect.dashPathEffect(it, 0f) }
        )
        when (e.kind) {
            'P' -> {
                val path = e.path!!
                fillBrush?.let { drawPath(path, it) }
                strokeBrush?.let { drawPath(path, it, style = strokeStyle) }
            }
            'R' -> {
                val tl = Offset(e.nums[0], e.nums[1])
                val sz = Size(e.nums[2], e.nums[3])
                val cr = CornerRadius(e.nums[4], e.nums[4])
                fillBrush?.let { drawRoundRect(it, tl, sz, cr) }
                strokeBrush?.let { drawRoundRect(it, tl, sz, cr, style = strokeStyle) }
            }
            'C' -> {
                val center = Offset(e.nums[0], e.nums[1])
                fillBrush?.let { drawCircle(it, e.nums[2], center) }
                strokeBrush?.let { drawCircle(it, e.nums[2], center, style = strokeStyle) }
            }
            'E' -> {
                val tl = Offset(e.nums[0] - e.nums[2], e.nums[1] - e.nums[3])
                val sz = Size(e.nums[2] * 2, e.nums[3] * 2)
                fillBrush?.let { drawOval(it, tl, sz) }
                strokeBrush?.let { drawOval(it, tl, sz, style = strokeStyle) }
            }
            'L' -> {
                strokeBrush?.let {
                    drawLine(it, Offset(e.nums[0], e.nums[1]), Offset(e.nums[2], e.nums[3]), e.sw, capOf(e.cap))
                }
            }
        }
    }
    if (e.tr == "-") {
        block()
    } else if (e.tr.startsWith("t")) {
        val p = e.tr.substring(1).split(',').map { it.toFloat() }
        withTransform({ translate(p[0], if (p.size > 1) p[1] else 0f) }) { block() }
    } else if (e.tr.startsWith("r")) {
        val p = e.tr.substring(1).split(',').map { it.toFloat() }
        withTransform({ rotate(p[0], Offset(p[1], p[2])) }) { block() }
    } else {
        block()
    }
}

// 在 m 墨迹框上方绘制第 index 款标记:每款按自身实测水平视觉中心 mark.centerX 对齐 mBox.center.x(m 墨迹中心),垂直顶保留 3px 气口口径
fun DrawScope.drawWordmarkMark(index: Int, mBox: Rect) {
    val mark = parseMark(index)
    val s = mBox.width / 21.34f
    withTransform({
        translate(mBox.center.x - mark.centerX * s, mBox.top - 19.0f * s)
        scale(s, s, Offset.Zero)
    }) {
        mark.elems.forEach { drawElem(it, mark.grads) }
    }
}
