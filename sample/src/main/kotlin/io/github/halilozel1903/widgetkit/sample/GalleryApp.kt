package io.github.halilozel1903.widgetkit.sample

import android.appwidget.AppWidgetHostView
import android.os.Build
import android.view.ViewGroup
import android.widget.RemoteViews
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.glance.appwidget.compose

/** Every widget in the shapes that it can have. They are the real ones, only not on a home screen. */
@Composable
fun GalleryApp(onAdd: (Showcase) -> Unit = {}, onShown: () -> Unit = {}) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val colors = when {
        Build.VERSION.SDK_INT >= 31 -> if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        isDark -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(colors) {
        LazyColumn(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceDim),
            contentPadding = WindowInsets.systemBars.asPaddingValues().let {
                PaddingValues(top = it.calculateTopPadding() + 20.dp, bottom = it.calculateBottomPadding() + 32.dp)
            },
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            item {
                Text(
                    "Daybook",
                    Modifier.padding(horizontal = 24.dp),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            items(Showcase.entries) { Section(it, onAdd) }
        }
    }
    LaunchedEffect(Unit) { onShown() }
}

@Composable
private fun Section(item: Showcase, onAdd: (Showcase) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(item.title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleLarge)
            FilledTonalButton({ onAdd(item) }) { Text("Add to home") }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 24.dp), Arrangement.spacedBy(16.dp)) {
            item.sizes.forEach { WidgetView(item.widget, it) }
        }
    }
}

private val Showcase.sizes: List<DpSize>
    get() {
        val large = DpSize(360.dp, 220.dp)
        val tall = DpSize(172.dp, 200.dp)
        val wide = DpSize(360.dp, 100.dp)
        val small = DpSize(172.dp, 100.dp)
        return if (this == Showcase.Actions) listOf(wide, small, tall) else listOf(large, tall, wide, small)
    }

/** Shows a widget the way a launcher does. */
@Composable
fun WidgetView(widget: DaybookWidget, size: DpSize, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val views by produceState<RemoteViews?>(null, widget, size) {
        Daybook(context).taskChanges.collect { value = widget.compose(context, size = size) }
    }
    Box(modifier.size(size)) {
        views?.let { WidgetHost(it) }
    }
}

/** Lists in widgets only work in the view that launchers use. */
@Composable
fun WidgetHost(views: RemoteViews) {
    AndroidView(::AppWidgetHostView, Modifier.fillMaxSize()) { host ->
        host.removeAllViews()
        host.addView(views.apply(host.context, host), ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    }
}
