# AKI SENTRA A2 — Owner Decision and Evidence Register

- Document: AKIS-A2-DEC-003
- Version: 0.3
- Applies to: PR #1 A1/A2 baseline and PR #2 focused remediation
- Status: Owner-approved v1 scope defaults recorded on 2026-12-21; technical/evidence gates remain open
- Review basis: AKI SENTRA PR #2 head `adc4a7a8fd85b615a8c41c6c735fdcdaca2da95d`; IROKA repository main `911e4e0dd75d0f51d5f4200666064217c54f1793`

## 1. Binding clarifications from review

These clarifications resolve contradictions and prevent a proposal from being treated as verified behavior.

### DEC-CL-01 — Family emergency versus Android notification delivery

The invariant is that local emergency detection, event persistence, state transition and escalation eligibility are independent of DND, meeting/sleep/driving modes, IROKA and network availability. The app must attempt the strongest alert mechanism that the owner has enabled and Android permits. It MUST NOT promise that a notification bypasses DND or is delivered when notification permission/channel, device state, OS/OEM behavior or background execution prevents delivery.

A notification attempt, platform acceptance, visible presentation and owner acknowledgement are distinct states. A successful local database write is never proof of notification delivery.

### DEC-CL-02 — Emergency candidate and terminal-state semantics

E3/UNVERIFIED signals remain candidates until the owner-defined deterministic rule promotes them. They must be visible in the app's event inbox when the app is next available. They must not initiate external calls/messages unless the owner explicitly configures a specific E3 action and approval rule. Owner acknowledgement, dismissal, resolution and expiry are distinct audited transitions. Permission loss blocks only the affected external action; it does not erase or resolve the emergency event. Process restart must preserve the original deadline and idempotency keys.

### DEC-CL-03 — Android capability claims

The permission matrix is a feature map, not a guarantee. Implementation must branch on OS/API level, actual role ownership, permission state, notification-channel state, special access and OEM behavior.

Verified official platform references:
- Android 13 / API 33 adds runtime `POST_NOTIFICATIONS`: https://developer.android.com/develop/ui/compose/notifications/notification-permission
- Android 14 / API 34 limits default full-screen-intent eligibility for apps targeting API 34+ to calling and alarm use cases; query `NotificationManager.canUseFullScreenIntent()`: https://developer.android.com/about/versions/14/behavior-changes-14
- DND policy access is user-granted special access; it is not an unconditional bypass: https://developer.android.com/reference/android/app/NotificationManager#isNotificationPolicyAccessGranted()
- Call screening requires the user-selected screening service; it is not an arbitrary incoming-call interception API: https://developer.android.com/reference/android/telecom/CallScreeningService
- Full dialer behavior requires the dialer role and the appropriate Telecom / InCallService implementation: https://developer.android.com/reference/android/telecom/InCallService
- Keystore authentication and biometric-enrollment invalidation have API-specific semantics; a key may become permanently invalidated: https://developer.android.com/reference/android/security/keystore/KeyProtection.Builder

The exact minSdk, targetSdk, manifest declarations and permission request APIs remain a release-specific decision. Do not copy API names or behavior from this summary without checking the selected compile/target SDK documentation.

### DEC-CL-04 — IROKA integration is not a deployed HTTP API

The owner-controlled repository `akefadaka-git/iroka` was inspected at main SHA `911e4e0dd75d0f51d5f4200666064217c54f1793`. The repository describes IROKA ZERO as foundational architecture and a governed cognitive operating system. The inspected Rust `iroka-kernel` crate is a deterministic authorization decision core; its manifest has no HTTP server/client framework dependency, and `service.rs` states that the kernel decides but does not execute. The repository's API/data/event documents define logical interfaces and explicitly allow transport to be selected by implementation.

No production base URL, mobile-client authentication flow, OpenAPI document, deployed endpoint, rate-limit contract or provider retention contract was found in the inspected default-branch tree. Therefore:
- keep the provider-neutral `IntelligenceProvider` interface as an architecture seam;
- remote IROKA stays disabled and is excluded from the initial Android release;
- do not invent an endpoint, static client secret, wire schema or service availability claim;
- revisit remote integration only after the IROKA owner supplies and verifies a deployable gateway/API contract, auth/token lifecycle, data processing/retention terms and contract-test environment.

References: https://github.com/akefadaka-git/iroka/tree/911e4e0dd75d0f51d5f4200666064217c54f1793 and https://github.com/akefadaka-git/iroka/blob/911e4e0dd75d0f51d5f4200666064217c54f1793/crates/iroka-kernel/src/service.rs

