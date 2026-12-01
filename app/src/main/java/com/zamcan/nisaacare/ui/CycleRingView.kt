package com.zamcan.nisaacare.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RadialGradient
import android.graphics.Shader
import java.text.NumberFormat
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.view.MotionEvent
import kotlin.math.atan2
import kotlin.math.hypot
import com.zamcan.nisaacare.R
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * A personal cycle wheel, not a measured biological scan.
 *
 * The wheel separates recorded/estimated cycle phases into a circular timeline.
 * Its phase boundaries are illustrative estimates derived from cycle length;
 * they must never be read as confirmation of ovulation or a contraception method.
 */
class CycleRingView(context: Context) : View(context) {
    private var exploredDay: Int? = null
    var day: Int? = null
        set(value) { field = value; exploredDay = null; invalidate() }
    var cycleLength: Int? = null
        set(value) { field = value; invalidate() }
    var phase: String = ""
        set(value) { field = value; invalidate() }

    private val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }
    private val segment = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }
    private val center = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val sub = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val marker = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    init {
        minimumHeight = NisaaDesign.dp(context, 190)
        contentDescription = context.getString(R.string.cycle_current)
        isFocusable = true
        isClickable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    private fun blend(a: Int, b: Int, t: Float): Int = Color.rgb(
        (Color.red(a) * (1-t) + Color.red(b) * t).toInt(),
        (Color.green(a) * (1-t) + Color.green(b) * t).toInt(),
        (Color.blue(a) * (1-t) + Color.blue(b) * t).toInt()
    )

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (cycleLength == null) return false
        val size = min(width, height).toFloat()
        if (size <= 0f) return false
        val x = event.x - width / 2f
        val y = event.y - height / 2f
        val distance = hypot(x, y)
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            return distance <= size * .49f
        }
        if (event.actionMasked == MotionEvent.ACTION_UP) {
            if (distance <= size * .23f) exploredDay = null
            else if (distance <= size * .49f) {
                val angle = (Math.toDegrees(atan2(y.toDouble(), x.toDouble())) + 450.0) % 360.0
                val length = cycleLength!!.coerceIn(21, 45)
                exploredDay = (angle / 360.0 * length).toInt() + 1
            }
            performClick()
            invalidate()
            return true
        }
        return event.actionMasked != MotionEvent.ACTION_CANCEL
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val rose = NisaaDesign.color(context, R.color.nisaa_rose)
        val terracotta = NisaaDesign.color(context, R.color.nisaa_terracotta)
        val line = NisaaDesign.color(context, R.color.nisaa_line)
        val ink = NisaaDesign.color(context, R.color.nisaa_ink)
        val soft = NisaaDesign.color(context, R.color.nisaa_ink_soft)
        val sage = NisaaDesign.color(context, R.color.nisaa_sage)
        val gold = NisaaDesign.color(context, R.color.nisaa_gold)

        val size = min(width, height).toFloat()
        if (size <= 0f) return
        val cx = width / 2f
        val cy = height / 2f
        val radius = size * 0.335f
        val stroke = (size * 0.105f).coerceAtLeast(8f * resources.displayMetrics.density)
        val oval = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        track.strokeWidth = stroke
        track.color = line
        canvas.drawCircle(cx, cy, radius, track)

        val length = (cycleLength ?: 28).coerceIn(21, 45)
        val current = day?.takeIf { it in 1..length }
        val selected = exploredDay?.takeIf { it in 1..length }
        val exploring = selected != null
        val periodEnd = min(5, length)
        val estimatedOvulation = (length - 14).coerceIn(1, length)
        val fertileStart = (estimatedOvulation - 5).coerceAtLeast(periodEnd + 1)
        val fertileEnd = (estimatedOvulation + 1).coerceAtMost(length)

        // Every arc is a fraction of the whole cycle. Small gaps distinguish
        // phases without suggesting that the biology changes at an exact instant.
        fun arc(startDay: Int, endDay: Int, color: Int) {
            if (endDay < startDay) return
            segment.shader = null
            segment.color = blend(color, Color.BLACK, .30f)
            segment.strokeWidth = stroke
            val start = -90f + (startDay - 1).toFloat() / length * 360f + 1.4f
            val sweep = ((endDay - startDay + 1).toFloat() / length * 360f - 2.8f).coerceAtLeast(0f)
            canvas.save()
            canvas.translate(0f, stroke * .16f)
            canvas.drawArc(oval, start, sweep, false, segment)
            canvas.restore()
            segment.shader = RadialGradient(cx, cy, radius + stroke / 2f,
                intArrayOf(color, blend(color, Color.BLACK, .18f), blend(color, Color.WHITE, .36f), color),
                floatArrayOf(0f, .73f, .89f, 1f), Shader.TileMode.CLAMP)
            canvas.drawArc(oval, start, sweep, false, segment)
            segment.shader = null
        }

        if (cycleLength != null) {
        arc(1, periodEnd, rose)
        arc(periodEnd + 1, fertileStart - 1, terracotta)
        arc(fertileStart, fertileEnd, sage)
        arc(fertileEnd + 1, length, gold)
        }

        val numbers = NumberFormat.getIntegerInstance(resources.configuration.locales[0])
        val tick = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; textAlign = Paint.Align.CENTER; textSize = size * .032f }
        if (cycleLength != null) for (i in 1..length) {
            val a = Math.toRadians(-90.0 + (i - .5) * 360.0 / length)
            val r = radius + stroke * .82f
            val x = cx + cos(a).toFloat() * r
            val y = cy + sin(a).toFloat() * r
            if (length <= 32 || i % 2 == 1 || i == current) canvas.drawText(numbers.format(i), x, y - (tick.ascent() + tick.descent()) / 2f, tick)
        }

        // A small dot marks today's estimated position on the wheel.
        if (current != null) {
            val angle = Math.toRadians(-90.0 + ((current - 0.5) / length) * 360.0)
            val dotRadius = radius
            val dx = cx + cos(angle).toFloat() * dotRadius
            val dy = cy + sin(angle).toFloat() * dotRadius
            marker.color = NisaaDesign.color(context, R.color.nisaa_surface)
            canvas.drawCircle(dx, dy, stroke * 0.39f, marker)
            marker.color = ink
            canvas.drawCircle(dx, dy, stroke * 0.24f, marker)
        }

        if (selected != null) {
            val a = Math.toRadians(-90.0 + (selected - .5) * 360.0 / length)
            val x = cx + cos(a).toFloat() * radius
            val y = cy + sin(a).toFloat() * radius
            marker.color = ink
            marker.style = Paint.Style.STROKE
            marker.strokeWidth = size * .009f
            canvas.drawCircle(x, y, stroke * .45f, marker)
            marker.style = Paint.Style.FILL
        }

        center.color = ink
        center.textSize = size * 0.19f
        center.typeface = android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD)
        canvas.drawText((selected ?: current)?.let { numbers.format(it) } ?: "—", cx, cy + center.textSize * 0.28f, center)

        sub.color = soft
        sub.textSize = size * 0.066f
        sub.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        canvas.drawText(context.getString(R.string.cycle_day_label), cx, cy + center.textSize * 0.28f + size * 0.105f, sub)

        sub.color = sage
        sub.textSize = size * 0.062f
        val language = resources.configuration.locales[0].language
        val exploreLabel = when (language) {
            "ar" -> "استعراض اليوم"
            "sw" -> "Chunguza siku"
            else -> "Exploring day"
        }
        canvas.drawText(if (exploring) exploreLabel else phase, cx, cy - size * .13f, sub)

        contentDescription = buildString {
            append(context.getString(R.string.cycle_current))
            append(". ")
            append(if (exploring) "$exploreLabel ${numbers.format(selected!!)}" else if (current == null) "Cycle day unavailable" else "Cycle day $current of $length")
            if (!exploring && phase.isNotBlank()) {
                append(". ")
                append(phase)
            }
            append(". Phase boundaries are estimates, not confirmation of ovulation.")
        }
    }
}
