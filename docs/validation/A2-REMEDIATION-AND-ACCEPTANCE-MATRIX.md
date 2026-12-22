# A2 Focused Remediation — Acceptance and Evidence Matrix

- Document: AKIS-A2-REMED-001
- Version: 0.3
- Branch: docs/a2-focused-remediation
- Status: Owner v1 scope and retention decisions recorded; A2 pre-implementation closure gates separated from post-implementation release tests

## 1. Remediation map

| Review gap | Remediation document | Required evidence before A2 acceptance |
|---|---|---|
| Key lifecycle, recovery, invalidation, rotation | [A2 Key Lifecycle](../security/A2-KEY-LIFECYCLE.md) | Deferred feature gate: complete library/key/recovery review before any production vault is enabled; vault excluded from v1 |
| Emergency thresholds, persistence, idempotency | [Emergency Policy Specification](../safety/A2-EMERGENCY-POLICY-SPEC.md) | Transition table and deterministic unit tests; process-death/reboot tests |
| Permission/role staging and revocation | [Permission and Role Matrix](../architecture/A2-PERMISSION-AND-ROLE-MATRIX.md) | Manifest/API review; role onboarding and revocation tests on target API levels |
| IROKA transport, scope, replay and action authorization | [IROKA Security Contract](../integration/A2-IROKA-SECURITY-CONTRACT.md) | Explicit v1 deferral accepted; later gateway/auth/retention contract tests before remote integration |
| Retention, export, backup, recording consent | [Data Lifecycle and Recording Policy](../privacy/A2-DATA-LIFECYCLE-AND-RECORDING-POLICY.md) | Owner retention schedule approved; deletion-boundary tests after implementation. Legal/consent review before any excluded recording/transcript capability |
| SDK policy and physical-device acceptance | [Android SDK and Device Acceptance Plan](A2-ANDROID-SDK-AND-DEVICE-ACCEPTANCE.md) | **A2:** owner-approved minSdk 31 and initial targetSdk 36 recorded; actual handset API 37 and full fingerprint captured by ADB; API-37-capable toolchain envelope documented (AGP 9.4.0 / Gradle 9.6.0 / JDK 17 / SDK Build Tools 36.0.0). Select and verify Kotlin/Compose/KSP/Room and other dependency versions before the first build. Exact-SHA PR-event documentation CI and full-history secret scan required. **Post-A2:** execute DEV-01–DEV-14 on the implemented app |

## 2. Required evidence categories

A2 cannot be marked complete based only on documentation. Collect:
- architecture and threat-model review;
- owner-approved min/target SDK policy, documented toolchain compatibility envelope, and implementation-phase dependency/licensing decisions;
- deterministic family-policy test results;
- key lifecycle and database migration test results before vault activation (vault excluded from v1);
- permission and role behavior on supported API levels;
- no-code target handset API/build identity evidence for A2 (captured); app-behavior device evidence after implementation;
- IROKA API specification and contract-test results, or an explicit decision to defer remote integration;
- privacy, recording, retention and recovery decisions.

## 3. Exit criteria

- All critical security invariants have explicit owners and test cases.
- No AI/network dependency exists in family emergency detection or local alert creation.
- Every privileged Android capability has an onboarding, denial, revocation and verification path.
- Key hierarchy, recovery limitations and backup exclusions are understood and approved.
- IROKA protocol is verified or remote integration is explicitly deferred.
- Recording remains disabled until legal and device feasibility gates pass.
- Open decisions are either resolved by owner or explicitly deferred with scope impact.
- The PR-event documentation CI reports the exact tested PR-head SHA, failures, skips and evidence artifacts; the workflow is intentionally PR-only, so a separate push-event run is not an acceptance requirement.

## 4. Current evidence status

