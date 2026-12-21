# A2 Focused Remediation — Acceptance and Evidence Matrix

- Document: AKIS-A2-REMED-001
- Version: 0.2
- Branch: docs/a2-focused-remediation
- Status: Reviewed with owner-decision register added; A2 remains open pending owner dispositions and external/device evidence

## 1. Remediation map

| Review gap | Remediation document | Required evidence before A2 acceptance |
|---|---|---|
| Key lifecycle, recovery, invalidation, rotation | [A2 Key Lifecycle](../security/A2-KEY-LIFECYCLE.md) | Reviewed algorithm/library decision; key lifecycle tests; backup inspection |
| Emergency thresholds, persistence, idempotency | [Emergency Policy Specification](../safety/A2-EMERGENCY-POLICY-SPEC.md) | Transition table and deterministic unit tests; process-death/reboot tests |
| Permission/role staging and revocation | [Permission and Role Matrix](../architecture/A2-PERMISSION-AND-ROLE-MATRIX.md) | Manifest/API review; role onboarding and revocation tests on target API levels |
| IROKA transport, scope, replay and action authorization | [IROKA Security Contract](../integration/A2-IROKA-SECURITY-CONTRACT.md) | Verified runtime API/auth specification; contract tests; data-retention review |
| Retention, export, backup, recording consent | [Data Lifecycle and Recording Policy](../privacy/A2-DATA-LIFECYCLE-AND-RECORDING-POLICY.md) | Owner decisions; jurisdiction-specific legal review; backup/export/deletion tests |
| SDK policy and physical-device acceptance | [Android SDK and Device Acceptance Plan](A2-ANDROID-SDK-AND-DEVICE-ACCEPTANCE.md) | Confirm minSdk floor/toolchain; execute DEV-01–DEV-14 on SM-A165F / Android 17; exact-SHA evidence |

## 2. Required evidence categories

A2 cannot be marked complete based only on documentation. Collect:
- architecture and threat-model review;
- exact min/target SDK and dependency/licensing decisions;
- deterministic family-policy test results;
- key lifecycle and database migration test results;
- permission and role behavior on supported API levels;
- target handset capability evidence;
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
- CI workflows exist and report exact tested SHA, failures, skips and artifacts before implementation is accepted.

## 4. Current evidence status

| Evidence | Status |
|---|---|
| Documentation remediation | Prepared on this branch |
| Android build | Not run |
| Unit/instrumentation tests | Not run |
| Physical-device validation (DEV-01–DEV-14) | Not run; reference handset confirmed as SM-A165F / Android 17 |
| IROKA endpoint/auth verification | Not available |
| Legal review | Not performed |
| Secret/history scan | Not yet run for this remediation branch |
| Merge/deployment | Not authorized; none performed |

## 5. Scope boundary

This branch changes documentation and documentation-validation CI only. It does not add Android source code, app dependencies, credentials, endpoints, production data or runtime behavior. PR #1 remains the original draft baseline; this remediation branch is separate and must not be merged without explicit owner authorization.


## 6. Owner decisions and binding clarifications

See [A2 Owner Decision and Evidence Register](A2-OWNER-DECISION-AND-EVIDENCE-REGISTER.md). That register is the controlling disposition record for proposed initial-release scope, Android capability constraints, emergency notification semantics and IROKA integration status.

The IROKA repository was inspected at `911e4e0dd75d0f51d5f4200666064217c54f1793`. No deployable mobile HTTP API, OpenAPI contract, base URL or client authentication flow was identified. Remote IROKA is therefore proposed for explicit deferral; do not invent or integrate an endpoint.

**A2 status remains OPEN.** The documentation review and register do not close owner approvals, target-device evidence, cryptographic selection, retention/legal review, CI evidence or public-repository secret/history review. Android implementation must not start until the owner records the required dispositions and explicitly accepts A2 closure.
