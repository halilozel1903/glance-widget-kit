package io.github.halilozel1903.widgetkit

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.TextAlign
import kotlin.math.max

/**
 * One button of [ActionsTemplate].
 *
 * @property label what it does, in a word or two
 */
public data class QuickAction(val label: String, val icon: ImageProvider, val onClick: Action)

/**
 * Large buttons for the things that people open the app for. The first one stands out.
 *
 * It shows as many as fit: two when it's small, four when it's wide or tall, and up to eight when it's large.
 */
@Composable
public fun ActionsTemplate(actions: List<QuickAction>) {
    WidgetFrame(padding = 10.dp) { size ->
        val columns = max(1, ((size.width + 8.dp).value / 78).toInt()).coerceAtMost(4)
        val rows = max(1, ((size.height + 8.dp).value / 70).toInt()).coerceAtMost(3)
        val shown = actions.take((columns * rows).coerceAtMost(8))
        // A row that is not full looks better with fewer columns.
        val perRow = if (shown.size <= columns) shown.size else (columns downTo 1).first { shown.size % it == 0 || it == columns && shown.size > 4 }
        Column(GlanceModifier.fillMaxSize()) {
            shown.chunked(perRow.coerceAtLeast(1)).forEachIndexed { row, line ->
                if (row > 0) Space(8.dp)
                Row(GlanceModifier.fillMaxWidth().defaultWeight()) {
                    line.forEachIndexed { column, action ->
                        if (column > 0) Space(8.dp)
                        ActionButton(action, isFirst = row == 0 && column == 0, GlanceModifier.defaultWeight().fillMaxHeight())
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionButton(action: QuickAction, isFirst: Boolean, modifier: GlanceModifier) {
    val colors = GlanceTheme.colors
    val content = if (isFirst) colors.onPrimary else colors.onSecondaryContainer
    Box(
        modifier
            .cornerRadius(18.dp)
            .background(if (isFirst) colors.primary else colors.secondaryContainer)
            .semantics { contentDescription = action.label }
            .clickable(action.onClick),
        Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(action.icon, 24.dp, content)
            Space(3.dp)
            Label(action.label, 12.sp, content, FontWeight.Medium, align = TextAlign.Center)
        }
    }
}
