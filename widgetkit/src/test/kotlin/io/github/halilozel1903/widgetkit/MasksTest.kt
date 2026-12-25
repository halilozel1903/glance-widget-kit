package io.github.halilozel1903.widgetkit

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Looks at the pixels of the charts. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class MasksTest {
    private fun Bitmap.alpha(x: Int, y: Int): Float = Color.alpha(getPixel(x, y)) / 255f

    @Test
    fun `a ring is filled clockwise from the top`() {
        val ring = Masks.ring(size = 100, inset = 0f, stroke = 10f, progress = 0.5f)
        assertEquals(1f, ring.alpha(94, 50), 0.02f)
        assertEquals(Masks.TrackAlpha, ring.alpha(5, 50), 0.02f)
        assertEquals(0f, ring.alpha(50, 50))
    }

    @Test
    fun `an empty ring has no dot and a full one no gap`() {
        assertEquals(Masks.TrackAlpha, Masks.ring(100, 0f, 10f, 0f).alpha(50, 5), 0.02f)
        val full = Masks.ring(100, 0f, 10f, 1.4f)
        for ((x, y) in listOf(50 to 5, 94 to 50, 50 to 94, 5 to 50)) assertEquals(1f, full.alpha(x, y), 0.02f)
    }

    @Test
    fun `the lowest value is at the bottom and the highest at the top`() {
        val points = Masks.points(listOf(3f, 1f, 5f), width = 100f, height = 50f, inset = 0f)
        assertEquals(listOf(0f to 25f, 50f to 50f, 100f to 0f), points)
    }

    @Test
    fun `equal values are a line through the middle`() {
        assertEquals(listOf(25f, 25f), Masks.points(listOf(7f, 7f), 100f, 50f, 0f).map { it.second })
        assertEquals(listOf(50f to 25f), Masks.points(listOf(7f), 100f, 50f, 0f))
    }

    @Test
    fun `the line stays inside the picture`() {
        val line = Masks.sparkline(200, 60, 4f, listOf(1f, 9f, 2f, 9f, 1f))
        for (x in 0 until 200) assertEquals(0f, line.alpha(x, 0))
        // The dot of the last value.
        assertEquals(1f, line.alpha(193, 53), 0.02f)
    }

    @Test
    fun `bars are as high as their value and the highlighted one is solid`() {
        val bars = Masks.bars(width = 100, height = 100, gap = 0f, values = listOf(1f, 2f), highlighted = 1)
        assertEquals(0f, bars.alpha(25, 40))
        assertEquals(0.35f, bars.alpha(25, 80), 0.02f)
        assertEquals(1f, bars.alpha(75, 20), 0.02f)
    }

    @Test
    fun `a bar without a value can still be seen`() {
        val bars = Masks.bars(100, 100, 0f, listOf(0f, 2f), highlighted = -1)
        assertTrue(bars.alpha(25, 97) > 0.3f)
        assertEquals(0f, bars.alpha(25, 90))
    }

    @Test
    fun `the last day is in the last column and the days to come are empty`() {
        // Seven rows of 10 pixels, and today is the fifth day of the week.
        val map = Masks.heatmap(width = 40, height = 70, gap = 0f, rows = 7, offset = 2, values = List(20) { 0f } + 1f)
        assertEquals(1f, map.alpha(35, 45), 0.02f)
        assertEquals(Masks.shade(0f), map.alpha(35, 35), 0.02f)
        assertEquals(0f, map.alpha(35, 55))
        assertEquals(0f, map.alpha(35, 65))
        assertEquals(Masks.shade(0f), map.alpha(25, 65), 0.02f)
    }

    @Test
    fun `the squares fill the width`() {
        // 17 and a half columns would fit.
        val map = Masks.heatmap(width = 175, height = 70, gap = 0f, rows = 7, offset = 0, values = listOf(1f))
        assertTrue(map.alpha(4, 35) > 0f)
        assertTrue(map.alpha(170, 35) > 0f)
    }

    @Test
    fun `more is darker`() {
        val shades = listOf(0f, 0.2f, 0.4f, 0.7f, 1f).map(Masks::shade)
        assertEquals(shades.sorted().distinct(), shades)
    }

    @Test
    fun `progress starts at the left`() {
        val bar = Masks.progress(100, 10, 0.5f)
        assertEquals(1f, bar.alpha(40, 5), 0.02f)
        assertEquals(Masks.TrackAlpha, bar.alpha(60, 5), 0.02f)
        assertEquals(Masks.TrackAlpha, Masks.progress(100, 10, 0f).alpha(5, 5), 0.02f)
    }
}
