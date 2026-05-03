# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

Build / install / test (run from repo root):

- `./gradlew :app:assembleDebug` — build debug APK
- `./gradlew :app:installDebug` — install on a connected device/emulator
- `./gradlew :app:testDebugUnitTest` — JVM unit tests (`app/src/test/`)
- `./gradlew :app:assembleDebugAndroidTest` — compile (only) the instrumented test APK
- `./gradlew :app:connectedDebugAndroidTest` — run the instrumented Room DAO tests on a connected device/emulator (`app/src/androidTest/`)
- Run a single unit test: `./gradlew :app:testDebugUnitTest --tests "com.blueray.claudedemo.TodoDetailsViewModelTest.saveNow flushes immediately"`
- Run a single instrumented test: `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.blueray.claudedemo.TodoDaoTest#applyOrder_assigns_sequential_positions`

## Toolchain quirks

- **AGP 9 auto-applies the Kotlin Android plugin.** Do not add `alias(libs.plugins.kotlin.android)` — it errors with `Cannot add extension with name 'kotlin'`. The `kotlin-android` alias exists in `libs.versions.toml` but is intentionally not applied. Only `kotlin-compose` and `ksp` are applied in `app/build.gradle.kts`.
- **`android.disallowKotlinSourceSets=false` is set in `gradle.properties`.** This is required because KSP still registers generated dirs via the legacy `kotlin.sourceSets` DSL, which AGP 9's "built-in Kotlin" disallows by default. Revisit when KSP catches up.
- The Compose warning about `SwipeToDismissBox(confirmValueChange = …)` deprecation is pre-existing and non-blocking; the row swipe relies on it to veto the dismissal and open a confirm dialog instead.

## Architecture

Single-module Android app. Single `MainActivity` (`AppCompatActivity`) hosts a Compose `NavHost` with two destinations: list and details.

### Layers

- `data/` — Room. `Todo` entity, `TodoDao` (Flow-based), `TodoDatabase` (singleton via `TodoDatabase.get(context)`), `TodoRepository`. The DAO is the only thing that touches SQL; the repository wraps it with semantic methods (e.g. `create()` computes the new top position).
- `ui/list/`, `ui/details/` — one screen + one ViewModel each. Screens are stateless; ViewModels expose `StateFlow` consumed via `collectAsStateWithLifecycle()`.
- `ui/nav/TodoNavHost.kt` — routes. Details takes a `Long` navArg `todoId`.
- `di/AppModule.kt` — Koin module wiring `TodoDatabase`, `TodoDao`, `TodoRepository`, and both ViewModels. `ClaudeDemoApp.onCreate` calls `startKoin`.

### Things that look subtle but matter

- **Details auto-save is debounced (300ms) via a `StateFlow` pipeline in `TodoDetailsViewModel`.** Back press, `Check` button, and `onDispose` all also call `saveNow()`. The VM holds a `deleted` flag so a delete cannot race the dispose-time save and resurrect a row.
- **List ordering is `position ASC, createdAt DESC`.** Manual reorder writes sequential positions through `TodoDao.applyOrder(orderedIds)` in a `@Transaction`. New items are placed at the top by setting `position = (currentMin) - 1` in `TodoRepository.create()`.
- **`TodoListViewModel` uses an `orderOverride` flow** to mirror drag-and-drop locally so the list does not snap back during the round-trip to the DB. It self-clears once the DB-emitted order matches.
- **Selection mode (multi-delete) is independent of `selectedIds`.** `selectionMode: StateFlow<Boolean>` is set true by `enterSelectionMode()` (via the Checklist top-bar icon) or any selection toggle. The contextual top bar shows even with zero items selected so the user can still see the Delete affordance.
- **Both the row swipe and the bulk-delete go through a confirm `AlertDialog`.** The swipe uses `confirmValueChange = false` to snap back and open the dialog rather than dismissing.

### Schema migrations

- Schemas are exported to `app/schemas/` (`exportSchema = true`). Always bump the `version` in `@Database` and add a `Migration` to `TodoDatabase.addMigrations(...)` rather than relying on destructive fallback. Existing migration `MIGRATION_1_2` adds `priority`/`dueDate`/`position` and backfills `position = -createdAt` so pre-v2 rows preserve their newest-first order.

### Localization

- All UI strings live in `res/values/strings.xml`; Arabic translations in `res/values-ar/strings.xml`. `Priority.labelRes` is a `@param:StringRes`; `formatDueDate(epochMs, resources)` uses string resources for relative dates ("Today", "in %1$dd", etc.).
- In-app language switch is implemented via `AppCompatDelegate.setApplicationLocales(...)` from `ui/list/LanguageDialog.kt`. **It only works because `MainActivity` extends `AppCompatActivity` and `Theme.ClaudeDemo` parents `Theme.AppCompat.DayNight.NoActionBar`** — both are required for the auto-recreate path on API < 33. The dialog also calls `activity.recreate()` explicitly as a belt-and-braces measure.
- `res/xml/locales_config.xml` + `android:localeConfig` enables the system per-app language picker on Android 13+; both pickers share the same backing store.

### Dependencies of note

- Reorderable drag/drop: `sh.calvin.reorderable` (`ReorderableItem` + `rememberReorderableLazyListState`).
- DI: Koin 4.x — note ViewModel DSL is `org.koin.core.module.dsl.viewModel`, not the deprecated `org.koin.androidx.viewmodel.dsl.viewModel`.
