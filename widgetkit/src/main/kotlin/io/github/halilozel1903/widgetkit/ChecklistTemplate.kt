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
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle

/**
 * One line of [ChecklistTemplate].
 *
 * @property id tells the items apart. It has to stay the same when the text changes.
 */
public data class ChecklistItem(val id: Long, val text: String, val isDone: Boolean)

/**
 * A list of things to tick off, right on the home screen.
 *
 * Small and wide show how much is done, and what is next. Tall and large have the list, which scrolls.
 *
 * @param onToggle what a tap on an item does. Usually `actionRunCallback` with the id as a parameter.
 * @param onAdd what the plus button does, or `null` for no button
 * @param addIcon the icon of that button
 */
@Composable
public fun ChecklistTemplate(
    title: String,
    items: List<ChecklistItem>,
    onToggle: (ChecklistItem) -> Action,
    onAdd: Action? = null,
    addIcon: ImageProvider = ImageProvider(R.drawable.widgetkit_add),
    onClick: Action? = null,
) {
    val done = items.count { it.isDone }
    val progress = if (items.isEmpty()) 0f else done / items.size.toFloat()
    when (WidgetLayout.current()) {
        WidgetLayout.Small, WidgetLayout.Wide -> WidgetFrame(onClick) { size ->
            val isSmall = size.width < 200.dp
            Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                ProgressRings(listOf(Ring(title, progress)), minOf(size.height, if (isSmall) 56.dp else 72.dp)) {
                    Label("$done/${items.size}", 14.sp, weight = FontWeight.Bold)
                }
                Space(if (isSmall) 10.dp else 14.dp)
                Column(GlanceModifier.defaultWeight()) {
                    Label(title, 13.sp, GlanceTheme.colors.onSurfaceVariant, FontWeight.Medium)
                    Label(items.firstOrNull { !it.isDone }?.text ?: "All done", if (isSmall) 15.sp else 16.sp, weight = FontWeight.Medium, maxLines = 2)
                }
            }
        }

        WidgetLayout.Tall, WidgetLayout.Large -> WidgetFrame(onClick) {
            Column(GlanceModifier.fillMaxSize()) {
                Header(title, trailing = "$done of ${items.size}".takeIf { items.isNotEmpty() }) {
                    if (onAdd != null) {
                        Space(10.dp)
                        Box(
                            GlanceModifier.size(32.dp).cornerRadius(16.dp).background(GlanceTheme.colors.primary).clickable(onAdd),
                            Alignment.Center,
                        ) {
                            Icon(addIcon, 20.dp, GlanceTheme.colors.onPrimary, "Add")
                        }
                    }
                }
                Space(6.dp)
                if (items.isEmpty()) {
                    Box(GlanceModifier.fillMaxSize(), Alignment.Center) { Label("Nothing to do", 14.sp, GlanceTheme.colors.onSurfaceVariant) }
                } else {
                    LazyColumn(GlanceModifier.fillMaxSize()) {
                        items(items, itemId = { it.id }) { item -> Item(item, onToggle(item)) }
                    }
                }
            }
        }
    }
}

/** Not the check box of Glance, because that one can't use the colors of the wallpaper. */
@Composable
private fun Item(item: ChecklistItem, onToggle: Action) {
    val colors = GlanceTheme.colors
    Row(GlanceModifier.fillMaxWidth().padding(vertical = 7.dp).clickable(onToggle), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            ImageProvider(if (item.isDone) R.drawable.widgetkit_checked else R.drawable.widgetkit_unchecked),
            22.dp,
            if (item.isDone) colors.primary else colors.onSurfaceVariant,
            if (item.isDone) "Done" else "Not done",
        )
        Space(12.dp)
        Text(
            item.text,
            GlanceModifier.defaultWeight(),
            TextStyle(
                color = if (item.isDone) colors.onSurfaceVariant else colors.onSurface,
                fontSize = 15.sp,
                textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None,
            ),
            maxLines = 1,
        )
    }
}
