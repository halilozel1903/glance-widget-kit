package io.github.halilozel1903.widgetkit

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.LocalSize

/** The four shapes that a widget can have. The templates look different in each of them. */
public enum class WidgetLayout {
    /** Two cells side by side, or one. */
    Small,

    /** One row across the screen. */
    Wide,

    /** Two by two cells, or narrow and higher. */
    Tall,

    /** Everything that is wide and has more than one row. */
    Large;

    public companion object {
        /** The layout for a size. */
        public fun of(size: DpSize): WidgetLayout {
            val isWide = size.width >= WideFrom
            val isTall = size.height >= TallFrom
            return when {
                isWide && isTall -> Large
                isWide -> Wide
                isTall -> Tall
                else -> Small
            }
        }

        /** The layout of the widget that is being composed. */
        @Composable
        public fun current(): WidgetLayout = of(LocalSize.current)

        private val WideFrom = 240.dp
        private val TallFrom = 150.dp
    }
}
