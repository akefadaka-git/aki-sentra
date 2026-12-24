# AKI SENTRA A2 — Owner Decision and Evidence Register

- Document: AKIS-A2-DEC-003
- Version: 0.4
- Applies to: PR #1 A1/A2 baseline and PR #2 focused remediation
- Status: Owner-approved v1 scope and retention recorded on 2026-12-21; pre-implementation A2 closure gates narrowed and tracked below
- Review basis: AKI SENTRA PR #2 head `4c687e5d338cb390f74cb191b006e1f3dfeb9483`; IROKA repository main `911e4e0dd75d0f51d5f4200666064217c54f1793`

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

The minSdk support floor is owner-approved at API 31. Initial `targetSdk 36` is owner-approved as the v1 baseline on 2026-12-22. Manifest declarations and permission request APIs remain implementation/release-specific; verify API behavior against the selected compile/target SDK documentation.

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
| OD-11 | Android support floor and target | **Owner-approved: minSdk 31 (Android 12); compileSdk 37; initial targetSdk 36 (Android 16); targetSdk 37 remains gated** pending Android 17 target-behavior review, regression suite and physical-device acceptance. Reference handset: Samsung Galaxy A16 4G (SM-A165F), Android 17 / API 37. See [SDK and device acceptance plan](A2-ANDROID-SDK-AND-DEVICE-ACCEPTANCE.md). | **minSdk 31 approved 2026-12-21; initial targetSdk 36 approved 2026-12-22.** ADB verified API 37, Android 17, patch 2026-11-05 and full build fingerprint `samsung/a16nsxx/a16:17/CP2A.260605.016/A165FXXSCEZL2:user/release-keys`. API-37-capable toolchain envelope documented; library/plugin version compatibility is a pre-build implementation gate |
| OD-12 | Speech engines | Voice capture/response is deferred until local/remote engine, licensing, language quality, privacy and device capability are verified | **Owner approved — 2026-12-21** |

### Explicit scope consequence

If OD-02 through OD-08 and OD-12 are accepted as deferred/off for v1, Android foundation work may proceed without implementing remote AI, sync, recording, transcript retention, broad communications archival or a production vault. Those modules remain architecture seams or disabled placeholders only; no fake capability may be exposed as working functionality.

## 3. Evidence register

