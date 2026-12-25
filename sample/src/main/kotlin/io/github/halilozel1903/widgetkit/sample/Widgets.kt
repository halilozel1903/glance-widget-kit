package io.github.halilozel1903.widgetkit.sample

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.color.ColorProvider
import io.github.halilozel1903.widgetkit.ActionsTemplate
import io.github.halilozel1903.widgetkit.AgendaEvent
import io.github.halilozel1903.widgetkit.AgendaTemplate
import io.github.halilozel1903.widgetkit.ChecklistTemplate
import io.github.halilozel1903.widgetkit.HeatmapTemplate
import io.github.halilozel1903.widgetkit.QuickAction
import io.github.halilozel1903.widgetkit.Ring
import io.github.halilozel1903.widgetkit.RingsTemplate
import io.github.halilozel1903.widgetkit.StatTemplate

/** What all widgets here have in common: the colors of the wallpaper, and a layout for the exact size. */
abstract class DaybookWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) = provideContent {
        GlanceTheme { Content() }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) = provideContent {
        GlanceTheme { Content() }
    }

    @Composable
    abstract fun Content()
}

@Composable
private fun openApp(): Action = actionStartActivity(Intent(LocalContext.current, MainActivity::class.java))

class StatWidget : DaybookWidget() {
    @Composable
    override fun Content() = StatTemplate(Daybook.steps, ImageProvider(R.drawable.ic_steps), openApp())
}

class RingsWidget : DaybookWidget() {
    @Composable
    override fun Content() = RingsTemplate(
        "Goals",
        listOf(
            Ring("Move", 0.84f, "8,412", ColorProvider(Color(0xFFD6336C), Color(0xFFFF7FA8))),
            Ring("Read", 0.62f, "19 min", ColorProvider(Color(0xFF2B8A3E), Color(0xFF7EDB92))),
            Ring("Sleep", 0.93f, "7h 26m", ColorProvider(Color(0xFF1C7ED6), Color(0xFF7CC0FF))),
        ),
        openApp(),
    )
}

class ChecklistWidget : DaybookWidget() {
    @Composable
    override fun Content() {
        // Glance keeps a widget running for a while after a change, and a second change only shows when it is state.
        val context = LocalContext.current
        val daybook = remember { Daybook(context) }
        val tasks by remember { daybook.taskChanges }.collectAsState(daybook.tasks)
        ChecklistTemplate(
            title = "Today",
            items = tasks,
            onToggle = { actionRunCallback<ToggleTask>(actionParametersOf(ToggleTask.Id to it.id)) },
            onAdd = openApp(),
            onClick = openApp(),
        )
    }
}

class ToggleTask : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        Daybook(context).toggle(parameters[Id] ?: return)
        ChecklistWidget().updateAll(context)
    }

    companion object {
        val Id = ActionParameters.Key<Long>("id")
    }
}

class AgendaWidget : DaybookWidget() {
    @Composable
    override fun Content() = AgendaTemplate(
        Daybook.weekday,
        Daybook.day,
        listOf(
            AgendaEvent("Design review", "10:00 to 10:45", "Room 4"),
            AgendaEvent("Lunch with Mara", "12:30", "Corner Bakery", ColorProvider(Color(0xFFE8590C), Color(0xFFFFA66B))),
            AgendaEvent("Swimming", "18:00 to 19:00", "City pool", ColorProvider(Color(0xFF0C8599), Color(0xFF66D9E8))),
            AgendaEvent("Call home", "20:30", color = ColorProvider(Color(0xFF9C36B5), Color(0xFFE599F7))),
        ),
        openApp(),
    )
}

class HeatmapWidget : DaybookWidget() {
    @Composable
    override fun Content() = HeatmapTemplate(
        "Reading",
        "${Daybook.Streak} day streak",
        Daybook.reading,
        Daybook.daysLeftInWeek,
        ImageProvider(R.drawable.ic_book),
        onClick = openApp(),
    )
}

class ActionsWidget : DaybookWidget() {
    @Composable
    override fun Content() = ActionsTemplate(
        listOf(
            QuickAction("Note", ImageProvider(R.drawable.ic_pencil), openApp()),
            QuickAction("Record", ImageProvider(R.drawable.ic_mic), openApp()),
            QuickAction("Photo", ImageProvider(R.drawable.ic_camera), openApp()),
            QuickAction("Task", ImageProvider(R.drawable.ic_check), openApp()),
            QuickAction("Timer", ImageProvider(R.drawable.ic_timer), openApp()),
            QuickAction("Search", ImageProvider(R.drawable.ic_search), openApp()),
        ),
    )
}

class StatReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = StatWidget()
}

class RingsReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = RingsWidget()
}

class ChecklistReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = ChecklistWidget()
}

class AgendaReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = AgendaWidget()
}

class HeatmapReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = HeatmapWidget()
}

class ActionsReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = ActionsWidget()
}
