# Part A — Answers

**1.** The four decisions in order: (1) do I need a permission at all? (2) which category is it — install-time, runtime or special? (3) declare it in the manifest; (4) request it when it is needed and handle the result. Example without a permission: taking a photo with the `TakePicture` contract / `ACTION_IMAGE_CAPTURE` intent — the system camera app takes the photo, so our app needs no CAMERA permission. This is best: no dialog, nothing to be denied, less code.

**2.** Install-time: granted automatically at install from the manifest. Runtime (dangerous): manifest + a dialog while the app runs; the user can deny. Special: manifest + the user turns it on in a Settings screen. The more control the user has, the more code: install-time = 1 manifest line; runtime = check + request + handle denial/rationale; special = open Settings + re-check on return.

**3.** A normal permission has low risk, so the system grants it at install and the user cannot revoke it — a runtime check is useless. Forgetting the manifest line → `SecurityException`. Examples: `INTERNET`, `ACCESS_NETWORK_STATE`, `VIBRATE`.

**4.** A signature permission is granted only to apps signed with the same certificate as the app that declared it. Declared with `android:protectionLevel="signature"`. Wallet (same company key) gets it automatically; the stranger app is refused. No dialog is shown in either case.

**5.** Install-time permissions are listed in the app's info on the store/install screen and granted by the system at install — never via a runtime dialog. This category contains **normal** and **signature** permissions.

**6.** Runtime permissions came in Android 6.0 (API 23). On API 22 all permissions, even dangerous ones, are granted at install, so CAMERA works without a dialog. Model: `granted(kind, sdk)` — if kind is runtime and sdk >= 23, it depends on the user's answer; otherwise it is granted at install.

**7.** Not asked yet: rationale = false → show the request. Denied once: rationale = true → explain why, then request again. Denied twice: rationale = false and the dialog no longer appears (`launch()` returns denied immediately) → send the user to the app's Settings (`ACTION_APPLICATION_DETAILS_SETTINGS`).

**8.** `isGranted` → show the camera feature. `shouldShowRationale` → show an explanation + request button. Otherwise (first time or permanently denied) → show the request button. `rememberPermissionState` uses `remember` internally, so the state object survives recomposition and updates when the result arrives. `@ExperimentalPermissionsApi` means the Accompanist API is experimental and may change, so you must opt in.

**9.** `val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> ... }`, then `launcher.launch(Manifest.permission.CAMERA)`. Current state: `ContextCompat.checkSelfPermission(...) == PERMISSION_GRANTED`. Rationale: `ActivityCompat.shouldShowRequestPermissionRationale(activity, perm)`. Without a library: no extra dependency and a stable API, but you track state yourself. Accompanist: less code and ready-made state, but an extra, experimental library.

**10.** `RequestMultiplePermissions` returns `Map<String, Boolean>` (permission → granted). Read it with `result[ACCESS_FINE_LOCATION] == true`, etc. Both are in the location group, so the system shows one dialog (with a precise/approximate choice). If both are denied, the app must still work without location (e.g. manual city input) and explain why location helps.

**11.** Special permissions have no runtime dialog: the user enables them on a separate Settings screen opened by an intent, and the app re-checks afterwards.

| Permission | What it allows | Check call |
|---|---|---|
| SYSTEM_ALERT_WINDOW | draw over other apps | `Settings.canDrawOverlays(context)` |
| WRITE_SETTINGS | change system settings | `Settings.System.canWrite(context)` |
| MANAGE_EXTERNAL_STORAGE | access all files | `Environment.isExternalStorageManager()` |
| REQUEST_INSTALL_PACKAGES | install APKs | `packageManager.canRequestPackageInstalls()` |
| ACCESS_BACKGROUND_LOCATION | location in background | `ContextCompat.checkSelfPermission(ctx, ACCESS_BACKGROUND_LOCATION)` |

**12.** Pattern: check → if missing, open Settings → check again when the user returns. Settings is opened with a plain intent and returns no result, so no callback reaches our code. Fix:
```kotlin
@Composable
fun OverlayScreen() {
    val context = LocalContext.current
    var canDraw by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        canDraw = Settings.canDrawOverlays(context)
    }
    Switch(checked = canDraw, onCheckedChange = { openOverlaySettings(context) })
}
```

**13.** Step 1: request foreground location (FINE/COARSE). Step 2: only after step 1 is granted, request `ACCESS_BACKGROUND_LOCATION` — if both are asked together the system denies background (on Android 11+ it is chosen in Settings as "Allow all the time"). The `SDK_INT >= Q` check is needed because background location is a separate permission only since Android 10 (API 29); below that foreground location covers it.

**14.** A permission group is a set of related permissions; the user is asked once per group, so 5 permissions in 3 groups → 3 dialogs. Examples: LOCATION (fine, coarse), CONTACTS (read, write), CAMERA. Groups can change between Android versions, so code must check and request every permission it needs individually.

**15.** Without `<uses-permission>`, the request returns denied immediately (no dialog) and using the camera throws `SecurityException`. Install-time: the manifest line is enough. Runtime/special: manifest line + request in code (dialog or Settings). `android:maxSdkVersion` limits the declaration to older versions, e.g. `WRITE_EXTERNAL_STORAGE` with `maxSdkVersion="28"`, because from API 29 (scoped storage) it is not needed.

**16.** `required="true"`: the store hides the app on devices without a camera. `required="false"`: the app is shown everywhere, but code must check `packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)` and hide the camera feature if missing. visibleOn: required + camera → visible; required + no camera → hidden; not required + camera → visible; not required + no camera → visible (feature disabled in code).

**17.** "Only this time" (Android 11, API 30) grants the permission only while the app is in use; soon after the app goes to the background it is revoked. A cached "granted" therefore becomes wrong. Fix:
```kotlin
@Composable
fun CameraScreen() {
    val context = LocalContext.current
    var hasCamera by remember { mutableStateOf(context.hasCamera()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { hasCamera = context.hasCamera() }
    // ...
}
```

**18.** (1) Auto-reset: if an app is unused for a few months, Android 11+ revokes its runtime permissions. The app must check every time and request again when needed. The user can turn it off on the screen opened with `Intent.ACTION_AUTO_REVOKE_PERMISSIONS` ("Pause app activity if unused"). (2) `context.revokeSelfPermissionOnKill(Manifest.permission.READ_CONTACTS)` (API 33) drops a permission the app no longer needs — better privacy, the app keeps only what it uses.

**19.** API 23: runtime permissions — dangerous permissions are requested by dialog at runtime. API 30: one-time permissions, auto-reset, background location only from Settings. API 33: `POST_NOTIFICATIONS` became a runtime permission (plus `revokeSelfPermissionOnKill`). Before 13, notifications were allowed by default; from 13 apps must ask. Below API 33 the permission does not exist, so requesting it does nothing — skip it with `SDK_INT >= TIRAMISU`.
