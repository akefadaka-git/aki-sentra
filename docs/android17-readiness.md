# Android 17 readiness review — AKI SENTRA

**Review baseline:** `87f96c4bbaa47e91a00ab66675a81b216b4e6044`  
**Build configuration:** `compileSdk 37.1`, `targetSdk 36`, `minSdk 31`  
**Decision:** retain `targetSdk = 36`. This review does not authorize a target-SDK change.

## What the current configuration means

Android 17 (API 37) runs applications targeting API 36. Target-gated API 37 behavior changes are not activated solely because the device runs Android 17. Android 17 also has behavior changes that apply to all apps; those still require runtime testing at API 37 while keeping targetSdk 36.

The current manifest does not declare orientation, aspect-ratio, or non-resizable overrides. The app shell has compact, medium, and expanded navigation branches, and its current responsive-navigation instrumentation test exercises 390 dp, 800 dp, and 1100 dp widths. That test ran on an API 35 emulator, not Android 17.

## API 37 target-gated changes to assess before raising targetSdk

| Area | Android 17 target behavior | SENTRA assessment / required action |
|---|---|---|
| Large-screen resizing | Apps targeting API 37 cannot opt out of large-screen orientation/resizability behavior on displays with smallest width at least 600 dp. | No orientation lock or aspect-ratio override is present in the current manifest. Validate real resize, fold/unfold, portrait/landscape, and multi-window behavior on API 37 tablet/foldable profiles. |
| MessageQueue | API 37 target enables the lock-free MessageQueue implementation; reflection into private MessageQueue internals can break. | No direct use is evident in the reviewed app source. Audit transitive libraries and run API 37 instrumentation; do not depend on private framework internals. |
| Static final fields | Reflection/deep reflection cannot modify static final fields; JNI mutation causes failure. | No app-owned reflection/JNI mutation is evident in the reviewed app source. Confirm through dependency review and runtime tests. |
| RemoteViews/widget bitmap memory | API 37 target enforces a strict bitmap/icon memory ceiling for RemoteViews widget payloads. | No app widget or RemoteViews implementation is present in the reviewed source tree. Reassess if widgets are added. |
| Custom notification views | API 37 target tightens custom notification view memory restrictions. | No custom RemoteViews notification implementation is present in the reviewed source tree. Reassess before adding rich notifications. |
| Local network access | Apps targeting API 37 must use privacy-preserving system pickers or the new permission path for LAN communication. | The current manifest has no INTERNET or local-network permission and the approved local-first baseline does not connect to LAN services. Do not add LAN access without a separately approved use case and consent design. |

## Changes that apply regardless of targetSdk

Android 17 has runtime changes that can affect apps targeting API 36 too. Run the complete app flow suite on an API 37 emulator/device, inspect Logcat for compatibility and non-SDK interface warnings, and verify contacts permission/recovery, Android dialer handoff, external SMS composer handoff, database migration, owner controls, and retention work. The current successful API 35 suite is useful baseline evidence but is not an API 37 compatibility result.

## Lint disposition

- `ModifierParameter` (first finding): fix by moving `modifier` to the first optional composable parameter.
- `ModifierParameter` (default-value finding): fix by using `Modifier` as the default and applying root sizing inside the composable.
- `UseKtx`: fix `Uri.parse(String)` for the contact photo URI using `String.toUri()`.
- `OldTargetApi`: intentionally retained. The warning is the expected signal that targetSdk remains 36 while API 37 compatibility work is pending. Do not suppress it or raise targetSdk merely to obtain a clean lint report.

## Gate before any targetSdk 37 change

1. Add an API 37 emulator/device lane without removing the API 35 regression lane.
2. Run the complete instrumentation suite and manually exercise large-screen resize/fold states.
3. Review dependency behavior for MessageQueue reflection, static-final mutation, RemoteViews, custom notifications, and LAN access.
4. Review Android 17 all-app behavior changes and inspect crash/ANR/StrictMode evidence.
5. Record a separate target-SDK decision and approval. Until then, keep targetSdk 36.

## References

- [Android 17 behavior changes for apps targeting API 37](https://developer.android.com/about/versions/17/behavior-changes-17)
- [Android 17 behavior changes affecting all apps](https://developer.android.com/about/versions/17/behavior-changes-all)
- [Migrate apps to Android 17](https://developer.android.com/about/versions/17/migration)
- [Android 17 large-screen resizability guidance](https://developer.android.com/blog/posts/prepare-your-app-for-the-resizability-and-orientation-changes-in-android-17)