| Evidence | Status |
|---|---|
| Documentation remediation | Prepared on this branch |
| Android build | Not run |
| Unit/instrumentation tests | Not run |
| No-code device qualification | **PASS:** ADB verified Android 17 / API 37, patch `2026-11-05`, build `CP2A.260605.016.A165FXXSCEZL2`, fingerprint `samsung/a16nsxx/a16:17/CP2A.260605.016/A165FXXSCEZL2:user/release-keys` |
| Physical app validation (DEV-01–DEV-14) | NOT RUN; correctly reserved for post-A2 implementation/release acceptance |
| IROKA endpoint/auth verification | Not available |
| Legal review | Not performed; recording/transcripts and jurisdiction-sensitive features remain excluded pending review |
| Secret/history scan | Pre-correction-head PR run [50986543528](https://github.com/akefadaka-git/aki-sentra/actions/runs/50986543528) passed on `486310806d255977b3e6606e31fbc6eab0cda289`; Gitleaks completed successfully and its retained report is empty (`[]`). Artifact [17516793146](https://github.com/akefadaka-git/aki-sentra/actions/runs/50986543528/artifacts/17516793146) includes the 37-check validator report and Gitleaks report. |
| Merge/deployment | Not authorized; none performed |

## 5. Scope boundary

This branch changes documentation and documentation-validation CI only. It does not add Android source code, app dependencies, credentials, endpoints, production data or runtime behavior. PR #1 remains the original draft baseline; this remediation branch is separate and must not be merged without explicit owner authorization.


## 6. Owner decisions and binding clarifications

See [A2 Owner Decision and Evidence Register](A2-OWNER-DECISION-AND-EVIDENCE-REGISTER.md). That register is the controlling disposition record for proposed initial-release scope, Android capability constraints, emergency notification semantics and IROKA integration status.

The IROKA repository was inspected at `911e4e0dd75d0f51d5f4200666064217c54f1793`. No deployable mobile HTTP API, OpenAPI contract, base URL or client authentication flow was identified. Remote IROKA is therefore proposed for explicit deferral; do not invent or integrate an endpoint.

**A2 status: CLOSED — owner acceptance recorded 2026-12-22.** The owner-approved SDK policy is `minSdk 31`, `compileSdk 37`, and initial `targetSdk 36`; `targetSdk 37` remains gated. The API-37-capable toolchain envelope is documented. Kotlin/Compose/KSP/Room and other library versions must be selected and verified before the first Android build. The PR-only documentation workflow has passed on the exact current head SHA with a full reachable-history secret scan and retained evidence artifact. No-code handset API/fingerprint capture is complete. Vault cryptography, recording/legal review, remote IROKA, retention deletion tests and DEV-01–DEV-14 are deferred feature or post-implementation release gates because their corresponding capabilities or app code are excluded/not yet implemented. A2 closure is recorded. Android implementation remains separately unauthorized until explicit A3 implementation authorization.


## 7. Sequencing boundary — owner instruction

A2 is a pre-implementation architecture, scope, policy and evidence phase. No Android application source, Gradle configuration or runtime behavior is to be added before explicit owner acceptance of A2 closure. DEV-01–DEV-14 are app-behavior tests and therefore cannot be executed before an app exists; they are mandatory post-A2 implementation/release acceptance gates, not preconditions to starting implementation. Before A2 closure, only no-code handset identity/API qualification is required. Production vault cryptography, recording/legal review and remote IROKA contract verification remain deferred until those features are separately proposed for activation.


## 8. Owner A2 closure acceptance — 2026-12-22

The owner instructed: “record the A2 closure decision.” This is recorded as explicit acceptance that AKI SENTRA A2 is CLOSED against the approved v1 architecture, security, safety, privacy, Android platform and initial-release scope baseline. Approved exclusions and deferred-feature boundaries remain binding.

This closes the A2 phase only. It does not authorize A3 Android implementation, Gradle/source changes, merge, release, production changes or deployment. Each requires separate explicit owner authorization. Kotlin/Compose/KSP/Room and other dependency/plugin versions must be selected and verified before the first Android build. DEV-01–DEV-14 remain mandatory post-implementation/release gates. Production vault, recording/transcripts, remote IROKA, cloud sync/backup and passive full-content archive remain excluded from v1.
