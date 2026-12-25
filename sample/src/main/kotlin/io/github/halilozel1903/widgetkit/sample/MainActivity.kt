package io.github.halilozel1903.widgetkit.sample

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GalleryApp(onAdd = ::add, onShown = { Log.i("SampleScene", "SCENE_READY gallery") })
        }
        // scripts/screenshots.sh puts the widgets on the home screen with this.
        val requested = Showcase.entries.find { it.name.equals(intent.getStringExtra("add"), ignoreCase = true) }
        if (savedInstanceState == null && requested != null) add(requested)
    }

    /** Asks the launcher to put the widget on the home screen. */
    private fun add(item: Showcase) {
        lifecycleScope.launch {
            // Only an app that is on the screen may ask.
            lifecycle.withResumed {}
            GlanceAppWidgetManager(this@MainActivity).requestPinGlanceAppWidget(item.receiver, item.widget)
        }
    }
}

/** The widgets in the order in which the app shows them. */
enum class Showcase(val title: String, val widget: DaybookWidget, val receiver: Class<out GlanceAppWidgetReceiver>) {
    Rings("Goals", RingsWidget(), RingsReceiver::class.java),
    Stat("Steps", StatWidget(), StatReceiver::class.java),
    Checklist("Today", ChecklistWidget(), ChecklistReceiver::class.java),
    Heatmap("Reading", HeatmapWidget(), HeatmapReceiver::class.java),
    Agenda("Agenda", AgendaWidget(), AgendaReceiver::class.java),
    Actions("New", ActionsWidget(), ActionsReceiver::class.java),
}
