# Backend API contract

The app talks to a separate backend service. Base URL is `BuildConfig.API_BASE_URL`
(`http://10.0.2.2:8080` for debug builds, i.e. the host machine when running
on the Android emulator).

All endpoints are relative to the base URL. Request/response bodies are JSON.
`Date` fields are serialized as epoch millis on read (Gson adapter in
`WheelTaskService`) and as `yyyy-MM-dd` on write (`WheelTaskHttpClient`).

## Auth

| Method | Path | Body | Response |
|---|---|---|---|
| POST | `/public/users/register` | `{"username": "...", "password": "..."}` | `User` JSON with `id` set, or error |
| POST | `/public/users/login` | `{"username": "...", "password": "..."}` | `User` JSON with `id` set, or error |

`User` JSON shape: `{"id": 1, "name": "...", "password": "..."}`.
The app treats a missing `id` in the response as a failed login/registration.

## Wheels

| Method | Path | Headers | Body | Response |
|---|---|---|---|---|
| GET | `/wheels/userId` | `userId: <id>` | — | `Wheel[]` JSON |
| POST | `/wheels` | — | `Wheel` JSON | 200 on success |
| PUT | `/wheels` | — | `Wheel` JSON | 200 on success |
| DELETE | `/wheels` | `id: <wheelId>` | — | 200 on success |

`Wheel` JSON shape: `{"id": 1, "make": "...", "model": "...", "name": "...", "variant": "...", "user": {"id": 1, ...}}`.

## Wheel tasks

| Method | Path | Headers | Body | Response |
|---|---|---|---|---|
| GET | `/tasks/userId` | `userId: <id>` | — | `WheelTask[]` JSON |
| GET | `/tasks/ids` | `userId: <id>`, `wheelId: <id>` | — | `WheelTask[]` JSON |
| GET | `/tasks/id` | (reserved; currently unused by the app) | — | `WheelTask` JSON |
| POST | `/tasks` | — | `WheelTask` JSON | 200 on success |
| PUT | `/tasks` | — | `WheelTask` JSON | 200 on success |
| DELETE | `/tasks` | `id: <taskId>` | — | 200 on success |

`WheelTask` JSON shape:

```json
{
  "id": 1,
  "dateCreated": 1600000000000,
  "dateScheduled": 1600000000000,
  "taskType": "ENGINE_OIL_CHANGE",
  "otherTaskType": null,
  "details": "...",
  "wheel": {"id": 1, ...}
}
```

`taskType` is one of `INSURANCE`, `ENGINE_OIL_CHANGE`, `TRANSMISSION_OIL_CHANGE`, `OTHER`.
`otherTaskType` is only used when `taskType` is `OTHER`.

Non-2xx responses are treated as `ERROR` by the app; GET endpoints must return
a JSON array body on success.
