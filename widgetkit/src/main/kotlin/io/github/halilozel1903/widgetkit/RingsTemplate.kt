package io.github.halilozel1903.widgetkit

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.TextAlign
import kotlin.math.roundToInt

/**
 * Goals as rings that close.
 *
 * Small and wide show the rings with their values next to them, tall puts the first value in the middle, and large has
 * a bar for every goal as well.
 *
 * @param title what the goals are about. Only large has room for it.
 * @param rings up to four goals, the most important first
 */
@Composable
public fun RingsTemplate(title: String, rings: List<Ring>, onClick: Action? = null) {
    val layout = WidgetLayout.current()
    WidgetFrame(onClick, padding = 14.dp) { size ->
        when (layout) {
            WidgetLayout.Small, WidgetLayout.Wide -> Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                ProgressRings(rings, minOf(size.height, size.width * 0.5f))
                Space(14.dp)
                val room = (size.height.value / 19).toInt().coerceIn(1, 4)
                if (layout == WidgetLayout.Small) {
                    Column(GlanceModifier.defaultWeight()) {
                        rings.take(room).forEachIndexed { index, ring -> Label(ring.text.ifEmpty { ring.percent }, 13.sp, ring.color ?: themeColor(index), FontWeight.Bold) }
                    }
                } else {
                    Column(GlanceModifier.defaultWeight()) { rings.take(room).forEachIndexed { index, ring -> Goal(index, ring) } }
                }
            }

            WidgetLayout.Tall -> Box(GlanceModifier.fillMaxSize(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val first = rings.firstOrNull()
                    ProgressRings(rings, minOf(size.width, size.height - 24.dp)) {
                        if (rings.size < 3 && first != null) Label(first.percent, 26.sp, weight = FontWeight.Bold)
                    }
                    Space(6.dp)
                    Label(first?.run { "$label $text".trim() } ?: title, 13.sp, GlanceTheme.colors.onSurfaceVariant, FontWeight.Medium, align = TextAlign.Center)
                }
            }

            WidgetLayout.Large -> Column(GlanceModifier.fillMaxSize()) {
                Header(title)
                Row(GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                    val diameter = minOf(size.height - 30.dp, size.width * 0.42f)
                    ProgressRings(rings, diameter)
                    Space(18.dp)
                    Column(GlanceModifier.defaultWeight()) {
                        rings.take(4).forEachIndexed { index, ring ->
                            if (index > 0) Space(8.dp)
                            GoalWithBar(index, ring, size.width - diameter - 18.dp)
                        }
                    }
                }
            }
        }
    }
}

private val Ring.percent: String get() = "${(progress * 100).roundToInt()}%"

@Composable
private fun Goal(index: Int, ring: Ring) {
    Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(GlanceModifier.size(8.dp).cornerRadius(4.dp).background(ring.color ?: themeColor(index))) {}
        Space(8.dp)
        Label(ring.label, 13.sp, GlanceTheme.colors.onSurfaceVariant, modifier = GlanceModifier.defaultWeight())
        Label(ring.text.ifEmpty { ring.percent }, 13.sp, weight = FontWeight.Bold)
    }
}

@Composable
private fun GoalWithBar(index: Int, ring: Ring, width: Dp) {
    Column {
        Row(GlanceModifier.fillMaxWidth()) {
            Label(ring.label, 13.sp, GlanceTheme.colors.onSurfaceVariant, modifier = GlanceModifier.defaultWeight())
            Label(ring.text.ifEmpty { ring.percent }, 13.sp, weight = FontWeight.Bold)
        }
        Space(3.dp)
        ProgressBar(ring.progress, width, height = 6.dp, color = ring.color ?: themeColor(index))
    }
}
