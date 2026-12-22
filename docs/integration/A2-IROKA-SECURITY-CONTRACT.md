# A2 — IROKA Security and API Contract Addendum

- Document: AKIS-A2-IROKA-002
- Version: 0.1 — transport and protocol requirements
- Status: Proposed; runtime endpoint, authentication and retention remain unverified

## 1. Integration boundary

IROKA is an optional untrusted reasoning provider. The app's domain layer depends on a provider-neutral interface. No IROKA SDK, endpoint or credential is assumed available. The local rules provider remains the default and mandatory fallback.

## 2. Connection enrollment

Remote connection is disabled until the owner:
1. opens connection settings;
2. sees provider identity, data categories, purpose and retention disclosures;
3. authenticates using a supported flow;
4. approves explicit data scopes;
5. completes a connection test;
6. can inspect and revoke the connection.

Do not place long-lived secrets in a public Android client or repository. Prefer short-lived, scoped credentials issued through a verified authentication flow. If the existing runtime requires a static client secret embedded in the APK, do not ship that integration; require a broker or redesign.

## 3. Transport requirements

- HTTPS with platform certificate validation; no permissive trust manager or cleartext fallback.
- Bounded connect/read/write timeouts and response size.
- Cancellation on owner navigation, consent revocation or request expiry.
- No credentials or content in URL query strings.
- No request/response body logging in release builds.
- Token rotation and disconnect/revocation behavior defined before release.
- Retry only safe idempotent requests; never blindly retry proposed external actions.

## 4. Request envelope

Required fields:
- protocol_version;
- request_id (cryptographically random);
- issued_at and expires_at;
- task_type (allowlisted enum);
- locale;
- consent_scope_id;
- minimized_context with explicit data-category labels;
- allowed_result_types;
- client_capability_profile (non-sensitive).

No raw audio, complete message history, all contacts, vault data or full calendar export by default. Context is locally minimized and redacted before transmission.

## 5. Response envelope

Required fields:
- protocol_version;
- request_id;
- result_type;
- generated_at;
- expires_at;
- content or typed proposal;
- proposed_actions (allowlisted enum only);
- explanation;
- provider metadata limited to non-sensitive diagnostic fields.

Reject mismatched request IDs, expired responses, unknown protocol versions, unknown action types, oversized payloads, malformed fields and invalid signatures where message signing is part of the verified protocol. Never execute free-form tool instructions.

## 6. Replay and action safety

- Every request has a unique ID and expiry.
- Every proposed action has a unique action ID and bounded expiry.
- Store recently consumed action IDs locally for replay rejection.
- Bind each action to the originating request, owner scope, target and policy version.
- Revalidate permissions, target allowlist, current state and approval immediately before execution.
- A response cannot broaden consent scope or grant permissions.
- Remote output cannot change family registry, emergency rules, vault access policy or notification priority.
- Family-priority local evaluation does not wait for a remote request.

## 7. Data minimization and retention

Each task declares the exact data categories required. Default remote scope is none. The owner approves each enabled category; vault data and raw recordings remain excluded unless a future separately reviewed design explicitly authorizes a narrow use case. Retention and processing location must be documented by the provider before connection is enabled.

The app stores minimal connection/audit metadata only. Full prompt and response retention is off by default.

## 8. Failure and downgrade behavior

Offline, timeout, authentication failure, provider error, schema mismatch, replay or consent revocation:
- cancel remote processing;
- preserve local state;
- reject proposed action;
- fall back to local deterministic rules where safe;
- move consequential actions to assisted/owner-only mode;
- never suppress, delay or downgrade family priority;
- show a concise connection status.

## 9. Contract test suite

- schema version mismatch is rejected;
- request/response ID mismatch is rejected;
- expired response is rejected;
- replayed action ID is rejected;
- unknown action enum is rejected;
- oversized/malformed payload is rejected;
- prompt injection in message context is treated as data;
- provider cannot change scope or policy;
- revoked token/consent blocks next request;
- timeout/offline path returns to local behavior;
- no sensitive context appears in logs;
- no remote response can suppress a family event.

## 10. Verification required before integration

Obtain the actual IROKA API specification, base URL, authentication and token lifecycle, supported schema, rate limits, data retention, processing region, operator access, availability expectations and test environment. Verify these against the runtime owner and repository. Until then, integration remains an interface and test contract only.


## 11. Current integration disposition

The owner-controlled `akefadaka-git/iroka` repository was inspected at commit `911e4e0dd75d0f51d5f4200666064217c54f1793`. Its current default branch provides a Rust governed authorization kernel and logical API/data/event contracts, but no verified mobile HTTP gateway, OpenAPI document, deployed base URL or client authentication/token lifecycle was identified. The kernel's service module explicitly decides authorization and does not execute protected operations.

Therefore the interface in this document remains an application-side abstraction and future contract target only. Remote IROKA is disabled and excluded from the initial Android release. Do not invent a URL, wire format, authentication flow, retention claim or availability guarantee. Reopen this gate only after a deployable gateway contract, security/auth design, data-processing/retention disclosures and executable contract-test environment are supplied and reviewed.
