package io.github.halilozel1903.widgetkit

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

/**
 * The background of a widget: the color of the theme, the corners of the launcher, and room around the content.
 *
 * All templates use it. Use it for your own content to make it fit in with them.
 *
 * @param onClick what a tap on the widget does
 * @param padding the room around the content
 * @param content gets the size that is left for it
 */
@Composable
public fun WidgetFrame(
    onClick: Action? = null,
    padding: Dp = 16.dp,
    content: @Composable (DpSize) -> Unit,
) {
    val size = LocalSize.current
    val background = GlanceTheme.colors.widgetBackground
    var modifier = GlanceModifier.fillMaxSize().appWidgetBackground()
    modifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        modifier.background(background).cornerRadius(android.R.dimen.system_app_widget_background_radius)
    } else {
        // Older launchers have no radius of their own and can't cut off corners.
        modifier.background(ImageProvider(R.drawable.widgetkit_background), colorFilter = ColorFilter.tint(background))
    }
    if (onClick != null) modifier = modifier.clickable(onClick)
    Box(modifier.padding(padding), Alignment.Center) {
        content(DpSize((size.width - padding * 2).coerceAtLeast(0.dp), (size.height - padding * 2).coerceAtLeast(0.dp)))
    }
}

/** The name of the widget, with an icon before it and something after it. */
@Composable
internal fun Header(
    title: String,
    icon: ImageProvider? = null,
    trailing: String? = null,
    action: @Composable () -> Unit = {},
) {
    Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(icon, 18.dp, GlanceTheme.colors.primary)
            Space(8.dp)
        }
        Label(title, 14.sp, GlanceTheme.colors.onSurfaceVariant, FontWeight.Medium, GlanceModifier.defaultWeight())
        if (trailing != null) Label(trailing, 14.sp, GlanceTheme.colors.primary, FontWeight.Medium)
        action()
    }
}

/** One line of text. */
@Composable
internal fun Label(
    text: String,
    size: TextUnit,
    color: ColorProvider = GlanceTheme.colors.onSurface,
    weight: FontWeight = FontWeight.Normal,
    modifier: GlanceModifier = GlanceModifier,
    align: TextAlign = TextAlign.Start,
    maxLines: Int = 1,
) {
    Text(text, modifier, TextStyle(color, size, weight, textAlign = align), maxLines)
}

@Composable
internal fun Icon(icon: ImageProvider, size: Dp, color: ColorProvider, description: String? = null) {
    Image(icon, description, GlanceModifier.size(size), colorFilter = ColorFilter.tint(color))
}

@Composable
internal fun Space(size: Dp) {
    Spacer(GlanceModifier.width(size).height(size))
}
