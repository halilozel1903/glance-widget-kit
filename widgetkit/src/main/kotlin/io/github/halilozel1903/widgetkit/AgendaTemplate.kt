package io.github.halilozel1903.widgetkit

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.unit.ColorProvider

/**
 * One line of [AgendaTemplate].
 *
 * @property time when it is, ready to read
 * @property detail a second line, such as the place
 * @property color the color of the calendar, or `null` for one from the theme
 * @property onClick what a tap on it does
 */
public data class AgendaEvent(
    val title: String,
    val time: String,
    val detail: String = "",
    val color: ColorProvider? = null,
    val onClick: Action? = null,
)

/**
 * The date and what is planned.
 *
 * Small shows the next event, wide the next two, tall a short list under the date, and large the list next to it.
 *
 * @param weekday the day in words
 * @param day the day of the month
 * @param events what is still to come, the next one first
 */
@Composable
public fun AgendaTemplate(weekday: String, day: String, events: List<AgendaEvent>, onClick: Action? = null) {
    val layout = WidgetLayout.current()
    WidgetFrame(onClick) { size ->
        when (layout) {
            WidgetLayout.Small -> Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Label(day, 38.sp, GlanceTheme.colors.primary, FontWeight.Bold)
                Space(12.dp)
                Column(GlanceModifier.defaultWeight()) {
                    val next = events.firstOrNull()
                    Label(next?.time ?: weekday, 13.sp, GlanceTheme.colors.onSurfaceVariant)
                    Label(next?.title ?: "Nothing planned", 15.sp, weight = FontWeight.Medium, maxLines = 2)
                }
            }

            WidgetLayout.Tall -> Column(GlanceModifier.fillMaxSize()) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Label(day, 32.sp, GlanceTheme.colors.primary, FontWeight.Bold)
                    Space(8.dp)
                    Label(weekday, 14.sp, GlanceTheme.colors.onSurfaceVariant, FontWeight.Medium, GlanceModifier.padding(bottom = 5.dp))
                }
                Space(4.dp)
                Events(events, hasDetails = false)
            }

            WidgetLayout.Wide, WidgetLayout.Large -> Row(GlanceModifier.fillMaxSize()) {
                Column(GlanceModifier.width(84.dp).fillMaxHeight(), if (layout == WidgetLayout.Wide) Alignment.CenterVertically else Alignment.Top) {
                    Label(weekday, 14.sp, GlanceTheme.colors.onSurfaceVariant, FontWeight.Medium)
                    Label(day, 44.sp, GlanceTheme.colors.primary, FontWeight.Bold)
                }
                if (layout == WidgetLayout.Wide) {
                    Column(GlanceModifier.defaultWeight().fillMaxHeight(), Alignment.CenterVertically) {
                        events.take((size.height.value / 26).toInt().coerceIn(1, 4)).forEach { ShortEvent(it) }
                        if (events.isEmpty()) NothingPlanned()
                    }
                } else {
                    Box(GlanceModifier.defaultWeight().fillMaxHeight()) { Events(events, hasDetails = true) }
                }
            }
        }
    }
}

@Composable
private fun Events(events: List<AgendaEvent>, hasDetails: Boolean) {
    if (events.isEmpty()) return NothingPlanned()
    LazyColumn(GlanceModifier.fillMaxSize()) {
        items(events) { Event(it, hasDetails) }
    }
}

@Composable
private fun NothingPlanned() {
    Label("Nothing planned", 14.sp, GlanceTheme.colors.onSurfaceVariant, modifier = GlanceModifier.padding(top = 4.dp))
}

/** The title and the time next to each other. */
@Composable
private fun ShortEvent(event: AgendaEvent) {
    var modifier = GlanceModifier.fillMaxWidth().padding(vertical = 3.dp)
    if (event.onClick != null) modifier = modifier.clickable(event.onClick)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(GlanceModifier.width(4.dp).height(20.dp).cornerRadius(2.dp).background(event.color ?: GlanceTheme.colors.primary)) {}
        Space(10.dp)
        Label(event.title, 15.sp, weight = FontWeight.Medium, modifier = GlanceModifier.defaultWeight())
        Space(8.dp)
        Label(event.time, 12.sp, GlanceTheme.colors.onSurfaceVariant)
    }
}

@Composable
private fun Event(event: AgendaEvent, hasDetails: Boolean) {
    val detail = event.detail.takeIf { hasDetails && it.isNotEmpty() }
    var modifier = GlanceModifier.fillMaxWidth().padding(vertical = 4.dp)
    if (event.onClick != null) modifier = modifier.clickable(event.onClick)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            GlanceModifier.width(4.dp).height(if (detail != null) 52.dp else 34.dp).cornerRadius(2.dp).background(event.color ?: GlanceTheme.colors.primary),
        ) {}
        Space(10.dp)
        Column(GlanceModifier.defaultWeight()) {
            Label(event.title, 15.sp, weight = FontWeight.Medium)
            Label(event.time, 12.sp, GlanceTheme.colors.onSurfaceVariant)
            if (detail != null) Label(detail, 12.sp, GlanceTheme.colors.onSurfaceVariant)
        }
    }
}
