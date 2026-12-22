# A2 — Android SDK Policy and Physical-Device Acceptance Plan

- Document: AKIS-A2-ANDROID-004
- Version: 0.3
- Status: Owner-approved minSdk 31 and no-code handset API/fingerprint verification recorded; app-behavior tests reserved for post-A2 release acceptance
- Reference device: Samsung Galaxy A16 4G (SM-A165F), owner-reported Android 17, One UI 9.0
- Security patch: 2026-11-05 (owner-reported)
- Build number: `CP2A.260605.016.A165FXXSCEZL2`
- Verified device API: Android 17 / API 37; captured directly through ADB on 2026-12-21

## 1. SDK policy

| Setting | Proposed value | Disposition |
|---|---:|---|
| `minSdk` | **31 (Android 12)** | **Owner-approved 2026-12-21**; implementation must verify dependency/toolchain compatibility and gate features by platform capability/security state |
| `compileSdk` | 37 (Android 17) | Compile against API 37 to access and validate Android 17 APIs; requires compatible Android Gradle Plugin, Gradle, JDK and SDK tooling |
| Initial `targetSdk` | **36 (Android 16)** | **Owner-approved 2026-12-22** as the initial v1 baseline; meets the Google Play new-app/update minimum published for submissions from 2026-08-31 |
| Future `targetSdk` | 37 (Android 17) | Gated upgrade after Android 17 target-behavior review, regression suite and physical-device acceptance |

### Policy rationale and constraints

1. `minSdk 31` is the owner-approved support floor (Android 12). Android 11 and older are outside the supported range. Before implementation, verify Gradle/AGP/JDK and dependency compatibility; do not treat every supported device as equally secure, and gate security-sensitive features by platform capability and patch state.
2. `compileSdk 37` permits compiling against Android 17 APIs. Compile SDK does not by itself opt the app into Android 17 target-runtime behavior.
3. `targetSdk 36` is the owner-approved initial v1 baseline as of 2026-12-22 and the Google Play submission baseline as of 2026-12-21: new apps and app updates must target API 36 or higher from 2026-08-31. Recheck the Play policy immediately before submission; do not assume this requirement will remain unchanged.
4. `targetSdk 37` opts into Android 17 target-specific behavior. Do not promote it until the Android 17 behavior-change review, automated checks and physical acceptance suite pass.
5. The owner-confirmed handset OS is Android 17. The API level, One UI/build fingerprint and security patch date have been captured for this reference device; re-capture them before later physical tests if firmware changes. Do not infer platform properties solely from the marketing OS label.
6. No Gradle configuration or Android source change is authorized by this document. SDK versions are policy decisions for the later implementation phase.

Official references:
- Android 17 SDK setup and `compileSdk = 37` / `targetSdk = 37`: https://developer.android.com/about/versions/17/setup-sdk
- Google Play target API requirements (new apps and updates: API 36 from 2026-08-31): https://developer.android.com/google/play/requirements/target-sdk
- Android 17 behavior changes: https://developer.android.com/about/versions/17/behavior-changes-17


## 1A. A2 toolchain compatibility envelope (documentation-only assessment)

The API 37 compile target requires an Android Gradle Plugin release that explicitly supports API 37. The official Android Gradle Plugin 9.4.0 compatibility table identifies API 37 as its maximum supported API and lists Gradle 9.6.0, SDK Build Tools 36.0.0 and JDK 17 as the compatible/default toolchain values. Therefore the A2 reference envelope is:

| Component | A2 compatibility envelope | Disposition |
|---|---|---|
| Android Gradle Plugin | 9.4.0 | API 37 support documented by Android Developers |
| Gradle wrapper | 9.6.0 | AGP 9.4.0 compatibility value |
| JDK | 17 | AGP 9.4.0 compatibility value |
| Android SDK Build Tools | 36.0.0 | AGP 9.4.0 compatibility value |
| Kotlin / Compose compiler / KSP / Room / other plugins | Not pinned in A2 | Must be selected as a mutually compatible set and verified before the first Android build |

