# CLAUDE.md

Guidance for Claude Code when working in this repository.

## What this is

An Android Formula 1 companion app (schedule, drivers, teams/constructors) written in Kotlin
with Jetpack Compose. Built by a single developer as a practical exercise in Google's
recommended clean-architecture layering. Data comes from the
[Jolpica F1 API](https://github.com/jolpica/jolpica-f1) (an Ergast-compatible endpoint),
requested at `https://api.jolpi.ca/ergast/` — see `di/NetworkModule.kt`.

Single Gradle module: `:app`. Package root: `com.edwinkapkei.formula1`.

## Layering

```
data/         DTOs, API client, repository implementation
  api/            F1APIService.kt — Ktor GET calls (f1/{year}/races, driverstandings, drivers, constructorstandings)
  model/          kotlinx.serialization @Serializable DTOs, one subpackage per feature (schedule/driver/constructor)
  repository/     MainRepositoryImpl + dataSource/ (interface) + dataSourceImpl/ (Ktor-backed impl)

domain/       Feature-agnostic business layer
  usecase/        One class per use case (e.g. GetCurrentScheduleUseCase), thin wrapper calling the repository
  repository/     MainRepository interface that data/repository implements
  fakeusecase/    Fake use cases (e.g. FakeGetCurrentScheduleUseCase) used by tests/previews instead of hitting the network

di/           Koin modules: NetworkModule, RepositoryModule, RemoteDataSourceModule, UseCaseModule.
              Per-screen ViewModel modules are NOT centralized here — each is declared at the
              bottom of its own file in views/viewmodel/ (e.g. scheduleViewModelModule in ScheduleViewModel.kt).

views/        UI layer
  schedule/, drivers/, constructors/   One screen per feature, each a single *Screen.kt file containing:
                                        the screen composable, list composable, item composable, a
                                        @Preview, and a sample-data function at the bottom (e.g. getSchedule())
                                        used only by the preview.
  viewmodel/      One ViewModel per screen. Pattern: MutableStateFlow<UiState> with
                  isLoading/data/error fields, updated via _uiState.update { }. API results are
                  wrapped in utilities/RequestState (Success/Error/Exception) and mapped through
                  ErrorProcessing.getErrorMessage.
  theme/          Color.kt, Type.kt (Titillium Web font family, SIL OFL-licensed — AppFont.TitilliumWeb), Theme.kt (Formula1Theme)
  common/         Shared composables: LoadingScreen, ErrorDialog
  DashboardActivity.kt   Hosts the bottom NavigationBar + NavHost wiring the three screens
                          (DashboardRoutes enum: Schedule, Drivers, Teams). Also owns the
                          dark/light theme toggle state passed into Formula1Theme.

utilities/    CustomDateFormatter (all date/time parsing & formatting — always add new date logic
              here rather than inline in a screen), RequestState, ErrorProcessing, NetworkCheck.
```

## Conventions

- **Screens are single-file.** Don't split a screen's composables across multiple files — follow
  the existing pattern in `ScheduleScreen.kt` / `TeamsScreen.kt` / `DriversScreen.kt`.
- **DI**: Koin, not Hilt. Screens fetch their ViewModel via `koinViewModel<XViewModel>()`.
- **Networking**: Ktor client + kotlinx.serialization, not Retrofit.
- **Images**: Coil3 (`coil3.compose.AsyncImage`), not Coil2 or Glide.
- **Logging**: Timber.
- **Formatting**: Spotless with ktfmt, kotlinlang style (`com.diffplug.spotless` plugin) — run
  `./gradlew spotlessCheck` / `./gradlew spotlessApply`. (Migrated off ktlint due to
  [pinterest/ktlint#2703](https://github.com/pinterest/ktlint/issues/2703).)
- **Kotlin compilation**: AGP's built-in Kotlin support (AGP 9+) — there is no standalone
  `org.jetbrains.kotlin.android` plugin. `kotlin.plugin.compose`, `kotlin.plugin.serialization`,
  and KSP are still applied as separate plugins alongside it.
- **SDK/JVM**: minSdk 24, target/compileSdk 36, JVM 21, core library desugaring enabled.
- **Testing**: JUnit4 + Google Truth. `domain/fakeusecase/` fakes back both `src/test` and
  Compose `@Preview`s so neither needs live network access.
- Dates from the API are `yyyy-MM-dd` / `HH:mm:ss'Z'` strings — always go through
  `CustomDateFormatter`, don't hand-roll `DateTimeFormatter` patterns in screen code.

## Notable existing feature: race gap / back-to-back indicators

`ScheduleScreen.kt` inserts a connector row between every consecutive pair of races in the
`LazyColumn`, showing the days/weeks until the next round. When that gap is ≤7 days it's also a
"double header" / "triple header" F1 weekend, so the connector renders as a colored pill (with a
matching badge on the race card) instead of the plain muted gap label. The detection/grouping
lives in `computeBackToBackChain()` and `buildScheduleEntries()` near the top of the file; the
sealed `ScheduleEntry` type (`RaceEntry` / `ConnectorEntry`, where `ConnectorEntry.type` is
nullable — null means "just a normal gap") is what lets the list render a connector between two
`RaceItem`s without disturbing the normal item spacing. If F1 ever schedules 4+ races in a row,
the same chain-length logic handles it — only the triple-header label branch would need
adjusting.

## Gradle / JDK toolchain

`gradle/gradle-daemon-jvm.properties` pins the Gradle daemon to a JetBrains-vendor JDK 21
toolchain. On this dev machine that's satisfied by the JBR install at
`C:\Users\<user>\.jdks\jbr-21.0.11`, which Gradle auto-detects — `./gradlew` works normally,
including KSP/Room codegen. If `./gradlew` ever fails with "Unable to download toolchain matching
the requirements" on a machine without a matching local JDK 21 install (e.g. no Android Studio
JBR and no network for auto-provisioning), that's the toolchain resolution failing, not an app
code issue — verify Kotlin changes via the IDE's language server / `mcp__ide__getDiagnostics` in
that case instead.
