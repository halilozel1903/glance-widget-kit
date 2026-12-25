package io.github.halilozel1903.widgetkit

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.TextAlign

/**
 * What [StatTemplate] shows.
 *
 * @property title what the number is about
 * @property value the number, ready to read
 * @property unit what comes after it, smaller
 * @property change how it changed, such as "+12%"
 * @property isGood whether that is good news, which decides the color
 * @property history the last values, the latest at the end
 * @property labels a short name for each value of the history, such as the first letter of the weekday
 */
public data class Stat(
    val title: String,
    val value: String,
    val unit: String = "",
    val change: String? = null,
    val isGood: Boolean = true,
    val history: List<Float> = emptyList(),
    val labels: List<String> = emptyList(),
)

/**
 * One number, how it changed and where it came from.
 *
 * Small shows the number, wide adds a line next to it, tall a line under it, and large bars with their labels.
 */
@Composable
public fun StatTemplate(stat: Stat, icon: ImageProvider? = null, onClick: Action? = null) {
    val layout = WidgetLayout.current()
    WidgetFrame(onClick) { size ->
        when (layout) {
            WidgetLayout.Small -> Column(GlanceModifier.fillMaxSize(), Alignment.CenterVertically) {
                Header(stat.title, icon)
                Space(2.dp)
                Number(stat, large = false)
            }

            WidgetLayout.Wide -> Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Column(GlanceModifier.defaultWeight()) {
                    Header(stat.title, icon)
                    Space(2.dp)
                    Number(stat, large = false)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Change(stat)
                    Space(6.dp)
                    Sparkline(stat.history, size.width * 0.42f, (size.height - 34.dp).coerceIn(20.dp, 72.dp))
                }
            }

            WidgetLayout.Tall -> Column(GlanceModifier.fillMaxSize()) {
                Header(stat.title, icon)
                Space(4.dp)
                Number(stat, large = true)
                Space(2.dp)
                Change(stat)
                Box(GlanceModifier.fillMaxWidth().defaultWeight(), Alignment.BottomCenter) {
                    Sparkline(stat.history, size.width, (size.height - 112.dp).coerceIn(24.dp, 120.dp))
                }
            }

            WidgetLayout.Large -> Column(GlanceModifier.fillMaxSize()) {
                Header(stat.title, icon) { Change(stat) }
                Space(2.dp)
                Number(stat, large = true)
                Box(GlanceModifier.fillMaxWidth().defaultWeight(), Alignment.BottomCenter) {
                    val labels = if (stat.labels.size == stat.history.size) 20.dp else 0.dp
                    Bars(stat.history, size.width, (size.height - 84.dp - labels).coerceAtLeast(24.dp), gap = 10.dp)
                }
                if (stat.labels.size == stat.history.size) BarLabels(stat.labels)
            }
        }
    }
}

@Composable
private fun Number(stat: Stat, large: Boolean) {
    Row(verticalAlignment = Alignment.Bottom) {
        Label(stat.value, if (large) 38.sp else 30.sp, weight = FontWeight.Bold)
        if (stat.unit.isNotEmpty()) {
            Space(5.dp)
            Label(stat.unit, 14.sp, GlanceTheme.colors.onSurfaceVariant, modifier = GlanceModifier.padding(bottom = if (large) 7.dp else 5.dp))
        }
    }
}

@Composable
private fun Change(stat: Stat) {
    val change = stat.change ?: return
    val colors = GlanceTheme.colors
    Box(
        GlanceModifier
            .background(if (stat.isGood) colors.primaryContainer else colors.errorContainer)
            .cornerRadius(10.dp)
            .padding(horizontal = 9.dp, vertical = 2.dp),
    ) {
        Label(change, 12.sp, if (stat.isGood) colors.onPrimaryContainer else colors.onErrorContainer, FontWeight.Medium)
    }
}

@Composable
private fun BarLabels(labels: List<String>) {
    Row(GlanceModifier.fillMaxWidth().padding(top = 4.dp)) {
        labels.forEachIndexed { index, label ->
            val isLast = index == labels.lastIndex
            Label(
                label,
                12.sp,
                if (isLast) GlanceTheme.colors.primary else GlanceTheme.colors.onSurfaceVariant,
                if (isLast) FontWeight.Bold else FontWeight.Normal,
                GlanceModifier.defaultWeight(),
                TextAlign.Center,
            )
        }
    }
}
