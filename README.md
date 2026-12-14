# Padyak

A social app for Filipino cyclists: group rides, ride tracking, and crash alerts.
v1 runs on **fake data**, so every screen works on an emulator with no backend.

## Architecture

**Clean Architecture + MVVM, with MVI on each screen.**

```
UI (Compose)  ──Intent──▶  ViewModel  ──▶  UseCase  ──▶  Repository (interface)
     ▲                        │                               ▲
     └──────── State ─────────┘                               │
     └──────── Effect (navigate, toast) ─┘          Fake*Repository (core:data)
```

- **State**: one data class with everything the screen draws.
- **Intent**: what the user did (`PostClicked`, `PaceSelected`...).
- **Effect**: one-time events (`OpenSummary`, `ShowMessage`).
- Every screen has the same 4 files: `XContract.kt`, `XViewModel.kt`, `XScreen.kt`, plus its feature's `navigation/`.
- `XRoute` connects the ViewModel. `XScreen` is stateless and has a `@Preview`.

## Modules

| Module | What lives there |
|---|---|
| `:app` | `MainActivity`, Hilt `Application`, NavHost, bottom bar |
| `:core:common` | `MviViewModel` base class, text formatters |
| `:core:designsystem` | Colors, typography, theme, shared composables (`RouteMap`, `StatCard`, buttons) |
| `:core:domain` | Models, repository interfaces, use cases. Pure Kotlin, no Android |
| `:core:data` | Repository implementations (fake for v1) + Hilt bindings |
| `:feature:feed` | Feed |
| `:feature:record` | Record ride + Ride summary |
| `:feature:grouprides` | Group rides list + detail |
| `:feature:safety` | Crash detected / SOS |
| `:feature:profile` | Profile |

Feature modules never depend on each other. `:app` wires navigation between them.

## Ride tracking (real GPS)

```
RecordScreen ─asks permission─▶ RecordViewModel ─▶ StartRideUseCase
                                                        │
                    RideTrackingRepositoryImpl ◀────────┘
                     ├─ LocationTracker      (FusedLocationProvider → Flow<Location>)
                     ├─ RideStatsCalculator  (distance, speed, climb, GPS noise filters)
                     └─ RideTrackingService  (foreground notification, keeps recording with screen off)
```

Test on the emulator: start a ride, then open **Extended controls (⋯) → Location → Routes**,
pick two points, and press **Play route**. Or just ride around with a real phone.

## Going from fake to real

Only `:core:data` changes. Write a real class that implements the same interface
(for example `FirebaseFeedRepository : FeedRepository`) and swap it in `DataModule`.

- Ride tracking is **real GPS** (`RideTrackingRepositoryImpl` + `RideTrackingService`).
  For a demo without moving, bind `FakeRideTrackingRepository` in `DataModule` instead.
- `RouteMap` draws a simple map preview. Replace it with MapLibre + OpenStreetMap.
- Fonts use the system default. Add Space Grotesk + Inter to match the design.
