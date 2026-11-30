# Wheels Diary

Android app for keeping a diary of your cars ("wheels") and their maintenance
tasks ("wheel tasks"), with reminders for upcoming tasks.

## Features

- Register / log in (session kept in SharedPreferences)
- Manage cars: make, model, name, variant (add / edit / delete)
- Manage maintenance tasks per car: type (`INSURANCE`, `ENGINE_OIL_CHANGE`,
  `TRANSMISSION_OIL_CHANGE`, `OTHER`), details, scheduled date (add / edit / delete)
- Main screen with one tab per car plus an "All" tab, tasks shown as cards
- Notifications:
  - daily summary of tasks due within the next 7 days (WorkManager, 24 h period)
  - per-task reminder scheduled at the task's date minus a configurable lead
    time (Settings menu: on the day / 1 / 3 / 7 days before)
- Log out from the overflow menu

## Architecture

Single `app` module, Java, AndroidX.

- `ui/login` — login/register (MVVM with `LoginViewModel`)
- `*.Activity` — screens (`MainActivity`, `WheelsActivity`, `WheelActivity`, `TaskActivity`)
- `service` — in-memory caches + orchestration (`WheelService`, `WheelTaskService`, `UserService`)
- `http` — networking: Volley for login/register, OkHttp + Gson for wheels/tasks (`Constants` holds the endpoints)
- `tasks` — `AsyncTask` wrappers around the HTTP clients
- `notifications` — WorkManager-based reminders (`TaskReminderScheduler`, `DailyTaskSummaryWorker`, `TaskReminderWorker`, `NotificationHelper`)

The app expects a backend REST API (see [docs/API.md](docs/API.md)). The base
URL is set per build type via `BuildConfig.API_BASE_URL` in `app/build.gradle`:
debug points at `http://10.0.2.2:8080` (Android emulator loopback to a backend
on the host machine); release uses a placeholder you must replace. Cleartext
HTTP is only enabled for debug builds (`app/src/debug/AndroidManifest.xml`).

## Requirements

- JDK 17
- Android Studio (or Gradle 8.9 via the wrapper) with Android SDK 35
- A running backend at the configured `API_BASE_URL`

## Build and run

```bash
./gradlew assembleDebug        # build debug APK
./gradlew testDebugUnitTest    # run local unit tests
```

Install on an emulator with `adb install app/build/outputs/apk/debug/app-debug.apk`,
or run from Android Studio. For the app to reach the backend from the emulator,
run the backend on the host at port 8080 (10.0.2.2 maps to the host loopback).

Release builds are signed only if `keystore.properties` exists — copy
`keystore.properties.template`, fill in real values, and keep the file out of
version control (it is git-ignored).

## CI

GitHub Actions (`.github/workflows/ci.yml`) builds the debug APK and runs unit
tests on every push and pull request to `master`.

## Roadmap

See [ROADMAP.md](ROADMAP.md).
