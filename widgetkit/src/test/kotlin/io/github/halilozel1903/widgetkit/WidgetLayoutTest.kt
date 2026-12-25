package io.github.halilozel1903.widgetkit

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.junit.Test
import kotlin.test.assertEquals

class WidgetLayoutTest {
    @Test
    fun `the sizes of a phone get the layout they are made for`() {
        assertEquals(WidgetLayout.Small, WidgetLayout.of(DpSize(172.dp, 100.dp)))
        assertEquals(WidgetLayout.Wide, WidgetLayout.of(DpSize(360.dp, 100.dp)))
        assertEquals(WidgetLayout.Tall, WidgetLayout.of(DpSize(172.dp, 216.dp)))
        assertEquals(WidgetLayout.Large, WidgetLayout.of(DpSize(360.dp, 216.dp)))
    }

    @Test
    fun `one cell is small`() {
        assertEquals(WidgetLayout.Small, WidgetLayout.of(DpSize(57.dp, 80.dp)))
    }
}
