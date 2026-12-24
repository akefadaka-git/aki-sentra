# AKI SENTRA — A1 Product Requirements Specification

- Document: AKIS-A1-PRD-001
- Version: 0.2 — owner-review draft
- Status: Architecture direction approved; requirements baseline not yet frozen
- Product: AKI SENTRA for Android
- Intelligence engine: IROKA

## 1. Product vision

AKI SENTRA is a privacy-first, local-first personal communications and security application. It unifies calling, messaging, contacts, calendar-aware availability, a protected communication archive, family priority and an AI secretary. IROKA provides optional advanced reasoning; essential communication and safety functions must remain useful without network access.

**Brand promise:** Your Life. Connected. Protected.

## 2. Product principles

1. Local-first: core data and essential workflows remain on the device by default.
2. Owner control: permissions are explicit, scoped, revocable and visible.
3. Safety before automation: family emergency priority cannot be silently suppressed or downgraded by AI or cloud availability.
4. Honest capability: the application must disclose Android, carrier, device and legal limitations.
5. Least privilege: request platform roles and permissions only when the user enables the corresponding feature.
6. No covert operation: no secret recording, unauthorized identity discovery or hidden data collection.
7. Interoperability: IROKA is an optional, replaceable intelligence provider, not a hard dependency for core operation.

## 3. Users and primary scenarios

- Owner managing personal calls, messages, appointments and trusted contacts.
- Owner protecting selected contacts and records in a secure vault.
- Owner receiving immediate attention alerts for registered family members.
- Owner using approved automated replies while busy, driving, sleeping or unavailable.
- Owner reviewing eligible recordings, transcripts, summaries and follow-up actions.
- Owner optionally connecting to IROKA for advanced reasoning and multilingual assistance.

## 4. Functional requirements

### FR-01 Contacts and identity
- Read and manage contacts only with user authorization.
- Distinguish verified in-app identity, local address-book match, unknown caller and withheld/private caller.
- Participating users may share a verified display identity through an explicit consent protocol.
- Never attempt to reveal carrier-withheld numbers or deanonymize a caller.

### FR-02 Calls
- Provide an Android dialer experience only after the user grants the relevant default-dialer role.
- Use call screening only after the user explicitly selects the app for that role.
- Support call history and owner-configured handling rules.
- Do not claim universal cellular call answering, call-audio access or two-way call recording.

### FR-03 Messaging
- Provide SMS/MMS management only when the user chooses the app as default SMS handler and grants required permissions.
- Support approved templates, language-aware drafts and owner-controlled sending.
- Never send sensitive, financial, legal or commitment-making messages without the configured approval.

### FR-04 Availability and scheduling
- Use authorized calendar data and owner-selected states: available, meeting, appointment, driving, sleeping, DND and custom.
- Generate contextual replies without inventing meetings, commitments or prior conversation.
- Make calendar access optional and revocable.

### FR-05 IROKA secretary
- Offer local deterministic rules for essential functions and optional remote IROKA reasoning.
- Distinguish automatic, assisted and owner-only actions.
- Identify itself as an assistant when speaking or messaging on the owner's behalf; do not impersonate the owner.
- Require confirmation for sensitive or consequential actions.

### FR-06 Family priority and emergency
- Allow owner-managed trusted-family registry, priority tiers, emergency phrases and escalation policy.
- Trigger a high-priority local alert for configured family signals, subject to Android permissions and OS behavior.
- Provide immediate owner takeover and clear escalation status.
- Explicit commands and trusted contact signals take precedence over routine automation.
- AI may add context but may not veto, suppress or silently downgrade a family emergency.
- Never claim that help, a call or a message was dispatched unless platform confirmation is received.

### FR-07 Communication archive and recording
- Archive only data the owner authorizes and the platform legally permits.
- Record audio only when lawful and required participant consent is obtained, with clear recording indication and controls.
- Provide playback, timestamps, optional transcripts, search, summaries, export and deletion for eligible recordings.
- Cellular call recording is device/OEM/carrier dependent and may be unavailable. App-owned VoIP recording is a separate, more controllable capability.
- Never bypass Android restrictions or consent requirements.

### FR-08 Secure vault
- Protect selected private contacts, messages, notes and eligible recordings using Android Keystore-backed key management and authenticated encryption.
- Require biometric/device credential authentication according to owner settings.
- Provide lock, timeout, recovery and deletion behavior documented before release.

### FR-09 Privacy and synchronization
- Keep data local by default.
- Any optional sync must be opt-in, encrypted in transit and at rest, documented by data category and revocable.
- No analytics or diagnostics may include message content, recordings, contact details or secrets by default.

### FR-10 Multilingual experience
- Initial UI and response languages: Amharic and English.
- Language detection must expose uncertainty and allow owner correction.
- Additional languages are future scope.

## 5. Non-functional requirements

- Offline operation for core local contacts, rules, vault access subject to key availability, family rules and local reminders.
- Secure-by-default storage and transport.
- Clear permission rationale and graceful degradation when permission is denied.
- Accessibility, localization and usable text scaling.
- Battery-conscious background work; no permanent polling loop.
- Testable separation between platform adapters, domain rules, storage and AI providers.
- No secrets or personal data in source control, logs, crash reports or test fixtures.

## 6. Automation policy

| Action | Default policy |
|---|---|
| Local reminder / routine classification | Automatic, configurable |
| Draft routine reply | Automatic draft |
| Send routine reply | Only if owner explicitly enables a narrow rule |
| Reply to unfamiliar or sensitive message | Owner approval |
| Make/decline call | Owner policy and Android role constraints |
| Calendar commitment or cancellation | Owner approval |
| Share/export private content | Owner approval |
| Financial/legal/medical commitment | Owner-only |
| Emergency escalation | Preconfigured local procedure; report actual result |

## 7. Explicit exclusions

- Unauthorized caller identification or number discovery.
- Secret recording or consent bypass.
- Circumventing carrier, Android or OEM restrictions.
- Unrestricted AI control of the device.
- Unapproved financial transactions.
- Mandatory cloud account or cloud dependency for family priority.
- Claiming emergency services were contacted without confirmation.

## 8. Acceptance gates

- A1 requirements freeze requires owner approval of this document and unresolved decision register.
- A2 requires threat model, permission matrix, emergency state machine, IROKA contract and target-device feasibility evidence.
- A3 implementation begins only after A1/A2 gates are accepted.
- CI must validate exact commit SHA; failures, skipped tests and artifacts must be visible.
- No merge, release or deployment without explicit owner authorization.

## 9. Open decisions

1. Target Android API/minimum supported version and target handset validation.
2. Whether app will request default dialer and default SMS roles at first release or stage them by feature.
3. Local speech-to-text and text-to-speech engine selection/licensing.
4. Legal review for recording, consent, data protection and emergency escalation in every launch jurisdiction.
5. Whether encrypted backup/sync is in initial release or deferred.
6. Recovery model if device and Keystore keys are lost.
7. Final retention defaults and export format.

## 10. Approval record

The owner approved the **hybrid, local-first architecture direction** on 2026-12-21. This approval does not freeze every functional requirement or authorize implementation, release, merge or deployment. A1 remains a draft pending review of this consolidated baseline.