This is a compatibility envelope, not an implemented build configuration or a claim that an application build has passed. No Gradle files, Android source, dependencies or runtime behavior are added by this assessment. Before the first build, record the exact Kotlin, Compose compiler/plugin, KSP, Room and other plugin/library versions, verify their published compatibility with the selected AGP/Gradle/JDK versions, and run a single controlled compile/test validation. That dependency-specific verification is an implementation-phase pre-build gate, not an unresolved A2 architecture decision.

Official source: Android Developers, [Android Gradle Plugin 9.4.0 release notes](https://developer.android.com/build/releases/agp-9-4-0-release-notes?refresh=1), compatibility table (API 37; Gradle 9.6.0; JDK 17; SDK Build Tools 36.0.0), accessed 2026-12-22.

## 2. Reference-device record

The owner reported and then verified the following device identity and build properties (ADB capture on 2026-12-21):
- Manufacturer/model: Samsung Galaxy A16 4G
- Model identifier: `SM-A165F`
- Installed Android version: Android 17 (`ro.build.version.release=17`)
- One UI version: 9.0
- Android security patch level: 5 November 2026
- Build number: `CP2A.260605.016.A165FXXSCEZL2`
- Test role: primary physical-device acceptance target

Captured ADB values: `ro.build.version.sdk=37`; `ro.build.version.release=17`; `ro.build.version.security_patch=2026-11-05`; `ro.build.fingerprint=samsung/a16nsxx/a16:17/CP2A.260605.016/A165FXXSCEZL2:user/release-keys`. The device serial is intentionally not stored in this public repository.\n\nAdditional optional identity checks before physical app testing:
- `ro.product.model` and `ro.product.device`;
- `ro.build.version.release`, `ro.build.version.sdk` and `ro.build.version.security_patch`;
- Full `ro.build.fingerprint` and `ro.build.display.id`;
- Reconfirm One UI version and compare the captured security patch/build values with the owner-reported record;
- app version, exact tested Git SHA and test date.

The captured API level and full fingerprint complete the no-code handset identity qualification for A2. These values do not constitute app-behavior test results. A2 was explicitly accepted on 2026-12-22. Do not install or run an AKI SENTRA app until separate A3 implementation authorization is given and an approved test build exists.

## 3. Post-A2 physical app acceptance matrix

These are post-A2 implementation/release acceptance tests. They require an implemented dedicated test build and therefore must not be treated as A2 pre-closure tasks. All tests use synthetic fixtures. Emergency tests must not call, message or notify real family members or emergency services. Record exact app SHA, device build and sanitized evidence for every executed test.

| ID | Area | Procedure | Pass condition | Current status |
|---|---|---|---|---|
| DEV-01 | Install / upgrade | Fresh install, upgrade install, uninstall/reinstall | Install and upgrade complete without crash, unintended data carryover or privacy leakage | NOT RUN |
| DEV-02 | Startup / lifecycle | Cold start, background/resume, rotation, process recreation | Navigation remains stable; only explicitly supported state is restored | NOT RUN |
| DEV-03 | Offline core | Disable Wi-Fi and mobile data; exercise v1 local functions | Core local functions remain usable; no remote dependency or misleading connection state | NOT RUN |
| DEV-04 | Emergency persistence | Trigger synthetic family-priority event while offline | Local deterministic evaluation and durable event persistence succeed without IROKA/network | NOT RUN |
| DEV-05 | Restart / idempotency | Force-stop/recreate process and reboot after a synthetic event | State/deadline persist; duplicate processing does not create duplicate escalation | NOT RUN |
| DEV-06 | DND / notifications | Test normal mode, DND, notification permission denied/restored, channel disabled | Event persistence is independent of delivery; attempt/platform outcome/acknowledgement are distinct and accurately reported | NOT RUN |
| DEV-07 | Background / power | Screen off, battery saver, idle, background restriction and OEM battery controls | No delivery guarantee is claimed; blocked/deferred work is observable and safely reconciled | NOT RUN |
| DEV-08 | Permission lifecycle | Grant, deny, revoke and restore each permission independently | Only dependent feature is blocked; no privilege escalation or repeated unsolicited prompt | NOT RUN |
| DEV-09 | Biometrics | Test success, cancellation, lockout, unavailable authenticator and enrollment change | Authentication fails closed; no secret disclosure; production vault remains absent/deferred | NOT RUN |
| DEV-10 | Communication roles | Separately request/deny/revoke dialer, SMS and call-screening roles in feature flows | Roles are independently optional; denial leaves unrelated local functions usable | NOT RUN |
| DEV-11 | Amharic / English | Exercise navigation, input, labels, notifications, font scaling and accessibility | No missing glyphs, clipping or unsafe translation; Amharic-first and English fallback behave correctly | NOT RUN |
| DEV-12 | Privacy / network | Inspect sanitized logs, local storage and network activity during v1 flows | No unapproved content collection/transmission, secret logging or remote IROKA request | NOT RUN |
| DEV-13 | Data lifecycle | Exercise supported data deletion and app restart; inspect backup exclusions | Deleted app-local data is not silently restored; deferred archive/cloud/vault capabilities remain unavailable | NOT RUN |
| DEV-14 | Android 17 compatibility | Run API 37 device checks and a target-37 behavior-change build when toolchain is stable | No critical permission, lifecycle, privacy or emergency-policy regression; target-37 promotion remains gated on all results | NOT RUN |

## 4. Test execution record template

For each DEV test, record:
- Test ID and test case revision;
- result: PASS / FAIL / BLOCKED / NOT RUN;
- exact Git commit SHA and app build identifier;
- model, API level, Android/One UI build and security patch;
- preconditions, steps, expected and observed results;
- sanitized log/artifact reference and defect ID if applicable.

Never attach real messages, contacts, phone numbers, recordings, credentials, tokens, keys or family data to the repository or CI artifacts.

## 5. Platform-specific safety assertions

- Local emergency detection, event persistence and deterministic state transitions must not depend on DND, notifications, network or IROKA.
- Persisted event, notification attempt, platform acceptance/rejection, visible presentation and owner acknowledgement are separate states.
- Notification delivery and background execution remain subject to Android permissions, channels, OS/OEM policy, device state and power controls.
- Dialer, SMS and call-screening roles are separate, optional and feature-triggered.
- No universal cellular call recording, two-way audio capture or prerecorded voice injection is assumed.
- Production vault, remote IROKA, cloud sync/backup, recording/transcripts and passive full-content archive remain excluded from v1 under the approved scope.

## 6. A2 status and exit dependency

This document records the owner-approved `minSdk 31` and initial `targetSdk 36` policy, the API-37-capable AGP/Gradle/JDK compatibility envelope, and the captured no-code handset identity evidence. DEV-01 through DEV-14 are all NOT RUN and are post-A2 app release gates. A2 pre-implementation closure required: owner-approved SDK policy; documented toolchain compatibility envelope; the completed no-code capture of actual `ro.build.version.sdk=37` and full build fingerprint; and successful exact-SHA pull_request documentation CI plus full reachable-history secret scan. These conditions were reconciled and accepted by the owner on 2026-12-22. Kotlin/Compose/KSP/Room and other plugin/library version compatibility must be verified before the first Android build, as an implementation-phase pre-build gate. Production vault cryptography, retention deletion tests, recording/legal review and runtime role/permission tests are deferred feature/release gates while those capabilities are excluded or not yet implemented. A green documentation workflow alone does not close A2. **A2 is CLOSED by explicit owner acceptance recorded 2026-12-22.**

A2 pre-implementation exit gates have been reconciled and the owner explicitly accepted A2 closure on 2026-12-22. This closure does not authorize Android implementation, merge, release or deployment; each requires separate explicit owner authorization. DEV-01–DEV-14 remain mandatory after implementation and before release.
