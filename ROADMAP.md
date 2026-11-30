# Roadmap

Status of the plan below is tracked with checkboxes. Items marked "needs
backend" or "needs decision" require coordination outside this repo.

## Phase 0 — Foundation (buildable on modern toolchains) — done in this PR

- [x] Replace dead `jcenter()` with `google()` + `mavenCentral()`; AGP 3.6.1 → 8.7.3, Gradle 5.6.4 → 8.9, JDK 17
- [x] `compileSdk`/`targetSdk` 29 → 35, `namespace` in `app/build.gradle`, manifest `package` removed, launcher activity `android:exported="true"`
- [x] `PendingIntent.FLAG_IMMUTABLE` on all PendingIntents
- [x] API base URL moved to `BuildConfig.API_BASE_URL` per build type; cleartext HTTP only in debug manifest
- [x] Replaced deprecated `IntentService` + 90-second `AlarmManager` loop with WorkManager: daily summary worker + per-task one-time reminders
- [x] `POST_NOTIFICATIONS` runtime permission (API 33+)
- [x] README, API contract doc, CI (GitHub Actions: assembleDebug + unit tests), `ROADMAP.md`
- [x] Guarded release signing via `keystore.properties` (template committed, real file git-ignored)

## Phase 1 — Reliability and quality

- [x] Unit tests (`TaskTypeEnum`, `WheelTaskService.countUpcomingTasks`)
- [x] HTTP response-code checks in `WheelHttpClient` / `WheelTaskHttpClient`; null/ERROR handling in services
- [x] Removed all open TODOs; credentials no longer printed to logcat; password removed from `User.toString`
- [x] Log out (menu): clears session, caches and scheduled reminders
- [ ] Token-based auth headers on API calls — needs backend
- [ ] Offline cache (Room) and sync — needs decision on scope
- [ ] Replace `AsyncTask` wrappers with a single coroutine-based layer — Phase 4 work

## Phase 2 — Notifications, done properly

- [x] Daily WorkManager summary instead of 90 s alarm
- [x] Per-task reminder at `dateScheduled` minus configurable lead time (Settings menu)
- [x] Separate notification channels (summary vs per-task), tap opens the app
- [ ] Notification actions (snooze / mark done) — "mark done" needs a task status in the backend

## Phase 3 — Feature growth — needs backend

- [ ] Richer task model: mileage, cost, provider, photos, recurring tasks, status
- [ ] Task types managed by the backend instead of the hardcoded enum
- [ ] Search / filter / sort, per-wheel history timeline and spending totals, stats dashboard

## Phase 4 — Modernization and distribution — needs decision

- [ ] Retrofit + coroutines + MVVM + ViewBinding (drop Volley/AsyncTask), optional Kotlin migration
- [ ] Play Store release: signing, privacy policy, Crashlytics, release track
- [ ] Contributing guide, ADRs