| Evidence item | Current finding | Closure evidence |
|---|---|---|
| PR #2 document review | Reviewed; clarifications recorded here | Owner accepts this register and PR review findings |
| Android SDK / API matrix | Owner-approved minSdk 31 (Android 12), compileSdk 37 and initial targetSdk 36 (Android 16); targetSdk 37 gated. Google Play API 36 submission requirement and Android 17 SDK guidance are referenced in the SDK/device plan. | **A2 evidence:** owner minSdk and initial targetSdk decisions recorded; handset API 37 and full fingerprint captured by ADB; API-37-capable AGP/Gradle/JDK envelope documented. **Pre-build implementation gate:** verify selected Kotlin/Compose/KSP/Room and other dependency/plugin versions together before the first Android build. **Post-A2 release gate:** manifest/API review and DEV-01–DEV-14 on the implemented app; recheck Play policy before submission |
| Family policy | Deterministic intent documented; transition/notification semantics clarified above | Pure unit tests, state-transition coverage, process-death/reboot and airplane-mode tests |
| Key lifecycle | Proposed KEK/DEK constraints documented; production vault is explicitly excluded from v1 | Cryptographic library, format, key lifecycle, migration and recovery review are **deferred feature gates** and must pass before any production vault is enabled; they do not block the vault-free v1 foundation |
| IROKA integration | No deployable mobile API contract identified in inspected repository | Explicit deferral accepted, or later verified gateway/API + auth + retention + contract tests |
| Privacy and retention | Owner-approved schedule is recorded in the normative policy: active emergency events until resolved/dismissed; resolved emergency records 90 days; diagnostic logs 30 days; security audit events 180 days. Recording, transcripts, passive full-content archive, cloud sync/backup and remote IROKA remain excluded. | **Post-A2 release gate:** implement and test bounded, restart-safe deletion. Legal/consent review remains a prerequisite before any excluded recording, transcript or jurisdiction-sensitive capability is activated; those features stay out of v1 |
| Target device | Samsung Galaxy A16 4G (SM-A165F), Android 17 / API 37, One UI 9.0, patch 2026-11-05, build `CP2A.260605.016.A165FXXSCEZL2`; ADB fingerprint captured as `samsung/a16nsxx/a16:17/CP2A.260605.016/A165FXXSCEZL2:user/release-keys`. DEV-01–DEV-14 remain NOT RUN and are app-behavior tests. | **A2 no-code identity gate: PASS.** **Post-A2 release gate:** execute applicable DEV-01–DEV-14 on an implemented test build with exact-SHA evidence |
| CI / exact SHA | On pre-correction head `486310806d255977b3e6606e31fbc6eab0cda289`, PR-event run **50986543528** completed successfully: 37 checks passed, 0 failed; the full reachable-history Gitleaks step completed successfully and its retained report is empty (`[]`); artifact **17516793146** contains the exact-SHA validator report and Gitleaks findings report. | The workflow is intentionally `pull_request`-only. Require one successful exact-PR-head run with full-history secret scan and retained evidence artifact; no separate push-event run is required. Re-run after material documentation changes. Android test workflows are post-A2 implementation work |
| Public repository hygiene | Gitleaks full reachable-history scan passed on the pre-correction documentation head `486310806d255977b3e6606e31fbc6eab0cda289` in PR run [50986543528](https://github.com/akefadaka-git/aki-sentra/actions/runs/50986543528); the retained report is empty (`[]`) in artifact [17516793146](https://github.com/akefadaka-git/aki-sentra/actions/runs/50986543528/artifacts/17516793146). | Automated scan evidence is complete for this head. Continue the public-repository rule: synthetic fixtures only; never commit credentials, real communications, contacts, recordings or family data. Re-scan each material update |
| Legal review | Not performed | Qualified review for each launch jurisdiction before recording or regulated capabilities |

## 4. A2 exit rule

The owner accepted A2 closure on 2026-12-22; the phase is **CLOSED**. The following criteria are retained as the closure basis:
1. The owner records dispositions for OD-02 through OD-12 (approval, amendment or explicit deferral).
2. The initial-release scope explicitly excludes every capability whose legal, device, service or cryptographic gate remains open.
3. The family-policy contradictions and transition semantics in this register are incorporated into the normative specification.
4. A supported Android API range and reference handset are identified; the owner-approved `minSdk 31` floor is recorded and the handset's actual API property/full build fingerprint is captured without personal data.
5. A2's remaining pre-implementation evidence is either produced or explicitly deferred with the affected feature removed from v1. Production vault cryptography, recording/legal review and remote IROKA are deferred feature gates because those capabilities are excluded from v1.
6. Public-repository full reachable-history secret scan is completed on the final documentation head; future public commits continue to use synthetic fixtures only.
7. App-behavior checks DEV-01–DEV-14, Android unit/instrumentation tests, retention deletion tests and role/permission runtime checks are explicitly post-A2 implementation/release gates; they cannot be run before implementation and must not be represented as A2 pre-closure evidence.
8. The final exact-SHA pull_request documentation CI run completes successfully, including full reachable-history secret scan and retained evidence artifact. This workflow is PR-only; no separate push-event run is required.
9. SATISFIED: the owner explicitly accepted A2 closure on 2026-12-22. A3 implementation remains separately gated by explicit authorization.

Documentation completion alone is not A2 acceptance. No Android source implementation, merge, release or deployment is authorized by this register.


## 5. Owner approval record — 2026-12-21

The owner answered **Yes** to the explicit request to approve the proposed AKI SENTRA v1 defaults and deferrals. This records approval of OD-02 through OD-09 and OD-12 as shown in Section 2. OD-01 and OD-10 remain previously established product directions. The owner separately approved the exact v1 retention schedule on 2026-12-21: active emergency events until resolved or dismissed; resolved emergency records for 90 days after resolution; diagnostic logs for 30 days; security audit events for 180 days. The privacy policy records the normative schedule.

The owner separately approved `minSdk 31 (Android 12)` on 2026-12-21 and, on 2026-12-22, approved initial `targetSdk 36 (Android 16)` as the v1 baseline, with `targetSdk 37` gated pending Android 17 target-behavior review, regression suite and physical-device acceptance. This does not approve a cryptographic implementation, constitute legal review, prove app behavior, or itself close A2. The owner also approved keeping Android implementation gated until A2 closure. ADB no-code verification on 2026-12-21 recorded `ro.build.version.sdk=37`, `ro.build.version.release=17`, `ro.build.version.security_patch=2026-11-05`, and full fingerprint `samsung/a16nsxx/a16:17/CP2A.260605.016/A165FXXSCEZL2:user/release-keys` for the owner-reported SM-A165F handset.

## 6. Remaining owner/evidence gates

- **SDK/toolchain disposition:** OD-11 is resolved for A2: owner-approved `minSdk 31 (Android 12)` and initial `targetSdk 36 (Android 16)`; compileSdk 37; targetSdk 37 remains gated. The Samsung Galaxy A16 4G reference handset reports Android 17 / API 37; ADB captured security patch `2026-11-05` and full fingerprint `samsung/a16nsxx/a16:17/CP2A.260605.016/A165FXXSCEZL2:user/release-keys`. The API-37-capable toolchain envelope is documented. Verify selected Kotlin/Compose/KSP/Room and other dependency/plugin versions before the first Android build. See [SDK and device acceptance plan](A2-ANDROID-SDK-AND-DEVICE-ACCEPTANCE.md).
- **Post-A2 implementation/release evidence:** execute DEV-01–DEV-14, Android unit/instrumentation tests, runtime role/permission checks and retention-deletion boundary tests on an implemented test build. These are not pre-implementation A2 gates.
- **Cryptography:** production vault is excluded from v1; library/format, license, ABI, Keystore, migration and recovery review is deferred until before vault activation, not a blocker for a vault-free v1 foundation.
- **CI and public repository hygiene:** pre-correction-head PR run [50986543528](https://github.com/akefadaka-git/aki-sentra/actions/runs/50986543528) passed on `486310806d255977b3e6606e31fbc6eab0cda289` with 37 checks and zero failures; artifact [17516793146](https://github.com/akefadaka-git/aki-sentra/actions/runs/50986543528/artifacts/17516793146) retains the validator output and empty Gitleaks report. The workflow is PR-only. Continue synthetic-fixture-only public-repo hygiene and re-scan material updates.
- **Legal review:** not performed; recording, transcripts and other jurisdiction-sensitive capabilities remain excluded until qualified legal/consent review is completed.

A2 is **CLOSED** by explicit owner acceptance on 2026-12-22. Dependency/plugin compatibility remains a pre-build implementation gate; legal review, production-vault cryptography, recording/transcripts and remote IROKA remain deferred feature gates while those capabilities are excluded from v1. No Android implementation, merge, release or deployment is authorized by this closure.


## 7. Owner A2 closure acceptance — 2026-12-22

The owner explicitly instructed: “record the A2 closure decision.” This is recorded as acceptance of the AKI SENTRA A2 architecture, security, safety, privacy, Android platform and approved v1 scope baseline. A2 status is CLOSED effective 2026-12-22. Approved v1 exclusions and deferred-feature boundaries remain binding.

The closure basis includes owner-approved minSdk 31, compileSdk 37 and initial targetSdk 36 (targetSdk 37 remains gated); API-37-capable AGP/Gradle/JDK/Build Tools compatibility envelope; captured no-code API 37 handset identity/fingerprint; approved v1 scope and retention; explicit deferral of remote IROKA, cloud sync/backup, recording/transcripts, passive full-content archive and production vault; PR-only exact-SHA documentation validation; and full reachable-history secret-scan evidence. Latest successful validation before this closure record: PR run 50987497033 on SHA 329e157ec4fd41905a87da0094f5ef194c438481, 39 checks passed, zero failures; artifact 17517751027 retains validator and Gitleaks reports.

A2 closure permits progression out of A2 only. It does not authorize A3 Android implementation, Gradle/source changes, PR merge, release, production changes or deployment. Each requires separate explicit owner authorization. Verify exact Kotlin/Compose/KSP/Room and other dependency/plugin versions before the first build. DEV-01–DEV-14, Android unit/instrumentation tests, runtime permission/role tests and retention-deletion tests remain post-implementation/release gates. Vault cryptography, recording/legal review and remote IROKA contract verification remain deferred until those features are separately proposed for activation.
