# IROKA Integration Contract

- Document: AKIS-A2-IROKA-001
- Version: 0.1 — provider-neutral proposal
- Status: No endpoint or production API assumed

## 1. Purpose

IROKA is an optional advanced reasoning provider for AKI SENTRA. AKI SENTRA remains the policy authority and executes Android actions only through local, permission-checked adapters.

## 2. Provider interface

Application domain should depend on a provider-neutral interface similar to:

```kotlin
interface IntelligenceProvider {
    suspend fun evaluate(request: IntelligenceRequest): IntelligenceResult
}
```

The local rules provider is always available. A remote IROKA provider may be configured separately. The application must not require a remote provider to launch, receive local alerts or enforce family policy.

## 3. Request envelope

Required logical fields:
- schema_version
- request_id (unique, random)
- task_type (bounded enum)
- locale
- minimal_context (explicitly authorized fields only)
- allowed_response_types
- expires_at
- consent_scope

Do not send raw recordings, complete message history, all contacts, vault data or calendar contents by default. Context must be minimized and locally redacted before transmission.

## 4. Response envelope

Required logical fields:
- schema_version
- request_id
- result_type
- content (untrusted text or structured suggestion)
- proposed_actions (typed, allowlisted proposals only)
- confidence (optional, calibrated/defined)
- explanation (brief)
- provider_metadata (non-sensitive)

Responses must be schema-validated, size-limited and treated as untrusted. Reject unknown action types, expired requests, mismatched IDs and malformed responses.

## 5. Authorization model

IROKA can propose; local policy decides.
- READ: each data category requires explicit scope and owner consent.
- DRAFT: may prepare a response without sending.
- SEND: local rule and owner-configured approval required.
- CALL: owner policy, Android role and confirmation rules apply.
- CALENDAR_WRITE: explicit approval required.
- VAULT_ACCESS: not granted to remote IROKA by default.
- FAMILY_POLICY_WRITE: prohibited to IROKA.
- EMERGENCY_SUPPRESS or DOWNGRADE: prohibited.
- FINANCIAL/LEGAL/MEDICAL COMMITMENT: owner-only.

## 6. Transport and credential requirements

- HTTPS/TLS; validate host and certificate using platform standards.
- Store credentials only in a Keystore-backed secure store.
- No API keys in repository, APK resources, BuildConfig, logs or crash reports.
- Support token rotation, revocation and disconnect.
- Set bounded timeouts, cancellation and retry policy.
- Avoid sending content in URL paths or query strings.
- No request-body logging in release builds.

## 7. Failure behavior

On offline state, timeout, authentication failure, provider error or invalid response:
- cancel remote operation;
- preserve local application state;
- use deterministic local fallback where safe;
- switch sensitive actions to assisted/owner-only mode;
- never delay or suppress family priority;
- show a clear, non-alarming connection status.

## 8. Audit and privacy

Record minimal metadata: request ID, provider, time, authorized data categories, outcome and policy decision. Do not store full prompt/response by default. Provide a user-visible connection status, scope review and disconnect control.

## 9. Open integration questions

- Existing IROKA runtime base URL and environment topology.
- Authentication mechanism, token issuance and revocation.
- Supported endpoints, request/response schema and versioning.
- Data retention, processing region and operator access.
- Model/provider routing and cost controls.
- Availability, rate limits and service-level expectations.
- Whether on-device IROKA components exist and their supported interfaces.

No production integration is authorized until these are verified and an API specification is agreed.
