# Maxing

An extremely lightweight Android app that serves as a minimal task list and a "put phone back" reminder triggered on device unlock.

## Features
- **Unlock Overlay**: On every device unlock, an almost full-screen overlay presents a minimal task list.
- **Auto-Collapse**: The overlay automatically collapses into a tiny floating bubble after a configurable amount of time to stay out of your way but easily accessible.
- **Repeating Reminders**: While unlocked, the app periodically sends high-priority reminder notifications urging you to "put the phone back" to prevent doom-scrolling.
- **Quick Pause**: Pause reminders for the current unlock session if you intentionally need to use the phone.
- **Minimal Footprint**: Built using manual Dependency Injection, standard Kotlin coroutines, lightweight DataStore, and no heavy libraries like Hilt or Room.

## Architecture

**Clean Architecture & SOLID**
- **Domain Layer**: Contains the core business logic (`Task`, `AppSettings`, `UnlockSessionState`) alongside pure Kotlin UseCases.
- **Data Layer**: Implements Repositories using Android `DataStore` with manual lightweight JSON serialization for tasks.
- **System Layer**: Manages Android-specific lifecycles like the `MaxingForegroundService`, `UnlockReceiver`, and `NotificationHelper`.
- **Presentation Layer**: Minimal Jetpack Compose UI with strictly typed ViewModels mapped using custom DI (`ServiceLocator`).

## Unlock Detection Logic
1. A permanent low-priority Foreground Service is launched.
2. A dynamically registered `BroadcastReceiver` listens to `ACTION_USER_PRESENT` (Unlock) and `ACTION_SCREEN_OFF` (Lock).
3. Upon unlock, the `SessionRepository` starts an active session, triggering the UI overlay and the periodic reminder timer.
4. If paused, the timer job is cancelled for the remainder of the active session. When locked, the session ends.

## Permission Flow
- Android requires the **"Display over other apps" (SYSTEM_ALERT_WINDOW)** permission to show the floating bubble and the immediate popup overlay.
- The app requests **Notification POST_NOTIFICATIONS** on Android 13+ inside `MainActivity`, before starting the core service.

## Battery Considerations
The app uses a standard Android Foreground Service. While active, the logic relies strictly on `delay` inside Kotlin coroutines that are carefully lifecycle-managed and tied to the active screen session. There are no heavy background polling loops. Reminders rely entirely on low-overhead thread delays rather than `AlarmManager` or `WorkManager` for ultra-clean localized execution during screen-on time.

## Testing
To run domain tests:
```bash
./gradlew test
```
The test suite ensures that Task changes correctly map to StateFlow mutations, and session rules (start, pause, end) modify state flags dynamically without Side-effects.
