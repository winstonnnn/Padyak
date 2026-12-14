# Padyak

A social app for Filipino cyclists: group rides, ride tracking, and crash alerts.
Data is stored in **Firebase** (Auth + Firestore, free Spark plan).

## Firebase setup (once)

1. Go to https://console.firebase.google.com → **Add project** → name it `Padyak` (Analytics can be off).
2. **Add app → Android**, package name `com.padyak.app`. Download **google-services.json**
   and put it in the `app/` folder. (The build fails without it.)
3. **Build → Authentication → Get started → Email/Password → Enable.**
4. **Build → Firestore Database → Create database** → pick a location near you (e.g. `asia-southeast1`)
   → start in **production mode**.
5. Firestore → **Rules** tab → paste the contents of `firestore.rules` → **Publish**.
6. Run the app, create an account. In debug builds, sample group rides are added
   automatically the first time (see `FirestoreSeeder`).

### What is stored where

| Firestore path | What |
|---|---|
| `users/{uid}` | Profile: name, town, club |
| `users/{uid}/rides/{id}` | Every ride you record (private too). Profile stats come from here |
| `posts/{id}` | Public rides shown in the feed. `rideOnBy` = who gave "Ride on" |
| `groupRides/{id}` | Group rides. `participants` = who joined |
| `users/{uid}/private/safety` | Crash detection on/off + emergency contacts (only you can read) |

After changing `firestore.rules`, paste it in the console again and **Publish**.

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
| `:app` | `MainActivity`, Hilt `Application`, sign-in gate (`MainViewModel`), NavHost, bottom bar |
| `:core:common` | `MviViewModel` base class, text formatters |
| `:core:designsystem` | Colors, typography, theme, shared composables (`RouteMap`, `StatCard`, buttons) |
| `:core:domain` | Models, repository interfaces, use cases. Pure Kotlin, no Android |
| `:core:data` | Repository implementations (Firebase, GPS) + Hilt bindings. Fake versions kept for demos |
| `:feature:auth` | Sign in / create account |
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

## Crash detection

```
Accelerometer (≥ 4 g hit) ─┐
GPS speed ─────────────────┼─▶ CrashDetectionLogic ─▶ no riding for 60 s? ─▶ CrashAlertRepositoryImpl
                           │                                                   ├─ 30 s countdown + loud notification
RideTrackingRepositoryImpl ┘                                                   ├─ app opens the SOS screen
                                                                               └─ SMS with Google Maps link (EmergencySmsSender)
```

- Only runs while a ride is **recording** and crash detection is **on** (Safety tab).
- **Test crash alert** in the Safety tab runs the countdown without sending any text.
- SMS is sent from the rider's own SIM (no paid API). **Google Play restricts `SEND_SMS`**:
  before publishing, submit Play's permission declaration or swap `EmergencySmsSender`
  for another way to alert contacts.
- Tune the thresholds in `CrashDetectionLogic` after real test rides (unit tests in `core/data/src/test`).

## Going from fake to real

Only `:core:data` changes. Write a real class that implements the same interface
(for example `FirebaseFeedRepository : FeedRepository`) and swap it in `DataModule`.

- Ride tracking is **real GPS** (`RideTrackingRepositoryImpl` + `RideTrackingService`).
  For a demo without moving, bind `FakeRideTrackingRepository` in `DataModule` instead.
- **Maps:** Record and Summary use a real map (`feature/record/map/RideMap.kt`, MapLibre) with free
  OpenFreeMap tiles (OpenStreetMap data, no API key). To change provider, edit `MAP_STYLE_URL`.
  Feed cards and group rides still use the light drawn `RouteMap` preview.
- Fonts use the system default. Add Space Grotesk + Inter to match the design.
