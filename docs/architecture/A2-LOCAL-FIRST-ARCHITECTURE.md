# A2 — Local-First Android Architecture

- Document: AKIS-A2-ARCH-001
- Version: 0.1 — design baseline
- Status: Proposed; target-device and security validation pending

## 1. Architecture decision

Adopt a hybrid local-first architecture. AKI SENTRA owns the Android UX, local policy engine, secure data boundary and platform integrations. IROKA is an optional external reasoning provider behind a narrow interface. The application must remain operational for essential workflows when IROKA or the network is unavailable.

## 2. Logical components

1. Presentation: Kotlin, Jetpack Compose, Material 3; accessible Amharic/English UI.
2. Domain: use cases, policy decisions, family-priority state machine, automation authorization.
3. Data: repositories, Room persistence, encrypted vault data, DataStore for non-secret preferences.
4. Security: Android Keystore, BiometricPrompt, key lifecycle and privacy controls.
5. Platform adapters: Telecom/RoleManager, SMS role, Contacts Provider, Calendar Provider, notifications, microphone and audio.
6. Local intelligence: deterministic rules, trusted-contact matching, phrase matching and bounded on-device models if practical.
7. IROKA gateway: optional authenticated client with data minimization, timeout, cancellation and explicit disclosure.
8. Background work: WorkManager for deferrable work; foreground services only where Android policy and user-visible behavior permit.

## 3. Dependency direction

UI -> domain use cases -> repository and platform interfaces.
Data and Android adapters implement interfaces defined by domain.
IROKA adapter implements an IntelligenceProvider interface. Domain logic must not import IROKA SDK/network details.
No AI response is allowed to directly call Android privileged APIs. It proposes a typed action; a policy gate validates identity, permission, risk and owner approval before execution.

## 4. Storage design

- Room is the structured local persistence layer.
- SQLCipher is a candidate for database-at-rest encryption; verify current Android compatibility, maintenance, licensing and build reproducibility before adoption.
- Android Keystore protects wrapping keys or key-encryption keys; do not store raw encryption keys in source, preferences or database.
- DataStore stores non-secret settings only.
- Separate ordinary app data from vault-protected data using distinct key domains and explicit access checks.
- Exclude sensitive databases, recordings, exports and keys from cloud backup by default. Define an explicit encrypted backup design before enabling backup.
- Use atomic migrations, integrity checks and recovery tests.

## 5. IROKA network boundary

- Remote IROKA is disabled until the owner connects and authorizes it.
- Default request payload excludes raw call audio, full message history, contacts and recordings.
- Send the minimum task-specific context; prefer local redaction and summaries.
- TLS required. Credentials held in Keystore-backed storage; never in BuildConfig, source, logs or committed config.
- Define request/response schemas, versioning, timeouts, retry limits, cancellation, audit metadata and error handling.
- Remote output is untrusted content, not executable instruction.
- On timeout, offline state or provider error, return to local rules and assisted mode.
- Owner can inspect and revoke the connection and data categories.

## 6. Action authorization

Every proposed action is represented as a typed command with:
- action type and target,
- originating trigger,
- data categories used,
- risk classification,
- required permission,
- approval requirement,
- expiry and idempotency identifier.

A deterministic local policy gate authorizes or rejects the command. AI cannot grant itself permissions, alter trusted-family registry, change emergency policy, disable alerts, or approve its own high-risk action.

## 7. Android platform constraints

- Default dialer role is needed for full dialer responsibilities and InCallService integration.
- Call screening requires user selection of the applicable screening role and is subject to Android API behavior.
- Default SMS role is needed for broad SMS/MMS handling and provider writes.
- Calendar and contacts require runtime permissions and should be optional.
- Notifications and full-screen intents are subject to Android version, user settings, notification channels, special access and platform policy.
- DND bypass is not guaranteed; user-controlled notification policy access may be required and OEM behavior varies.
- Third-party apps cannot assume arbitrary cellular call audio access or universal two-way call recording.
- Ordinary cellular call voice injection/answering is not a generally guaranteed capability for third-party apps.
- Validate every capability on supported devices and OS builds before describing it as supported.

## 8. Module boundaries

- :app — composition root and navigation.
- :core:domain — domain models, policies and use cases.
- :core:database — Room database, migrations and DAOs.
- :core:security — key lifecycle, vault crypto interfaces and biometric gate.
- :core:platform — Telecom, SMS, contacts, calendar, notifications and audio adapters.
- :core:iroka — provider interface and remote adapter.
- :feature:communications — call and message surfaces.
- :feature:family — trusted family and emergency flows.
- :feature:vault — protected archive and recordings.
- :feature:calendar — availability and reminders.
- :feature:settings — permissions, privacy, connections and audit view.

Module split may be adjusted after Gradle and test complexity assessment; security and domain boundaries must remain.

## 9. Quality attributes and tests

- Unit tests for policy engine, emergency transitions, identity matching and action authorization.
- Instrumentation tests for database encryption/key lifecycle, biometric lock, role onboarding and notification behavior.
- Contract tests for IROKA request/response schema and hostile/malformed outputs.
- Offline tests with airplane mode and network failure.
- Permission-denial and permission-revocation tests.
- Migration, backup exclusion, data deletion and process-death recovery tests.
- Battery/background restriction and OEM notification validation.

## 10. Decisions still open

Minimum SDK, target SDK, dependency versions, exact SQLCipher distribution, local speech models, IROKA endpoint/auth scheme, backup/recovery model, supported devices and legal requirements. No production API endpoint or API readiness is assumed by this document.