## 2. Conservative release-scope defaults proposed for owner approval

The owner explicitly approved the proposed v1 defaults and deferrals on 2026-12-21. The approvals below apply to v1 scope only; they do not constitute legal clearance, cryptographic approval, API/device evidence or A2 closure.

| ID | Decision | Proposed initial-release default | Status |
|---|---|---|---|
| OD-01 | Core architecture | Local-first hybrid; essential local functions never require cloud/IROKA | Previously approved direction |
| OD-02 | Remote IROKA | Disabled; provider interface only; remote integration deferred | **Owner approved — 2026-12-21** |
| OD-03 | Cloud account, sync and backup | No account, sync or cloud backup in initial release; sensitive data excluded from Android backup | **Owner approved — 2026-12-21** |
| OD-04 | Recording and transcripts | Disabled and excluded from initial release until jurisdiction/device/consent gates pass | **Owner approved — 2026-12-21** |
| OD-05 | Default dialer, SMS and call-screening roles | Optional, separate, feature-triggered opt-in; no bundled or first-launch role request | **Owner approved — 2026-12-21** |
| OD-06 | Communication archive | No passive full-content archive in initial release; save/import only through an explicit owner action and approved platform access | **Owner approved — 2026-12-21** |
| OD-07 | Retention | Active emergency events until resolved/dismissed; resolved emergency records 90 days after resolution; diagnostic logs 30 days; security audit events 180 days. No indefinite collection. Recordings, transcripts and passive full-content archives remain excluded from v1. | **Owner approved — 2026-12-21**; recorded in privacy policy |
| OD-08 | Vault cryptography | Do not select SQLCipher or another database encryption package until compatibility, maintenance, license, ABI and migration review is documented; no vault data release before approval | **Owner approved — 2026-12-21**; vault remains deferred |
| OD-09 | Emergency escalation | Local event/alert only by default. External calls/messages require explicit per-destination configuration, current role/permission and the configured approval rule. No emergency-services automation | **Owner approved — 2026-12-21** |
| OD-10 | Amharic/English | Amharic-first with English support; safety-critical Amharic phrases and prompts require competent human review | Previously established product direction; phrase corpus review pending |
| OD-11 | Android support floor and target | Proposed: minSdk 26 (provisional), compileSdk 37, initial targetSdk 36; targetSdk 37 is gated. Reference handset: Samsung Galaxy A16 4G (SM-A165F), owner-confirmed Android 17. See [SDK and device acceptance plan](A2-ANDROID-SDK-AND-DEVICE-ACCEPTANCE.md). | Owner confirmed handset/OS; SDK policy documented as proposal on 2026-12-21. minSdk remains provisional; physical tests NOT RUN; A2 OPEN |
| OD-12 | Speech engines | Voice capture/response is deferred until local/remote engine, licensing, language quality, privacy and device capability are verified | **Owner approved — 2026-12-21** |

### Explicit scope consequence

If OD-02 through OD-08 and OD-12 are accepted as deferred/off for v1, Android foundation work may proceed without implementing remote AI, sync, recording, transcript retention, broad communications archival or a production vault. Those modules remain architecture seams or disabled placeholders only; no fake capability may be exposed as working functionality.

## 3. Evidence register

