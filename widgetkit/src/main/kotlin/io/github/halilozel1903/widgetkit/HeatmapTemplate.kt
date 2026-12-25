package io.github.halilozel1903.widgetkit

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.text.FontWeight
import androidx.glance.unit.ColorProvider

/**
 * A habit over the last weeks or months, a square for each day.
 *
 * Small shows the headline next to the last three weeks. The others show as many weeks as fit under it.
 *
 * @param title the habit
 * @param headline what is worth to know, such as "24 days in a row"
 * @param values how much happened on each day, from 0 to 1, with today at the end
 * @param daysLeftInWeek how many days of this week are still to come, so that every row is a weekday
 * @param color the color of the squares
 */
@Composable
public fun HeatmapTemplate(
    title: String,
    headline: String,
    values: List<Float>,
    daysLeftInWeek: Int = 0,
    icon: ImageProvider? = null,
    color: ColorProvider = GlanceTheme.colors.primary,
    onClick: Action? = null,
) {
    val layout = WidgetLayout.current()
    WidgetFrame(onClick) { size ->
        when (layout) {
            WidgetLayout.Small -> Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Column(GlanceModifier.defaultWeight()) {
                    Label(title, 13.sp, GlanceTheme.colors.onSurfaceVariant, FontWeight.Medium)
                    Label(headline, 16.sp, weight = FontWeight.Bold, maxLines = 2)
                }
                Space(8.dp)
                Heatmap(values, size.height * 3f / 7f, size.height, color = color, offset = daysLeftInWeek)
            }

            // Next to each other, since a row has no room for both.
            WidgetLayout.Wide -> Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Column(GlanceModifier.defaultWeight()) {
                    Header(title, icon)
                    Label(headline, 17.sp, weight = FontWeight.Bold, maxLines = 2)
                }
                Space(12.dp)
                Heatmap(values, size.width * 0.56f, size.height, color = color, offset = daysLeftInWeek)
            }

            WidgetLayout.Tall, WidgetLayout.Large -> Column(GlanceModifier.fillMaxSize()) {
                Header(title, icon)
                Space(2.dp)
                Label(headline, 20.sp, weight = FontWeight.Bold)
                Space(8.dp)
                Box(GlanceModifier.fillMaxWidth().defaultWeight(), Alignment.BottomCenter) {
                    Heatmap(values, size.width, (size.height - 62.dp).coerceIn(40.dp, 220.dp), color = color, offset = daysLeftInWeek)
                }
            }
        }
    }
}
