# G5 Companion Architecture & Maintenance Memory

## 1. Project Overview & Release Status
* **Application**: G5 Companion (`com.parkfour.g5companion`), open-source native Android companion app for DPVR G5 smart glasses (replacing vendor app `com.dpai.app`).
* **Play Store**: Approved for production release on Google Play Store (initial release: `v0.2.1`, `versionCode = 3`).
* **Current version**: `v0.2.8` (`versionCode = 10`), merged to `main`. Every Play upload needs a new `versionCode`.
* **Testing**: new builds go to the Play internal testing track. Never sideload a release build onto a phone that has the
  Play install (Play's signing key differs, so it blocks Play updates).

---

## 2. Hardware & Protocol Overview (DPVR G5)
* **Platform**: G5 glasses (project `S3`, customer `DPVR`, Bluetooth fw 2.0.2, camera fw 1.3.6, hardware rev 2, JieLi AC701N chip).
* **BLE (GATT Service `0000aa12-...`)**:
  * `aa13`: Commands from phone (write with response).
  * `aa14`: Replies and notifications from glasses (notify).
  * `aa15`: AI-photo JPEG stream (notify).
  * Frame framing: `AB 55` (app -> glasses), `AC 55` (glasses -> app).
  * Cmd 64 (`GET_MEDIA_COUNT`): Returns u16 unsynced file count stored in glasses' hardware memory.
  * Cmd 68 (`FILE_DOWNLOAD_FINISH`):
    * `[0x30, 0]`: Transfer complete, instruct glasses to clear the unsynced media counter to 0.
    * `[0x30, 1]`: Incomplete/failed transfer, instruct glasses to keep the current counter.
* **Wi-Fi Direct Media Sync**:
  * BLE cmd 57 `[0x31]` wakes Wi-Fi Direct; glasses reply with SSID on cmd 37.
  * Phone connects via Wi-Fi Direct (P2P).
  * Embedded Novatek HTTP server runs at `192.168.49.207`:
    * XML Index: `GET /?custom=1&cmd=3015`
    * Download: `GET /DCIM/100HUNTI/<NAME>`
    * Delete from glasses: `GET /?custom=1&cmd=4003&str=A:\DCIM\100HUNTI\<NAME>`

---

## 3. Key Services & Architecture
* **Foreground Service**:
  * `GlassesCompanionService`: Persistent foreground service (`connectedDevice` / `microphone`) that keeps the Bluetooth connection alive.
  * **Critical Note**: Because this service runs continuously, swiping away the app does not terminate the app process. Any process-level singleton StateFlows (like `MediaSync.progress`) remain in memory across activity launches unless explicitly reset.
* **Notification Reader**:
  * `NotificationReader`: `NotificationListenerService` that reads phone notifications aloud through glasses.
* **Media Storage Locations**:
  * Images / Video: `DCIM/DPVR_G5/` via Android MediaStore.
  * Audio: `Recordings/DPVR_G5/` via Android MediaStore.

---

## 4. MediaSync Resilience & Bug Fixes (v0.2.2)
* **The "Sticky Failures" & Sync Blocking Problem**:
  1. **Scoped Storage Permission Conflict**: If the app is reinstalled or cleared, `SharedPreferences` ("synced") is empty. Re-syncing attempts to re-download files that already exist on the phone. When `cr.delete()` was called to replace a stale file, Android Scoped Storage (11+) threw `RecoverableSecurityException` because the new install did not own the file created by the previous install.
  2. **Corrupted File Deadlock**: Interrupted transfers or camera glitches can leave corrupt files (e.g. `IMAG0008.JPG`) on glasses that fail `verifyJpeg()` ("not a JPEG"). Previously, `autoDelete` only deleted *verified* files, causing the bad file to remain on glasses forever and fail every subsequent sync, keeping the glasses' counter stuck at 8.
  3. **In-Memory UI State**: `MediaSync.progress` never cleared failed status, keeping failure banners permanently visible.
* **Fixes Applied**:
  * **Local Existence Check**: Before downloading, `MediaSync` checks `existsLocally(ctx, f.name)`. Files already safely on the phone are backfilled into `prefs` and skipped.
  * **Safe MediaStore Delete**: `cr.delete()` is wrapped in `runCatching` to prevent permission exceptions from crashing the download pipeline.
  * **Corrupt File Cleanup**: Unreadable/corrupted files on the glasses (`not a JPEG`) are logged, marked in `prefs`, and purged via `cmd=4003` when `autoDelete` is enabled so they do not block future syncs or prevent counter clearing.
  * **Dismissable Status**: `MediaSync.resetProgress()` and a "Dismiss" button on `GlassesScreen` allow clearing any sticky sync status.

---

## 5. Glasses Tab (v0.2.7+)
* `GlassesScreen` is a status dashboard: the device card shows battery, new media on the glasses and time since the
  last full sync (`MediaSync.lastSyncAt`, written only when every file came over).
* Capture (Photo / Video / Audio) is pinned at the bottom; recording state is red with a timer.
* `MediaSync.cancel()` cancels the sync job; cleanup runs under `NonCancellable` and tells the glasses to keep their
  counter. Errors meant for users are thrown as `MediaSync.SyncError`; anything else shows a generic message.
* Material icons come from `material-icons-extended` (R8 strips unused ones). The Glasses tab icon is the hand-drawn
  `ui/GlassesIcon.kt`, since Material has no eyeglasses glyph.
* Store screenshots: `play_store/screenshots/make_store_images.py` builds `clean_phone/` and `store_cards/` from `raw/`.

## 6. Build & Signing Configuration
* **Package ID**: `com.parkfour.g5companion`
* **Release Signing**: Configured via `keystore.properties` pointing to `release.keystore` (both gitignored).
* **Play Store Submission Assets**: Located in `play_store/` (guide, review declarations, privacy policy, screenshots).
* **Building Release**: `./gradlew assembleRelease` or `./gradlew bundleRelease`.