| Evidence item | Current finding | Closure evidence |
|---|---|---|
| PR #2 document review | Reviewed; clarifications recorded here | Owner accepts this register and PR review findings |
| Android SDK / API matrix | Proposed minSdk 26 (provisional), compileSdk 37, initial targetSdk 36; targetSdk 37 gated. Google Play API 36 submission requirement and Android 17 SDK guidance referenced in the SDK/device plan. | Confirm support floor and toolchain/dependency compatibility; manifest/API review; execute DEV-01–DEV-14 on the reference handset; recheck Play policy before submission |
| Family policy | Deterministic intent documented; transition/notification semantics clarified above | Pure unit tests, state-transition coverage, process-death/reboot and airplane-mode tests |
| Key lifecycle | Proposed KEK/DEK model only; no crypto library selected | Dependency/license/security review, threat review, key lifecycle/migration/backup tests |
| IROKA integration | No deployable mobile API contract identified in inspected repository | Explicit deferral accepted, or later verified gateway/API + auth + retention + contract tests |
| Privacy and retention | Collection principles and owner-approved v1 schedule recorded: active emergency events until resolved/dismissed; resolved emergency records 90 days; diagnostic logs 30 days; security audit events 180 days. Recording, transcripts, passive full-content archive, cloud sync/backup and remote IROKA remain excluded. | Implement bounded, restart-safe deletion and verify with tests; legal review remains required before any recording/voice or jurisdiction-sensitive capability |
| Target device | Owner confirmed Samsung Galaxy A16 4G (SM-A165F), Android 17. Physical acceptance plan defines DEV-01–DEV-14; all are NOT RUN. | Capture actual API/build/One UI/security patch and execute all applicable tests with exact-SHA evidence |
| CI / exact SHA | Documentation validation passed 27/27 on SHA `c584f5f02683dc0ef2dfa30113a36343c170a8ff`; push run 50706179053 completed successfully. Artifact `a2-documentation-validation-c584f5f02683dc0ef2dfa30113a36343c170a8ff`; SHA-256 `85738be1f8d705ca53b73fab3d49d344d338979f3dc22298e7e33356e1429aa2`. | Add Android unit/instrumentation workflows only after A2 acceptance; retain exact-SHA evidence |
| Public repository hygiene | Gitleaks full reachable Git-history scan completed on SHA `c584f5f02683dc0ef2dfa30113a36343c170a8ff`; report `[]` (no findings). Included in artifact above. Scan used full-history checkout and `--log-opts=--all`. | Manual owner review of repository content/history and any future new commits; keep secrets and real user data out of public repo |
| Legal review | Not performed | Qualified review for each launch jurisdiction before recording or regulated capabilities |

## 4. A2 exit rule

A2 remains **OPEN** until:
1. The owner records dispositions for OD-02 through OD-12 (approval, amendment or explicit deferral).
2. The initial-release scope explicitly excludes every capability whose legal, device, service or cryptographic gate remains open.
3. The family-policy contradictions and transition semantics in this register are incorporated into the normative specification.
4. A supported Android API range and reference handset are identified.
5. A2's remaining evidence is either produced or explicitly deferred with the affected feature removed from v1.
6. Public-repository secret/history review is completed.
7. The owner explicitly accepts A2 closure before Android implementation starts.

Documentation completion alone is not A2 acceptance. No Android source implementation, merge, release or deployment is authorized by this register.


## 5. Owner approval record — 2026-12-21

The owner answered **Yes** to the explicit request to approve the proposed AKI SENTRA v1 defaults and deferrals. This records approval of OD-02 through OD-09 and OD-12 as shown in Section 2. OD-01 and OD-10 remain previously established product directions. The owner separately approved the exact v1 retention schedule on 2026-12-21: active emergency events until resolved or dismissed; resolved emergency records for 90 days after resolution; diagnostic logs for 30 days; security audit events for 180 days. The privacy policy records the normative schedule.

The approval does **not** approve minSdk 26 as final (it remains provisional), approve a cryptographic implementation, constitute legal review, prove physical platform behavior, or close the A2 evidence gates. Those remain blockers. The owner also approved keeping Android implementation gated until A2 closure.

## 6. Remaining owner/evidence gates

- **OD-11:** handset confirmed as Samsung Galaxy A16 4G (SM-A165F), Android 17. Proposed SDK policy: minSdk 26 provisional, compileSdk 37, initial targetSdk 36, targetSdk 37 gated. Confirm minSdk support floor and dependency/toolchain compatibility; execute DEV-01–DEV-14. See [SDK and device acceptance plan](A2-ANDROID-SDK-AND-DEVICE-ACCEPTANCE.md).
- **Retention schedule:** periods approved for active emergency events (until resolved/dismissed), resolved emergency records (90 days), diagnostic logs (30 days) and security audit events (180 days). Implement restart-safe, idempotent deletion and test the boundaries. Recording, transcripts and passive full-content archives remain excluded from v1.
- **Cryptography:** evaluate candidate library/format, license, maintenance, Android ABI support, Keystore integration, migration and recovery; production vault remains excluded.
- **Physical-device evidence:** validate role acquisition/revocation, notification permission/channel/DND behavior, family-event persistence and offline/process-death behavior on reference handset(s).
- **CI and public repository hygiene:** documentation workflow and full reachable-history Gitleaks scan passed on `c584f5f02683dc0ef2dfa30113a36343c170a8ff`; Android test CI remains future work after A2 acceptance. Continue owner review and keep synthetic fixtures only.
- **Legal review:** required before any recording, transcript or jurisdiction-sensitive communication feature is enabled.

A2 remains **OPEN**. No Android implementation is authorized until these gates are closed or explicitly scoped out, evidence is attached, and the owner explicitly accepts A2 closure.
