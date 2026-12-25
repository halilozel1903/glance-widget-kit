package io.github.halilozel1903.widgetkit.sample

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import io.github.halilozel1903.widgetkit.ChecklistItem
import io.github.halilozel1903.widgetkit.Stat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

/** What the widgets show. Only the tasks can be changed. Everything else is made up for the sample. */
class Daybook(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("daybook", Context.MODE_PRIVATE)

    val tasks: List<ChecklistItem>
        get() {
            val done = preferences.getStringSet("done", null) ?: setOf("1", "4")
            return Tasks.mapIndexed { index, text -> ChecklistItem(index.toLong(), text, index.toString() in done) }
        }

    /** The tasks, and again after each change. */
    val taskChanges: Flow<List<ChecklistItem>>
        get() = callbackFlow {
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(tasks) }
            preferences.registerOnSharedPreferenceChangeListener(listener)
            trySend(tasks)
            awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
        }

    fun toggle(id: Long) {
        val done = tasks.filter { it.isDone != (it.id == id) }.map { it.id.toString() }.toSet()
        preferences.edit { putStringSet("done", done) }
    }

    companion object {
        private val Tasks = listOf("Water the plants", "Call the dentist", "Send the invoice", "Buy oat milk", "Fix the bike light", "Pack for the weekend")

        private val today: Calendar get() = Calendar.getInstance()

        val weekday: String get() = SimpleDateFormat("EEEE", Locale.ENGLISH).format(today.time)

        val day: String get() = today[Calendar.DAY_OF_MONTH].toString()

        /** Weeks start on Monday, so this is 6 on that day. */
        val daysLeftInWeek: Int get() = 6 - (today[Calendar.DAY_OF_WEEK] + 5) % 7

        val steps: Stat
            get() {
                val names = "MTWTFSS"
                val now = 6 - daysLeftInWeek
                return Stat(
                    title = "Steps",
                    value = "8,412",
                    change = "+12%",
                    history = listOf(6200f, 7400f, 5100f, 9800f, 6900f, 7500f, 8412f),
                    labels = List(7) { names[(now + 1 + it) % 7].toString() },
                )
            }

        /** Half a year of reading, a little more on some days than on others. */
        val reading: List<Float> = Random(6).let { random ->
            List(200) { day ->
                val isInStreak = day >= 200 - Streak
                if (!isInStreak && (day == 199 - Streak || random.nextFloat() < 0.3f)) 0f else 0.15f + random.nextFloat() * 0.85f
            }
        }

        const val Streak = 24
    }
}
