# CLAUDE.md

## Project

Moderatio is an Android app that helps users log alcohol consumption and review calorie/alcohol analysis. Built with Kotlin, Jetpack Compose, and Material 3.

Single-user, offline-first, local-only. No backend.

## Principles

- Simple over clever
- Do not overengineer
- Small, cohesive changes
- Readability and maintainability first
- Real working flows, not placeholder scaffolding

## Tech Stack

- Kotlin
- Jetpack Compose + Material 3
- ViewModel + StateFlow (unidirectional data flow)
- Room (local persistence)
- Compose Navigation (type-safe, Kotlin Serialization routes)
- Manual DI via `AppModule` (no Hilt — switch when it hurts)
- Min SDK 26 / Target SDK 35

## Repository Structure

```
app/src/main/java/com/moderatio/app/
├── di/                         # AppModule (manual DI container)
├── domain/
│   ├── model/                  # Pure Kotlin data classes (no framework deps)
│   ├── repository/             # Repository interfaces
│   └── DrinkCalculator.kt      # Alcohol/calorie calculation logic
├── data/
│   ├── local/
│   │   ├── dao/                # Room DAOs
│   │   ├── entity/             # Room entities + relation classes
│   │   ├── mapper/             # Entity <-> Domain mappers
│   │   ├── ModeratioDatabase.kt
│   │   └── Converters.kt
│   ├── repository/             # Repository implementations
│   └── seed/                   # DrinkCatalogSeed (reference data)
└── ui/
    ├── theme/                  # Material 3 theme + colors
    ├── navigation/             # Route definitions + NavHost
    ├── components/             # Reusable composables
    ├── home/                   # Home screen
    ├── session/
    │   ├── newsession/         # Time range selection
    │   ├── builder/            # Session building (add drinks, quantities)
    │   └── detail/             # Read-only session view
    ├── drinkpicker/            # Hierarchical drink selection
    └── analysis/               # Aggregate stats and breakdown
```

## Architecture

MVVM + Repository. Three layers with strict dependency direction:

- **UI** (Composables + ViewModels) depends on Domain
- **Domain** (models, repository interfaces, calculator) depends on nothing
- **Data** (Room entities, DAOs, repository impls) implements Domain interfaces

Each screen follows the pattern:
- Immutable `UiState` data class
- Sealed `Event` interface for user actions
- ViewModel exposes `StateFlow<UiState>`, composable collects via `collectAsStateWithLifecycle()`
- Wrapper composable (ViewModel wiring) + stateless Content composable (previewable)

## Data Model

Two kinds of data, kept separate:

- **Reference data** (drink catalog): 3 tables (`drink_categories`, `drink_subcategories`, `drink_options`). Explicit stable IDs. Seeded on DB creation.
- **User data** (sessions/logs): 2 tables (`drinking_sessions`, `drink_logs`). Auto-generated IDs. Logs snapshot ABV and calories from the catalog at log time.

Adding new drinks = Room migration with INSERTs (schema unchanged).

## Key Patterns

- `DrinkCalculator` is pure, stateless, and unit-tested — all alcohol/calorie math lives here
- Drink picker uses an internal state machine (`PickerLevel` enum) rather than separate nav destinations
- Data passes between screens via `SavedStateHandle` (time range, selected drink ID)
- `DrinkLog` denormalizes `drinkOptionName`, `abvPercent`, `caloriesPerServing` for historical accuracy
- Empty/loading/error states handled explicitly on every screen

## Conventions

- Idiomatic Kotlin, explicit names, focused functions
- Business logic out of composables
- Immutable UI state
- Comments only when they clarify intent or tradeoffs
- No unnecessary indirection or speculative abstractions

## Testing

Prioritize unit tests for:
- `DrinkCalculator` (pure math)
- ViewModel state transitions
- Mapper/transformation logic

Tests live in `app/src/test/`.

## Dependencies

Minimal. Only add when they provide clear value. Current stack:
- Compose BOM, Material 3, Navigation
- Room + KSP
- Lifecycle (ViewModel, runtime-compose)
- Kotlinx Serialization, Coroutines
- Desugaring (java.time on older APIs)
- Testing: JUnit, kotlin-test, Coroutines test, Turbine

## Data Files

Never commit data files. The drink catalog is seeded in code (`DrinkCatalogSeed.kt`), not from external files.

## Default Assumptions

Unless told otherwise:
- Android-only, single-user, offline-first
- No backend
- English-only UI
- Portrait-first phone experience
- WHO standard drink = 10g pure alcohol
- Calorie values are estimates (pre-seeded per drink option)
