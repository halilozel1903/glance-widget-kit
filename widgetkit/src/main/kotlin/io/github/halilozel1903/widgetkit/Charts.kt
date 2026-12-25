package io.github.halilozel1903.widgetkit

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.size
import androidx.glance.unit.ColorProvider

/**
 * One ring of [ProgressRings] and [RingsTemplate].
 *
 * @property label what it counts
 * @property progress how far it is closed, from 0 to 1
 * @property text the value in words, such as "6.2 km"
 * @property color the color, or `null` for one from the theme
 */
public data class Ring(
    val label: String,
    val progress: Float,
    val text: String = "",
    val color: ColorProvider? = null,
)

/**
 * Rings inside each other, the first one outside.
 *
 * @param rings up to four rings
 * @param size the width and the height
 * @param content what is in the middle
 */
@Composable
public fun ProgressRings(
    rings: List<Ring>,
    size: Dp,
    modifier: GlanceModifier = GlanceModifier,
    content: @Composable () -> Unit = {},
) {
    val shown = rings.take(4)
    // The rings take up a little more than half of the radius, together with their gaps.
    val stroke = size * if (shown.size < 2) 0.11f else 0.26f / shown.size
    Box(modifier.size(size), Alignment.Center) {
        shown.forEachIndexed { index, ring ->
            Mask(ring.color ?: themeColor(index), size, size) {
                Masks.ring(size.px(it), (stroke * 1.22f * index).value * it.density, stroke.value * it.density, ring.progress)
            }
        }
        content()
    }
}

/**
 * A line without axes, to show where a number is going.
 *
 * @param values the values, the latest at the end
 */
@Composable
public fun Sparkline(
    values: List<Float>,
    width: Dp,
    height: Dp,
    modifier: GlanceModifier = GlanceModifier,
    color: ColorProvider = GlanceTheme.colors.primary,
    stroke: Dp = 2.5.dp,
) {
    Mask(color, width, height, modifier) { Masks.sparkline(width.px(it), height.px(it), stroke.value * it.density, values) }
}

/**
 * Bars next to each other.
 *
 * @param values the values, from 0
 * @param highlighted the index of the bar that stands out
 */
@Composable
public fun Bars(
    values: List<Float>,
    width: Dp,
    height: Dp,
    modifier: GlanceModifier = GlanceModifier,
    color: ColorProvider = GlanceTheme.colors.primary,
    highlighted: Int = values.lastIndex,
    gap: Dp = 6.dp,
) {
    Mask(color, width, height, modifier) { Masks.bars(width.px(it), height.px(it), gap.value * it.density, values, highlighted) }
}

/**
 * Many days as small squares, darker the more happened on them.
 *
 * It shows as many columns as fit, so the values should go back far enough.
 *
 * @param values from 0 to 1, the latest at the end
 * @param rows the number of rows, 7 for weeks
 * @param offset how many squares at the end of the last column are still to come
 */
@Composable
public fun Heatmap(
    values: List<Float>,
    width: Dp,
    height: Dp,
    modifier: GlanceModifier = GlanceModifier,
    color: ColorProvider = GlanceTheme.colors.primary,
    rows: Int = 7,
    offset: Int = 0,
    gap: Dp = 3.dp,
) {
    Mask(color, width, height, modifier) {
        Masks.heatmap(width.px(it), height.px(it), gap.value * it.density, rows.coerceAtLeast(1), offset, values)
    }
}

/**
 * A bar that is filled from the start.
 *
 * @param progress from 0 to 1
 */
@Composable
public fun ProgressBar(
    progress: Float,
    width: Dp,
    modifier: GlanceModifier = GlanceModifier,
    height: Dp = 8.dp,
    color: ColorProvider = GlanceTheme.colors.primary,
) {
    Mask(color, width, height, modifier) { Masks.progress(width.px(it), height.px(it), progress) }
}

/** The first colors for things that didn't get one. */
@Composable
internal fun themeColor(index: Int): ColorProvider = with(GlanceTheme.colors) {
    listOf(primary, tertiary, secondary, error)[index % 4]
}

/** Draws a mask and lets the launcher color it. */
@Composable
private fun Mask(
    color: ColorProvider,
    width: Dp,
    height: Dp,
    modifier: GlanceModifier = GlanceModifier,
    draw: (Pixels) -> Bitmap,
) {
    // Charts repeat what the text next to them says, so a screen reader can skip them.
    Image(
        ImageProvider(draw(Pixels(LocalContext.current))),
        contentDescription = null,
        modifier = modifier.size(width, height),
        contentScale = ContentScale.FillBounds,
        colorFilter = ColorFilter.tint(color),
    )
}

/** The density for charts. At most 2.5 pixels for a dp, since all pictures of a widget have to fit in its memory. */
private class Pixels(context: Context) {
    val density = context.resources.displayMetrics.density.coerceAtMost(2.5f)
}

private fun Dp.px(pixels: Pixels): Int = (value * pixels.density).toInt()
