# AKI SENTRA A3 — Implementation Authorization and Execution Plan

- Document: AKIS-A3-AUTH-001
- Authorization date: 2026-12-22
- Owner decision: APPROVED
- Repository: `akefadaka-git/aki-sentra`
- A2 baseline: `4720ca8a3d0d7e3c64fee3581fd8bb5b234f3156`
- Implementation branch: `feat/a3-android-foundation`
- Status: A3 AUTHORIZED; implementation in progress

## 1. Authorization record

The owner explicitly approved A3 Android foundation implementation on 2026-12-22, covering A3.1–A3.5 in this document and the previously prepared authorization request. This approval is limited to the defined v1 foundation scope.

It does not authorize PR merge, release, publication, production deployment, production changes, or activation of excluded capabilities.

## 2. Baseline

- Native Android, Kotlin and Jetpack Compose.
- `minSdk 31`, `compileSdk 37`, initial `targetSdk 36`.
- Toolchain envelope: AGP 9.4.0, Gradle 9.6.0, JDK 17, Android Build Tools 36.0.0.
- Amharic-first with English support.
- Local-first operation; no account, cloud sync or cloud backup.
- Provider-neutral intelligence seam; deterministic local behavior is authoritative.
- Family emergency policy is local and deterministic.

## 3. Authorized work packages

### A3.1 — Android foundation
Create a reproducible native Android application scaffold, startup/navigation shell, theme/localization foundation, architecture boundaries, dependency/license inventory and test infrastructure.

### A3.2 — Local-first foundation
Implement owner preferences and local configuration, local persistence/migration foundation, and deterministic local provider interfaces. Core local behavior must not depend on network or remote IROKA.

### A3.3 — Family emergency foundation
Implement deterministic event classification and state transitions, persist before notification attempts, preserve deadlines/idempotency across process restart, accurately distinguish event persistence from notification submission/acceptance/acknowledgement, and test failure/duplicate/restart behavior.

### A3.4 — Permission and owner controls
Implement feature-triggered permission onboarding, actual role/permission verification, denial/revocation handling and visible capability status. Do not request sensitive permissions at first launch.

### A3.5 — Verification foundation
Establish unit/instrumentation tests, Android lint/build checks, retention/deletion tests for approved v1 categories, DEV-01–DEV-14 execution tracking, exact-SHA evidence and security scanning.

## 4. Binding exclusions

Do not implement or activate:
- Production encrypted vault, cryptographic key lifecycle/recovery/rotation, or vault data release.
- Remote IROKA endpoints, authentication, credentials or network integration.
- Cloud accounts, synchronization or backup.
- Recording, transcripts, speech capture or cellular/VoIP audio capture.
- Passive full-content communications archive.
- Automatic emergency-services contact or unapproved external escalation.
- Unsupported call/SMS interception or broad accessibility-service collection.
- Release signing, distribution, publication, merge or deployment.

Any future inclusion requires a separate technical and owner-approval gate.

## 5. Platform and dependency gates

Before the first Android build:
1. Verify AGP 9.4.0 and Gradle 9.6.0 compatibility with JDK 17 and compileSdk 37.
2. Select and verify exact Kotlin, Compose compiler/plugin, KSP, Room, AndroidX and test dependency versions as a compatible set.
3. Record official compatibility evidence, maintenance status and licenses.
4. Verify the selected dependency graph has no incompatible or unmaintained critical components.
5. Do not guess versions or suppress build errors with unreviewed upgrades/downgrades.

Initial targetSdk remains 36. targetSdk 37 is not authorized by this plan.

## 6. Branch, PR and workflow controls

- Work only on `feat/a3-android-foundation`, based on the exact A2 closure SHA above.
- Keep implementation PRs draft and unmerged.
- Before any validation workflow is started, inventory all queued/running Actions runs, including run ID, direct URL, state and full SHA; do not start a run until the inventory is reviewed.
- Run exactly one validation workflow at a time; wait for completion and inspect logs, tests, scans and artifacts before deciding whether another run is necessary.
- Never use concurrent, duplicate or superseded validation runs.
- Preserve exact-SHA provenance for all evidence.

## 7. Completion evidence

A3 completion requires:
- Exact base/head commit SHAs and changed-file inventory.
- Architecture-boundary and security-impact review.
- Dependency compatibility and license inventory.
- Successful exact-SHA Android build.
- Unit, persistence, instrumentation and lint results.
- Permission/role denial and revocation evidence.
- Retention/deletion evidence.
- Security and full-history secret scan evidence.
- Physical-device test status; unexecuted tests explicitly marked NOT RUN.
- Defect/risk register and draft PR links.

## 8. Approval boundary

A3 is authorized only within sections 2–7. A4 verification, PR merge, A5 release/deployment and activation of excluded features require separate owner decisions.

**Owner decision:** APPROVED — 2026-12-22.
