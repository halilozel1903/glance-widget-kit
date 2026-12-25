package io.github.halilozel1903.widgetkit

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.testing.unit.GlanceAppWidgetUnitTest
import androidx.glance.appwidget.testing.unit.hasRunCallbackClickAction
import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.hasContentDescription
import androidx.glance.testing.unit.hasText
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

/** What the templates show in each of the four layouts. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TemplatesTest {
    private val small = DpSize(172.dp, 100.dp)
    private val wide = DpSize(360.dp, 100.dp)
    private val tall = DpSize(172.dp, 216.dp)
    private val large = DpSize(360.dp, 216.dp)

    private val icon = ImageProvider(R.drawable.widgetkit_add)

    private fun widget(size: DpSize, content: @Composable () -> Unit, check: GlanceAppWidgetUnitTest.() -> Unit) = runGlanceAppWidgetUnitTest {
        setContext(RuntimeEnvironment.getApplication())
        setAppWidgetSize(size)
        provideComposable { GlanceTheme { content() } }
        check()
    }

    private fun GlanceAppWidgetUnitTest.shows(vararg texts: String) = texts.forEach { onNode(hasText(it)).assertExists() }

    private fun GlanceAppWidgetUnitTest.hides(vararg texts: String) = texts.forEach { onNode(hasText(it)).assertDoesNotExist() }

    // Stat

    private val steps = Stat("Steps", "8,412", change = "+12%", history = listOf(1f, 2f, 3f), labels = listOf("Mo", "Tu", "We"))

    @Test
    fun `a small stat is only the number`() = widget(small, { StatTemplate(steps) }) {
        shows("Steps", "8,412")
        hides("+12%", "We")
    }

    @Test
    fun `a wide stat has the change`() = widget(wide, { StatTemplate(steps) }) {
        shows("Steps", "8,412", "+12%")
        hides("We")
    }

    @Test
    fun `a large stat names the bars`() = widget(large, { StatTemplate(steps) }) {
        shows("8,412", "+12%", "Mo", "Tu", "We")
    }

    @Test
    fun `a stat without a history works in all sizes`() {
        for (size in listOf(small, wide, tall, large)) widget(size, { StatTemplate(Stat("Unread", "3")) }) { shows("Unread", "3") }
    }

    // Rings

    private val rings = listOf(Ring("Move", 0.8f, "412"), Ring("Read", 0.4f, "19 min"))

    @Test
    fun `small rings show the values and wide ones the names too`() {
        widget(small, { RingsTemplate("Goals", rings) }) {
            shows("412", "19 min")
            hides("Read")
        }
        widget(wide, { RingsTemplate("Goals", rings) }) { shows("Move", "412", "Read", "19 min") }
        widget(large, { RingsTemplate("Goals", rings) }) { shows("Goals", "Move", "412", "Read", "19 min") }
    }

    // Checklist

    private class Toggle : ActionCallback {
        override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) = Unit
    }

    private val id = ActionParameters.Key<Long>("id")

    private val tasks = listOf(ChecklistItem(7, "Water the plants", isDone = true), ChecklistItem(8, "Send the invoice", isDone = false))

    @Composable
    private fun Checklist(items: List<ChecklistItem> = tasks, hasAdd: Boolean = false) = ChecklistTemplate(
        "Today",
        items,
        onToggle = { actionRunCallback<Toggle>(actionParametersOf(id to it.id)) },
        onAdd = if (hasAdd) actionRunCallback<Toggle>() else null,
    )

    @Test
    fun `a small checklist shows the next open task`() = widget(small, { Checklist() }) {
        shows("1/2", "Send the invoice")
        hides("Water the plants")
    }

    @Test
    fun `a small checklist says when all is done`() = widget(small, { Checklist(tasks.take(1)) }) {
        shows("1/1", "All done")
    }

    @Test
    fun `a tap on a task toggles that task`() = widget(large, { Checklist() }) {
        shows("1 of 2", "Water the plants", "Send the invoice")
        onAllNodes(hasRunCallbackClickAction<Toggle>(actionParametersOf(id to 7L))).assertCountEquals(1)
        onAllNodes(hasRunCallbackClickAction<Toggle>(actionParametersOf(id to 8L))).assertCountEquals(1)
        onAllNodes(hasContentDescription("Done")).assertCountEquals(1)
        onAllNodes(hasContentDescription("Not done")).assertCountEquals(1)
    }

    @Test
    fun `the button to add is only there when it does something`() {
        widget(large, { Checklist() }) { onNode(hasContentDescription("Add")).assertDoesNotExist() }
        widget(large, { Checklist(hasAdd = true) }) { onNode(hasContentDescription("Add")).assertExists() }
    }

    @Test
    fun `an empty checklist says so`() = widget(tall, { Checklist(emptyList()) }) {
        shows("Nothing to do")
        hides("0 of 0")
    }

    // Agenda

    private val events = listOf(
        AgendaEvent("Design review", "10:00", "Room 4"),
        AgendaEvent("Lunch", "12:30"),
        AgendaEvent("Swimming", "18:00"),
    )

    @Test
    fun `an agenda shows as much as fits`() {
        widget(small, { AgendaTemplate("Friday", "25", events) }) {
            shows("25", "10:00", "Design review")
            hides("Lunch", "Friday")
        }
        widget(wide, { AgendaTemplate("Friday", "25", events) }) {
            shows("Friday", "25", "Design review", "Lunch")
            hides("Swimming", "Room 4")
        }
        widget(large, { AgendaTemplate("Friday", "25", events) }) { shows("Design review", "Room 4", "Lunch", "Swimming") }
    }

    @Test
    fun `a free day is not empty`() {
        for (size in listOf(small, wide, tall, large)) {
            widget(size, { AgendaTemplate("Friday", "25", emptyList()) }) { shows("25", "Nothing planned") }
        }
    }

    // Heatmap

    @Test
    fun `a heatmap has its headline in all sizes`() {
        for (size in listOf(small, wide, tall, large)) {
            widget(size, { HeatmapTemplate("Reading", "24 day streak", List(100) { 0.5f }) }) { shows("Reading", "24 day streak") }
        }
    }

    // Actions

    private val actions = listOf("Note", "Record", "Photo", "Task", "Timer", "Search").map { QuickAction(it, icon, actionRunCallback<Toggle>()) }

    @Test
    fun `the first actions are the ones that stay`() {
        widget(small, { ActionsTemplate(actions) }) {
            shows("Note", "Record")
            hides("Photo", "Search")
        }
        widget(wide, { ActionsTemplate(actions) }) {
            shows("Note", "Task")
            hides("Timer")
        }
        widget(large, { ActionsTemplate(actions) }) { shows("Note", "Timer", "Search") }
    }

    // Frame

    @Test
    fun `the frame passes on the room that is left`() {
        var room: DpSize? = null
        widget(wide, { WidgetFrame(padding = 20.dp) { room = it } }) { awaitIdle() }
        assertEquals(DpSize(320.dp, 60.dp), room)
    }

    @Test
    @Config(sdk = [28])
    fun `it works on old versions`() = widget(large, { StatTemplate(steps) }) { shows("8,412") }
}
