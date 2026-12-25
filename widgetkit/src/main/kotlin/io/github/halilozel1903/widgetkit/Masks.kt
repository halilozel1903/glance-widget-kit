package io.github.halilozel1903.widgetkit

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.ceil

/**
 * Draws the charts. Glance has no canvas, so they have to be pictures.
 *
 * They only hold how opaque each point is. The color is added by the launcher, which knows whether the dark theme is on
 * right now, and they take a quarter of the memory. Widgets have a limit for that.
 */
internal object Masks {
    /** How opaque the part of a chart is that is not filled. */
    const val TrackAlpha = 0.2f

    private fun mask(width: Int, height: Int, draw: Canvas.() -> Unit): Bitmap =
        Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ALPHA_8).also { Canvas(it).draw() }

    private fun paint(alpha: Float = 1f) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.alpha = (alpha * 255).toInt()
    }

    /** A ring that starts at the top. More than one round goes over itself. */
    fun ring(size: Int, inset: Float, stroke: Float, progress: Float): Bitmap = mask(size, size) {
        val half = inset + stroke / 2
        val bounds = RectF(half, half, size - half, size - half)
        val track = paint(TrackAlpha).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
        }
        drawOval(bounds, track)
        if (progress <= 0f) return@mask
        val line = paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
        }
        drawArc(bounds, -90f, 360f * progress.coerceAtMost(1f), false, line)
    }

    /** A line with a soft area under it. */
    fun sparkline(width: Int, height: Int, stroke: Float, values: List<Float>): Bitmap = mask(width, height) {
        val points = points(values, width.toFloat(), height.toFloat(), inset = stroke)
        if (points.isEmpty()) return@mask
        val line = smooth(points)
        val area = Path(line).apply {
            lineTo(points.last().first, height.toFloat())
            lineTo(points.first().first, height.toFloat())
            close()
        }
        val fill = paint().apply {
            shader = LinearGradient(0f, 0f, 0f, height.toFloat(), 0x55000000, 0x00000000, Shader.TileMode.CLAMP)
        }
        drawPath(area, fill)
        val pen = paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        drawPath(line, pen)
        drawCircle(points.last().first, points.last().second, stroke * 1.6f, paint())
    }

    /** Where the values are in a space, with room for the line at the edges. */
    fun points(values: List<Float>, width: Float, height: Float, inset: Float): List<Pair<Float, Float>> {
        if (values.isEmpty()) return emptyList()
        val low = values.min()
        val range = (values.max() - low).takeIf { it > 0f }
        val margin = inset * 1.6f
        return values.mapIndexed { index, value ->
            val x = if (values.size == 1) 0.5f else index / (values.size - 1f)
            // A line without ups and downs runs through the middle.
            val y = if (range == null) 0.5f else 1f - (value - low) / range
            margin + x * (width - 2 * margin) to margin + y * (height - 2 * margin)
        }
    }

    /** A curve through all points that never goes higher or lower than they do. */
    private fun smooth(points: List<Pair<Float, Float>>) = Path().apply {
        moveTo(points[0].first, points[0].second)
        for (index in 1 until points.size) {
            val (x1, y1) = points[index - 1]
            val (x2, y2) = points[index]
            val middle = (x1 + x2) / 2
            cubicTo(middle, y1, middle, y2, x2, y2)
        }
    }

    /** Bars from the bottom up. All but the [highlighted] one are lighter. */
    fun bars(width: Int, height: Int, gap: Float, values: List<Float>, highlighted: Int): Bitmap = mask(width, height) {
        if (values.isEmpty()) return@mask
        val bar = ((width - gap * (values.size - 1)) / values.size).coerceAtLeast(1f)
        val top = values.max().takeIf { it > 0f } ?: 1f
        val radius = minOf(bar / 2, height * 0.12f)
        values.forEachIndexed { index, value ->
            val left = index * (bar + gap)
            // A bar without a value is still a dot, so that the day doesn't look forgotten.
            val length = (height * (value / top).coerceIn(0f, 1f)).coerceAtLeast(minOf(bar, height * 0.06f))
            drawRoundRect(left, height - length, left + bar, height.toFloat(), radius, radius, paint(if (index == highlighted) 1f else 0.35f))
        }
    }

    /**
     * Squares in columns of [rows], as many as fit. The last value is in the last column.
     *
     * @param offset how many squares of the last column are still empty
     */
    fun heatmap(width: Int, height: Int, gap: Float, rows: Int, offset: Int, values: List<Float>): Bitmap = mask(width, height) {
        val columns = heatmapColumns(width, height, gap, rows)
        // The squares fill the width, so they can be a little smaller than the height allows.
        val cell = minOf((width - gap * (columns - 1)) / columns, (height - gap * (rows - 1)) / rows)
        val start = width - columns * (cell + gap) + gap
        val above = (height - rows * (cell + gap) + gap) / 2f
        val count = columns * rows
        for (index in 0 until count) {
            val fromEnd = count - 1 - offset - index
            if (fromEnd < 0) continue
            val value = values.getOrNull(values.lastIndex - fromEnd) ?: 0f
            val left = start + index / rows * (cell + gap)
            val top = above + index % rows * (cell + gap)
            drawRoundRect(left, top, left + cell, top + cell, cell * 0.24f, cell * 0.24f, paint(shade(value)))
        }
    }

    fun heatmapColumns(width: Int, height: Int, gap: Float, rows: Int): Int {
        val cell = (height - gap * (rows - 1)) / rows
        return ceil((width + gap) / (cell + gap) - 0.2f).toInt().coerceAtLeast(1)
    }

    /** Four steps are easier to tell apart than a smooth change. */
    fun shade(value: Float): Float = when {
        value <= 0f -> 0.12f
        value <= 0.25f -> 0.35f
        value <= 0.5f -> 0.55f
        value <= 0.75f -> 0.78f
        else -> 1f
    }

    /** A bar that is filled from the start. */
    fun progress(width: Int, height: Int, progress: Float): Bitmap = mask(width, height) {
        val radius = height / 2f
        drawRoundRect(0f, 0f, width.toFloat(), height.toFloat(), radius, radius, paint(TrackAlpha))
        if (progress > 0f) {
            val end = (width * progress.coerceAtMost(1f)).coerceAtLeast(height.toFloat())
            drawRoundRect(0f, 0f, end, height.toFloat(), radius, radius, paint())
        }
    }
}
