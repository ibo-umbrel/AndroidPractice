# PermissionsLab — Seminar 14 (Permissions)

Jetpack Compose app with one tab per task. Uses the Activity Result API (no Accompanist).

| Task | Where |
|------|-------|
| 1. Denial-states model | `playground/PermissionModel.kt` (run in Kotlin Playground) |
| 2. Normal permissions, Online/Offline | `NetworkScreen.kt` |
| 3. Camera: granted / rationale / request / Open Settings | `CameraScreen.kt` |
| 4. Overlay special permission (Switch + ON_RESUME) | `OverlayScreen.kt` |
| 5. One-time location (RequestMultiplePermissions) | `LocationScreen.kt` |
| 6. Bonus: POST_NOTIFICATIONS on API 33+ | `NotificationScreen.kt` |

Part A answers: [ANSWERS.md](ANSWERS.md)

## Tested API levels

- API __ (emulator)
- API __ (emulator)

## Task 5 observation — "Only this time"

When I picked "Only this time" in the location dialog, the screen showed "precise". After sending
the app to the background and waiting about a minute, the system revoked the one-time permission.
When I came back, the ON_RESUME check re-read the state and the screen showed "none" with the
request button again. If the state were read only once in onCreate, the UI would still wrongly say
"precise".

## Task 6 observation — API 32 vs API 34

- **API 32:** no dialog appears; the notification is sent straight away because POST_NOTIFICATIONS
  is not a runtime permission before Android 13.
- **API 34:** a system dialog asks to allow notifications; the notification is sent only after "Allow".

## Screenshots

| Camera permission dialog | Overlay permission (Settings) | Location dialog (precise / approximate, "Only this time") |
|---|---|---|
| <img src="screenshots/camera-request-dialog.png" width="250"> | <img src="screenshots/overlay-settings.png" width="250"> | <img src="screenshots/location-dialog.png" width="250"> |
