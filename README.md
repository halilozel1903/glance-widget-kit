<p align="center">
  <img src="docs/banner.jpg" alt="Widgets with progress rings, a bar chart, a heatmap, a checklist and two buttons, in front of an evening sky" width="100%">
</p>

<p align="center">
  <a href="https://github.com/halilozel1903/glance-widget-kit/actions/workflows/ci.yml"><img src="https://github.com/halilozel1903/glance-widget-kit/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://jitpack.io/#halilozel1903/glance-widget-kit"><img src="https://jitpack.io/v/halilozel1903/glance-widget-kit.svg" alt="JitPack"></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.5">
  <img src="https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white" alt="minSdk 24">
  <img src="https://img.shields.io/badge/Jetpack%20Glance-1.2-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Glance 1.2">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT License"></a>
</p>

**glance-widget-kit** has the widgets that most apps need, ready to fill in: a number with its history, progress rings, a checklist, an agenda, a habit heatmap and a row of buttons. Each one has a layout for every size that people can drag it to. The charts can be used on their own too, since [Jetpack Glance](https://developer.android.com/develop/ui/compose/glance) has none.

```kotlin
class StepsWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) = provideContent {
        GlanceTheme {
            StatTemplate(Stat("Steps", "8,412", change = "+12%", history = week))
        }
    }
}
```

## Screenshots

CI puts the widgets of the sample app on the home screen of a Pixel 7 emulator, ticks off a task there, and captures these. The numbers and appointments are demo content.

| Home screen | Home screen | Dark theme | Sample app |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/home-goals.png" alt="Home screen with progress rings, steps, a reading heatmap and buttons" width="210"> | <img src="docs/screenshots/home-today.png" alt="Home screen with an agenda and a checklist" width="210"> | <img src="docs/screenshots/home-today-dark.png" alt="The same home screen in the dark theme, with one more task done" width="210"> | <img src="docs/screenshots/app-gallery.png" alt="The sample app, with every widget in several sizes" width="210"> |

## The templates

| Template | Small | Wide | Tall | Large |
| --- | --- | --- | --- | --- |
| `StatTemplate` | the number | with a line and the change | with a line under it | with labelled bars |
| `RingsTemplate` | rings and values | rings and names | large rings | rings and bars |
| `ChecklistTemplate` | how much is done, and the next task | the same with more room | a list to tick off | a list to tick off |
| `AgendaTemplate` | the next event | the next two | the date over a list | the date next to a list |
| `HeatmapTemplate` | three weeks | next to the headline | under the headline | several months |
| `ActionsTemplate` | two buttons | four | four in two rows | up to eight |

And the parts they are made of: `ProgressRings`, `Sparkline`, `Bars`, `Heatmap`, `ProgressBar` and `WidgetFrame`.

- **The colors of the wallpaper.** Everything uses `GlanceTheme`, so it follows Material You and the dark theme.
- **Charts that switch with the theme.** They are pictures without a color, and the launcher adds the color. A change to the dark theme needs no update of the widget.
- **Easy on memory.** Those pictures take a quarter of the usual space, which matters because Android limits what a widget may use.

## Installation

Add JitPack to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Then add the dependency. It brings Glance with it.

```kotlin
dependencies {
    implementation("com.github.halilozel1903.glance-widget-kit:glance-widget-kit:1.0.0")
}
```

It needs `compileSdk` 37.2 or newer and works from Android 7 (API 24).

## Usage

A widget also needs a receiver and an entry in the manifest. The [Glance guide](https://developer.android.com/develop/ui/compose/glance/create-app-widget) shows both, and the `sample` module has six of them to copy.

Use `SizeMode.Exact`, or `SizeMode.Responsive` with one size for each layout. With `SizeMode.Single` a widget keeps the layout of its smallest size.

**Goals**

```kotlin
RingsTemplate(
    "Goals",
    listOf(
        Ring("Move", 0.84f, "8,412", ColorProvider(day = Pink, night = LightPink)),
        Ring("Read", 0.62f, "19 min"),
        Ring("Sleep", 0.93f, "7h 26m"),
    ),
)
```

**A checklist that works on the home screen**

```kotlin
val tasks by repository.tasks.collectAsState(emptyList())

ChecklistTemplate(
    title = "Today",
    items = tasks.map { ChecklistItem(it.id, it.text, it.isDone) },
    onToggle = { actionRunCallback<ToggleTask>(actionParametersOf(TaskId to it.id)) },
    onAdd = actionStartActivity<NewTaskActivity>(),
)

class ToggleTask : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        repository.toggle(parameters[TaskId] ?: return)
        TasksWidget().updateAll(context)
    }
}
```

Collect the tasks as state, as above. Glance keeps a widget running for a while after a change, and a second change in that time doesn't show otherwise.

**A habit**

```kotlin
HeatmapTemplate(
    title = "Reading",
    headline = "24 day streak",
    values = minutesPerDay.map { it / 60f },   // from 0 to 1, today at the end
    daysLeftInWeek = 7 - LocalDate.now().dayOfWeek.value,
)
```

**A layout of your own**

`WidgetFrame` gives it the same background and corners, and tells it how much room there is. `WidgetLayout.current()` is the shape of the widget.

```kotlin
WidgetFrame(onClick = actionStartActivity<MainActivity>()) { size ->
    when (WidgetLayout.current()) {
        WidgetLayout.Small, WidgetLayout.Tall -> Sparkline(prices, size.width, size.height)
        else -> Row {
            Sparkline(prices, size.width / 2, size.height)
            Bars(volumes, size.width / 2, size.height)
        }
    }
}
```

## Good to know

- A widget is wide from 240 dp and tall from 150 dp. On a phone that is about three cells in width and two in height.
- Charts take their size as a parameter and not from a modifier, because they are drawn before the launcher lays out the widget.
- Up to four rings fit into `ProgressRings`. The others are left out.
- Lists scroll on the home screen. If you show a widget inside your app with `RemoteViews.apply`, use an `AppWidgetHostView` as the parent, or lists stay empty. `WidgetHost` in the sample does that.

## Sample app

The `sample` module is **Daybook**, with all six widgets and a button for each that adds it to the home screen.

```bash
./gradlew :sample:installDebug
```

## License

MIT, see [LICENSE](LICENSE).
