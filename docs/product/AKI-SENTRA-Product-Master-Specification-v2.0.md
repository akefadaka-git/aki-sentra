# AKI SENTRA — Product Master Specification v2.0

**Status:** Approved product specification; implementation remains separately controlled  
**Repository:** `akefadaka-git/aki-sentra`  
**Target branch:** `main`  
**Baseline source SHA:** `9c76aea0efa255561d8ee000dd4872829e6a2445`  
**Target SDK:** 36 (must remain unchanged unless separately authorized)  
**Minimum SDK:** 31  
**Package:** `com.aki.sentra`  
**Reference device:** Samsung Galaxy A16 4G (SM-A165F)  
**Languages:** Amharic and English  
**AI assistant:** Iroka AI (ኢሮካ AI)

> This document defines product and engineering requirements. It does not itself authorize implementation, workflow changes, SDK changes, merges, releases or deployment. The first implementation milestone is Application Shell and Navigation.

---

## 0. Executive status and decision

The accepted source baseline is `9c76aea0efa255561d8ee000dd4872829e6a2445`. The previously inspected application root in `app/src/main/java/com/aki/sentra/MainActivity.kt` directly renders `OwnerControlsScreen`. The installed application launched on the reference phone, but Gate A was not accepted because the visible UI did not demonstrate a Dashboard or application navigation and bottom content overlapped/faded into the system-navigation area.

**First coding milestone:** replace the standalone Owner Controls root with a complete application shell, Dashboard and navigation; retain Owner Controls as a navigable destination. Do not begin with Iroka AI, automatic answering or recording.

## 1. Product vision and principles

AKI SENTRA is a secure, intelligent, modular Android platform for communication, productivity, scheduling, privacy and contextual assistance. It integrates contacts, messaging, secure communication, dialer and calls, Ethiopian/Gregorian calendars, occasion-aware availability, Iroka AI, personal productivity, personalization, accessibility, offline operation and optional synchronization.

Mandatory principles:

1. Security and privacy by design; least privilege.
2. Offline-first core functionality.
3. Amharic-first quality with complete English support.
4. User ownership and control of personal information.
5. Explicit permission and legally sufficient consent for sensitive operations.
6. Explainable automation and auditable AI actions.
7. Deterministic emergency and caller policies independent of AI/cloud availability.
8. Modular architecture, stable contracts and reusable UI.
9. Accessibility and responsive layouts.
10. Measurable acceptance with exact-SHA evidence.

Every feature must be classified as **required**, **optional**, **platform-dependent**, **external-service-dependent**, **deferred** or **prohibited**. A UI mock or simulated flow is not evidence of an operating-system capability.

---

# PART A — R1–R28 REQUIREMENTS AND TRACEABILITY

## 2. R1–R28 workstreams

### R1 — Baseline and source reconciliation
Preserve the accepted baseline; inventory screens, packages, dependencies, services, data stores, permissions and workflows. Classify each feature as existing, partial, absent, platform-dependent or external-service-dependent. Record source paths, exact SHAs, regression risks and evidence. No speculative claims about existing implementation.

**Exit:** complete read-only source reconciliation against an exact SHA.

### R2 — Application shell
Create the application root, Dashboard, global scaffold, shared application state, navigation integration and standard loading, empty, error and offline states. Owner Controls becomes a destination, not the application root.

**Exit:** fresh launch presents the intended Dashboard and usable shell.

### R3 — Navigation architecture
Define typed destinations and contracts, navigation host, back-stack behavior, state restoration, deep links where appropriate, permission-aware visibility and authorization at destination boundaries.

**Exit:** every registered permitted destination is reachable; back navigation and restoration work.

### R4 — Design system and reusable components
Centralize design tokens for color, typography, dimensions, spacing, elevation and motion. Provide reusable buttons, cards, lists, dialogs, bottom sheets, avatars, image and attachment previews, charts, widgets, loading/error/empty states and system-inset handling. Support light, dark, AMOLED and adaptive themes.

**Exit:** feature screens use shared components consistently and pass visual/accessibility checks.

### R5 — Amharic and English localization
Provide complete localized navigation, labels, forms, validation, errors, notifications, accessibility descriptions, date/time/number formatting, search normalization and language persistence. Support Ethiopic glyphs, mixed Amharic-English text and font fallback.

**Exit:** mandatory screens pass both language suites.

### R6 — Accessibility and responsive UI
Support screen readers, semantic descriptions, keyboard/focus navigation, dynamic text sizing, contrast, reduced motion, suitable touch targets, phone/tablet/foldable layouts and accessible call controls.

**Exit:** accessibility and layout acceptance pass on agreed device configurations.

### R7 — Security architecture
Define threat model, authentication/session controls, Android Keystore use, encryption at rest, key lifecycle, secure backup/recovery, privacy boundaries, audit events, retention and deletion.

**Exit:** security review and required storage/crypto tests pass.

### R8 — Identity and permissions
Define user identity, trusted devices, feature-level permissions, consent history, session management, permission status and revocation handling.

**Exit:** revoked access stops immediately and cannot be bypassed through another module.

### R9 — Contacts and relationship management
Support contacts, profiles, favorites, groups, organization contacts, multiple phone numbers, search/filtering, duplicate detection, import/export and contact-specific communication preferences. Access Android contacts only with permission.

**Exit:** persistence, offline behavior and permission boundaries pass.

### R10 — Productivity
Support tasks, notes, reminders, personal agenda, document integration, follow-up tracking, calendar-linked tasks and offline capture.

**Exit:** core operations persist offline and recover after process/device restart.

### R11 — Messaging
Provide inbox, conversation list, message thread, composer, attachments, drafts, search, status, groups, scheduled messages and privacy controls. SMS/MMS integration is conditional on Android role, policy and platform feasibility.

**Exit:** supported messaging is tested with the required role and permissions.

### R12 — Dialer and telephony
Provide keypad, contact lookup, favorites, incoming/active-call UI, controls, call history, caller identity, screening and Telecom integration. VoIP is a separate supported integration if implemented.

**Exit:** default Phone and Call Screening roles and actual device call paths are independently verified.

### R13 — Ethiopian Calendar
Implement Ethiopian/Gregorian date representation and two-way conversion; 13-month structure (12 regular months plus Pagume); leap-year handling; localized month/day names; event creation; recurrence; calendar widgets; configurable religious/public calendars; date-aware reminders.

**Exit:** independently verified reference tests cover leap years, month/year boundaries and conversion edge cases. Religious calendars are configurable, not assumed.

### R14 — Context and availability engine
Support Meeting, Church, Class, Sleeping, Traveling, Work, Focus, Personal and custom profiles. Inputs may include calendar events, recurrence, manual selection, optional location/activity, time zone and approved device signals. Explain activation reasons and permit manual correction.

**Exit:** deterministic, explainable policy selection; safe fallback when signals are missing or conflict.

### R15 — Communication policy engine
Implement per-occasion caller rules, priority/emergency contacts, blocked/unknown callers, repeat-caller escalation, auto-reply/answer authorization, manual override, rule precedence and conflict detection.

**Exit:** deterministic test coverage for policy combinations; security rules cannot be overridden by AI.

### R16 — Iroka AI architecture
Iroka AI (ኢሮካ AI) is the sole assistant identity in AKI SENTRA. Capabilities include personal assistance, natural-language search, Amharic/English interaction, schedule assistance, message drafting, summaries, caller interaction, briefings, task extraction and explicitly approved contextual actions.

**Exit:** every AI capability uses scoped feature interfaces and authorization gates.

### R17 — Personal communication memory
Store only permitted, relevant preferences and context: language, contact preferences, approved style and task-relevant conversation context. Provide inspect, correct, delete, retention and source/provenance controls. No unrestricted silent conversation harvesting.

**Exit:** user can inspect, correct and delete memory; data access is scoped and auditable.

### R18 — Iroka AI Call Receptionist
Provide transparent AI introduction, language selection, request identification, message-taking, urgency classification, approved information responses, follow-up creation, owner notification and handoff where supported. Never impersonate the owner.

**Exit:** actual answering is demonstrated on supported call types/devices, not simulated.

### R19 — Recording and conversation review
Assess technical/legal feasibility; provide required notices and consent, visible recording state, encrypted storage, transcription, summaries, review history, retention, export, deletion and audit. Recording, transcription and AI analysis are separate permissions.

**Exit:** recording is enabled only on supported call types after required consent and compliance checks.

### R20 — Automation engine
Provide triggers, conditions, actions, schedules, recurrence, priorities, user approvals, execution history, failure recovery, duplicate-action prevention and a global disable control.

**Exit:** automation is deterministic, auditable and cannot bypass policy/security services.

### R21 — Personal secretary
Provide configurable morning briefings, meeting preparation, post-meeting summaries, follow-up reminders, commitment tracking, message backlog summaries, conflict detection and scheduling suggestions.

**Exit:** commitments and consequential actions require user confirmation unless covered by a narrowly scoped pre-approved rule.

### R22 — Personal knowledge graph
Represent people, organizations, events, conversations, documents, tasks and relationships with provenance and permission boundaries.

**Exit:** every relationship has a traceable source and access policy.

### R23 — Synchronization and continuity
Provide optional encrypted synchronization, offline-first operation, conflict resolution, backup/restore, device migration, selective sync, status and trusted-device management.

**Exit:** offline data survives restart; sync conflicts are recoverable and cloud use is opt-in.

### R24 — Personalization and asset platform
Support 10,000+ searchable icons via modular packs, font/theme packs, widgets, cards, charts, avatars, media previews, custom layouts, favorites, previews and license/attribution records. Do not bundle all full-resolution assets into the base APK; use indexed metadata and on-demand loading.

**Exit:** packs are searchable, license-checked and meet APK/startup/memory budgets.

### R25 — Extensions and integrations
Provide versioned module contracts, permissioned extensions, integration registry, external-service configuration, enable/disable, audit and capability isolation.

**Exit:** extensions cannot access protected data without explicit capability authorization.

### R26 — Observability and diagnostics
Provide crash/performance diagnostics, permission/background/sync/storage diagnostics, security event history and user-controlled diagnostic sharing. Ordinary logs must not contain message contents, secrets, recordings or transcripts.

**Exit:** useful diagnostics without sensitive-content leakage.

### R27 — Quality and regression
Provide unit, integration, database, Compose UI, security, permission, localization, accessibility, offline/recovery, performance and device tests.

**Exit:** required tests pass on the exact target SHA with inspectable results.

### R28 — Release readiness
Complete source reconciliation, dependency/license review, security review, regression, APK verification/checksum, device acceptance, release documentation and rollback plan.

**Exit:** release readiness is evidenced and separately authorized. No deployment is implied.

---

# PART B — SCREEN-BY-SCREEN UI INVENTORY

## 3. Global application shell

| ID | Screen | Required elements |
|---|---|---|
| UI-001 | Welcome | Branding, onboarding, language |
| UI-002 | Dashboard | Widgets, cards, activity |
| UI-003 | Application Launcher | Feature tiles and navigation |
| UI-004 | Global Search | Search, filters, results |
| UI-005 | Notifications | Notification list and actions |
| UI-006 | User Profile | Identity and preferences |
| UI-007 | Global Settings | Configuration categories |
| UI-008 | Help and Support | Help, diagnostics and guides |

## 4. Communication

| ID | Screen | Required elements |
|---|---|---|
| UI-009 | Contacts | List, search, filters |
| UI-010 | Contact Details | Avatar, numbers, actions |
| UI-011 | Contact Editor | Forms and validation |
| UI-012 | Groups | Group list and members |
| UI-013 | Messages Inbox | Conversation cards |
| UI-014 | Conversation | Bubbles, attachments, composer |
| UI-015 | Message Search | Search and results |
| UI-016 | Dialer | Keypad and suggestions |
| UI-017 | Incoming Call | Caller identity and controls |
| UI-018 | Active Call | Call controls and status |
| UI-019 | Call History | Incoming, outgoing, missed |
| UI-020 | Call Details | Duration and permitted history |
| UI-021 | Voicemail | Supported voicemail records |
| UI-022 | Secure Conversations | Verified identities and protected messages |

## 5. Calendar and context

| ID | Screen | Required elements |
|---|---|---|
| UI-023 | Ethiopian Calendar | E.C. calendar grid |
| UI-024 | Gregorian Calendar | G.C. calendar grid |
| UI-025 | Dual Calendar | Linked date views |
| UI-026 | Agenda | Event timeline |
| UI-027 | Event Editor | Date, recurrence, location |
| UI-028 | Occasion Profiles | Meeting, Church, Class, Sleep, Travel |
| UI-029 | Availability Dashboard | Current/next availability |
| UI-030 | Caller Policy Manager | Allow, silence, escalation |
| UI-031 | Schedule Automation | Rule editor and conditions |
| UI-032 | Calendar Settings | Sources and preferences |

## 6. Iroka AI

| ID | Screen | Required elements |
|---|---|---|
| UI-033 | Iroka AI Home | Assistant interface |
| UI-034 | AI Conversation | Text and voice |
| UI-035 | AI Call Receptionist | Caller handling |
| UI-036 | AI Language Settings | Amharic and English |
| UI-037 | Communication Memory | Preferences and context |
| UI-038 | AI Action Approval | Proposed actions |
| UI-039 | AI Activity History | Actions and explanations |
| UI-040 | AI Privacy Settings | Consent and processing |

## 7. Recording and review

| ID | Screen | Required elements |
|---|---|---|
| UI-041 | Recording Library | Protected recording list |
| UI-042 | Recording Details | Playback and metadata |
| UI-043 | Transcript Viewer | Transcript and speaker labels |
| UI-044 | Call Summary | Summary and follow-ups |
| UI-045 | Consent Manager | Recording policies |
| UI-046 | Retention Manager | Deletion and export |

## 8. Productivity

| ID | Screen | Required elements |
|---|---|---|
| UI-047 | Tasks | Task list and filters |
| UI-048 | Task Details | Due dates and completion |
| UI-049 | Notes | Note list |
| UI-050 | Note Editor | Rich editing |
| UI-051 | Documents | Document list |
| UI-052 | Document Viewer | Preview and actions |
| UI-053 | Reminders | Reminder list |
| UI-054 | Daily Briefing | Schedule and priorities |
| UI-055 | Follow-up Center | Outstanding commitments |

## 9. Security, personalization and system

| ID | Screen | Required elements |
|---|---|---|
| UI-056 | Security Center | Security status |
| UI-057 | Privacy Dashboard | Data access and consent |
| UI-058 | Authentication | PIN and biometrics |
| UI-059 | Trusted Devices | Device sessions |
| UI-060 | Security Events | Audit records |
| UI-061 | Backup and Restore | Backup operations |
| UI-062 | Sync Center | Sync status |
| UI-063 | Theme Manager | Theme selection |
| UI-064 | Icon Pack Manager | Search and installation |
| UI-065 | Font Manager | Font packs and preview |
| UI-066 | Widget Manager | Dashboard customization |
| UI-067 | Language Manager | Language packages |
| UI-068 | Accessibility Settings | Accessibility preferences |
| UI-069 | Automation Manager | Automation rules |
| UI-070 | Diagnostics | Health and technical status |

Every screen must define loading, empty, error, offline, permission-denied and recovery states.

---

# PART C — MODULE ARCHITECTURE AND DEPENDENCIES

## 10. Logical architecture

```text
AKI SENTRA APPLICATION
├── Application Shell
│   ├── Dashboard
│   ├── Navigation
│   ├── Launcher
│   └── Global Search
├── Shared Platform
│   ├── Design System
│   ├── Localization
│   ├── Identity
│   ├── Permissions
│   ├── Security
│   ├── Persistence
│   ├── Background Work
│   ├── Notifications
│   └── Diagnostics
├── Feature Modules
│   ├── Contacts
│   ├── Messaging
│   ├── Dialer and Call History
│   ├── Secure Communication
│   ├── Ethiopian Calendar
│   ├── Context Engine
│   ├── Productivity
│   ├── Personalization
│   ├── Automation
│   ├── Recording and Review
│   └── Knowledge Graph
├── Intelligence Platform
│   ├── Iroka AI
│   ├── Language Intelligence
│   ├── Communication Memory
│   ├── AI Receptionist
│   └── Personal Secretary
└── Integration Platform
    ├── Telecom Adapters
    ├── Calendar Adapters
    ├── Optional Cloud Services
    └── Extension Interfaces
```

## 11. Proposed Gradle module boundaries

Proposed boundaries, not claims about existing modules:

- `:app`
- `:core:common`
- `:core:designsystem`
- `:core:navigation`
- `:core:database`
- `:core:datastore`
- `:core:security`
- `:core:identity`
- `:core:permissions`
- `:core:localization`
- `:core:notifications`
- `:core:diagnostics`
- `:feature:dashboard`
- `:feature:contacts`
- `:feature:messaging`
- `:feature:dialer`
- `:feature:callhistory`
- `:feature:calendar`
- `:feature:context`
- `:feature:productivity`
- `:feature:securecommunication`
- `:feature:iroka`
- `:feature:automation`
- `:feature:recording`
- `:feature:personalization`
- `:feature:securitycenter`
- `:feature:settings`

Extract modules incrementally according to real ownership and dependency needs; do not create empty modules merely to inflate module count.

## 12. Dependency rules

1. Features may depend on approved shared-core interfaces.
2. Shared core must not depend on feature implementations.
3. Contacts must not depend directly on Iroka AI.
4. Iroka AI accesses features through explicit interfaces.
5. Telephony adapters cannot bypass communication policy.
6. Recording cannot bypass consent and security services.
7. Calendar/context must remain useful offline.
8. UI layers cannot execute unrestricted data/network operations.
9. Sensitive operations require authorization at domain/service boundaries.
10. Cyclic dependencies are prohibited.

## 13. Dependency graph and implementation order

```mermaid
flowchart TD
 A["R1 Source reconciliation"] --> B["R2 Application shell"]
 B --> C["R3 Navigation"]
 B --> D["R4 Design system"]
 D --> E["R5 Localization"]
 D --> F["R6 Accessibility"]
 A --> G["R7 Security"]
 G --> H["R8 Identity and permissions"]
 H --> I["R9 Contacts"]
 H --> J["R10 Productivity"]
 H --> K["R11 Messaging"]
 G --> L["R12 Telephony feasibility"]
 A --> M["R13 Ethiopian Calendar"]
 M --> N["R14 Context engine"]
 N --> O["R15 Communication policies"]
 G --> P["R16 Iroka AI"]
 I --> Q["R17 Communication memory"]
 K --> Q
 O --> R["R18 AI receptionist"]
 P --> R
 L --> R
 L --> S["R19 Recording feasibility"]
 G --> S
 O --> T["R20 Automation"]
 P --> T
 J --> U["R21 Personal secretary"]
 P --> U
 I --> V["R22 Knowledge graph"]
 J --> V
 K --> V
 G --> W["R23 Synchronization"]
 D --> X["R24 Personalization"]
 W --> Y["R25 Extensions"]
 B --> Z["R26 Diagnostics"]
 Z --> AA["R27 Quality"]
 AA --> AB["R28 Release readiness"]
```

This is a dependency model, not permission to implement all workstreams at once.

---

# PART D — DATA OWNERSHIP AND PERSISTENCE

## 14. Data ownership matrix

| Data | Owning module | Proposed persistence |
|---|---|---|
| User profile | Identity | Protected local database |
| Contacts | Contacts | Room and authorized OS integration |
| Messages | Messaging | Room and supported OS integration |
| Call metadata | Telephony | Authorized platform source/local metadata |
| Calendar events | Calendar | Room and authorized calendar integration |
| Occasion rules | Context | Room/DataStore |
| Communication policies | Policy Engine | Protected local database |
| AI preferences | Iroka AI | Encrypted local database |
| AI memory | Memory | Encrypted, scoped storage |
| Recordings | Recording | Protected encrypted files |
| Transcripts | Recording/Review | Encrypted database |
| Tasks and notes | Productivity | Room |
| Theme preferences | Personalization | DataStore |
| Icon/font metadata | Personalization | Indexed local metadata |
| Security events | Security | Protected append-oriented storage |
| Sync metadata | Sync | Room/DataStore |

## 15. Persistence requirements

- Room for structured local data.
- DataStore for small preference values.
- WorkManager for deferrable persistent background work.
- Large media files stored separately from database rows.
- Sensitive files encrypted and authenticated.
- Versioned and tested database migrations.
- No destructive migration without a data-preservation plan.
- No sensitive content in ordinary logs.
- Encrypted backup and tested recovery.
- Durable offline operations.
- Conflict-aware synchronization; no blind overwrites.

---

# PART E — ANDROID PERMISSIONS AND ROLE MATRIX

## 16. Permission and role matrix

| Capability | Permission/API/role | Constraint |
|---|---|---|
| Contacts | `READ_CONTACTS`, `WRITE_CONTACTS` | Runtime permission |
| Phone state | Relevant `READ_PHONE_STATE` APIs | Runtime/feature dependent |
| Default dialer | `ROLE_DIALER` | User-selected role |
| Call screening | `ROLE_CALL_SCREENING` | User-selected role |
| Call history | `READ_CALL_LOG` | Restricted |
| SMS | SMS permission group/default SMS role | Restricted |
| Microphone | `RECORD_AUDIO` | Runtime permission |
| Camera | `CAMERA` | Runtime permission |
| Notifications | `POST_NOTIFICATIONS` where applicable | Runtime permission |
| Location | Coarse/fine location | Runtime permission |
| Background location | `ACCESS_BACKGROUND_LOCATION` | Separate restricted approval |
| Bluetooth | Version-appropriate Bluetooth permissions | Version-dependent |
| Calendar provider | `READ_CALENDAR`, `WRITE_CALENDAR` if used | Runtime permission |
| Biometrics | `BiometricPrompt` | System-mediated |
| Secure keys | Android Keystore | Platform API |
| Background work | WorkManager | Platform service |

## 17. Permission rules

1. Request only permissions needed by implemented functionality.
2. Explain purpose before requesting.
3. Request the appropriate default-handler role before restricted SMS/Call Log permissions.
4. Stop using restricted capabilities immediately when the role is lost.
5. Never use Accessibility Services to bypass restricted permissions.
6. Never derive restricted data through hidden alternate methods.
7. Do not declare placeholder sensitive permissions for future features.
8. Provide a useful degraded mode when permission is declined.
9. Keep optional location/activity recognition disabled until explicitly enabled.
10. Treat Android version, OEM, carrier and distribution policy as feasibility constraints.

---

# PART F — SECURITY THREAT MODEL AND PRIVACY

## 18. Security objectives

Protect personal identity, contacts, messages, call metadata, recordings, transcripts, AI memory, calendar/location context, credentials, cryptographic keys and backups.

## 19. Threat and mitigation matrix

| Threat | Required mitigation |
|---|---|
| Device theft | Device authentication and protected storage |
| Unauthorized app access | Least privilege and capability checks |
| Database extraction | Encryption and protected key management |
| Backup exposure | Encrypted backup and recovery |
| AI prompt injection | Untrusted-input isolation and action validation |
| Malicious attachment | Safe file handling and content validation |
| Spoofed caller identity | Identity confidence; no automatic trust escalation |
| Unauthorized recording | Consent enforcement and visible recording status |
| Log leakage | Redaction and safe structured logging |
| Unauthorized synchronization | Authenticated encrypted transport |
| Privilege escalation | Authorization at service boundaries |
| Automation abuse | Rule validation and audit trail |
| Permission revocation | Immediate safe degradation |
| Compromised extension | Capability isolation and revocation |

## 20. Mandatory privacy policy

- No advertising use of personal communication data.
- AI access scoped to the approved task.
- Separate controls for answering, recording, transcription and AI analysis.
- Users can inspect and delete communication memory.
- No silent sensitive-data upload.
- Cloud processing requires explicit authorization.
- Configurable retention and deletion.
- Export and permanent deletion support.
- Auditable security events.
- No AI-generated message or commitment outside its authorization.
- No covert microphone activation or secret recording.

---

# PART G — IROKA AI ARCHITECTURE AND ACTION BOUNDARIES

## 21. Iroka AI service components

Proposed service interfaces:

- `IrokaAssistantService`
- `IrokaLanguageService`
- `IrokaContextService`
- `IrokaMemoryService`
- `IrokaActionPlanner`
- `IrokaPermissionGate`
- `IrokaResponseValidator`
- `IrokaAuditService`

Iroka AI is not a privileged superuser. It is a client of scoped feature interfaces.

## 22. AI action classification

| Class | Example | Control |
|---|---|---|
| A0 — Read | Summarize permitted content | Authorized data scope |
| A1 — Suggest | Draft a reply | User review |
| A2 — Routine action | Send approved template | Explicit pre-authorization |
| A3 — Sensitive action | Share private information | Per-action confirmation |
| A4 — Critical action | Financial/legal/emergency commitment | Human control; no autonomous commitment |

Iroka AI cannot bypass Android permissions, change security policy, grant itself permissions, access all conversations by default, impersonate the owner, invent approvals, disable audit records, record secretly or override blocked callers.

## 23. Language intelligence

- Amharic and English detection.
- Contact-specific language preferences.
- Mixed-language support.
- Confidence thresholds and clarification when uncertain.
- Preserve meaning and formality.
- User override.
- Local processing where feasible.

---

# PART H — ETHIOPIAN CALENDAR AND OCCASION ENGINE

## 24. Ethiopian Calendar specification

- Full Ethiopian date representation.
- Gregorian date representation.
- Two-way conversion.
- Thirteen-month structure: twelve regular months and Pagume.
- Correct leap-year handling.
- Ethiopian/Gregorian date selection.
- Recurring events.
- Configurable religious and public holiday calendars.
- Localized date display.
- Calendar event search and reminders.
- Correct time-zone and date-boundary handling.

Store event instants unambiguously (for example UTC) while preserving original calendar system and local date/time metadata when needed. Conversion algorithms require documented provenance and independent reference tests.

## 25. Occasion profiles

Meeting, Church, Class, Sleeping, Traveling, Work, Focus, Personal and Custom.

Inputs can include calendar events, recurring schedules, manual selections, optional location/activity, time zone and approved device-state signals.

Policy precedence:

1. Emergency policy.
2. Explicit owner override.
3. Verified priority-contact rule.
4. Active occasion policy.
5. Default availability policy.

Conflicts must be resolved deterministically using the safest configured outcome, with an explanation to the owner.

---

# PART I — REPEAT CALLER, AUTO ANSWERING AND RECORDING

## 26. Repeat-caller rule

Default requested policy: **two calls from the same normalized caller identity within a rolling 15-minute window**.

Workflow:

1. Receive first call.
2. Check caller identity and active occasion.
3. Apply first-call policy.
4. Store only permitted call metadata.
5. Receive second call within the configured window.
6. Determine whether caller identity matches with sufficient confidence.
7. Evaluate blocked, unknown, priority and emergency policies.
8. If all answering conditions pass, apply the configured Iroka AI receptionist policy.
9. Otherwise continue screening/silence behavior.
10. Notify owner and create an auditable outcome.

Unknown, hidden, blocked or uncertain identities do not gain priority merely by calling repeatedly. Emergency and explicit owner policies take precedence.

## 27. AI receptionist workflow

1. Verify answering is enabled.
2. Verify supported Android call-control capability.
3. Check active occasion.
4. Check caller authorization.
5. Answer only if every condition passes.
6. Clearly identify itself as Iroka AI.
7. Select Amharic or English from permitted preferences and confidence.
8. Ask the caller how it can help.
9. Capture the request.
10. Provide only approved information.
11. Escalate uncertain, sensitive or urgent matters.
12. Notify the owner.
13. Save only permitted outcomes and audit events.

The AI must not impersonate the owner or fabricate a commitment.

## 28. Recording workflow

1. Assess device and call-type feasibility.
2. Check applicable legal and consent requirements.
3. Provide required notice.
4. Obtain legally sufficient consent.
5. Display recording state.
6. Record only after all required conditions pass.
7. Encrypt the recording.
8. Apply retention metadata.
9. Transcribe only when separately authorized.
10. Summarize only when separately authorized.
11. Notify the owner.
12. Enforce retention, export and deletion.

If capability or consent cannot be verified, do not record. Metadata or manually entered notes may be retained only where independently authorized. A summary/transcript is not a verbatim recording.

---

# PART J — LOCALIZATION AND PERSONALIZATION

## 29. Language package architecture

Each package provides UI strings, plural rules, date/number formats, typography configuration, search normalization, accessibility descriptions, error messages, notifications and optional voice configuration.

## 30. Amharic acceptance

Test Ethiopic glyph coverage, shaping, mixed Latin/Ethiopic text, punctuation, wrapping, font fallback, search normalization, accessibility descriptions, date/number rendering, notifications and call interfaces.

## 31. English acceptance

Test complete interface coverage, pluralization, date/number formats, long strings, responsive layouts, accessibility and notifications.

## 32. Personalization

- 10,000+ searchable icons through modular packs.
- Licensed font packs with Amharic/English coverage.
- Theme packs.
- Dashboard widgets and editor.
- Cards and charts.
- Avatars and image components.
- Custom shortcuts, favorites and previews.
- Asset fallback and pack removal.

---

# PART K — DEVICE FEASIBILITY AND ACCEPTANCE

## 33. Reference device and known baseline

- Device: Samsung Galaxy A16 4G, SM-A165F.
- Package: `com.aki.sentra`.
- Previously installed version: `0.1.0`, version code 1.
- Minimum SDK: 31.
- Target SDK: 36.
- Baseline SHA: `9c76aea0efa255561d8ee000dd4872829e6a2445`.

## 34. Device acceptance matrix

| ID | Test | Expected result |
|---|---|---|
| DEV-01 | Fresh launch | Dashboard opens |
| DEV-02 | Navigation | All permitted destinations accessible |
| DEV-03 | Back navigation | Correct stack behavior |
| DEV-04 | State restoration | Required state survives recreation |
| DEV-05 | System insets | No content obscured by system bars |
| DEV-06 | Resize | No broken layouts |
| DEV-07 | Theme | Dark/light correct |
| DEV-08 | Amharic | Ethiopic text correct |
| DEV-09 | English | Complete localization |
| DEV-10 | Offline | Core functions usable |
| DEV-11 | Persistence | Data survives restart |
| DEV-12 | Permission denial | Safe degradation |
| DEV-13 | Permission revocation | Unauthorized access stops |
| DEV-14 | Security | Protected data inaccessible |
| DEV-15 | Calendar | Reference conversion tests pass |
| DEV-16 | Occasion policy | Correct deterministic selection |
| DEV-17 | Repeat caller | 15-minute rule works |
| DEV-18 | AI answering | Supported call path proven |
| DEV-19 | Recording | Consent and device conditions enforced |
| DEV-20 | Memory | Review/correction/deletion work |
| DEV-21 | Accessibility | Screen reader and scaling pass |
| DEV-22 | Performance | Agreed thresholds pass |
| DEV-23 | Battery | Background work bounded |
| DEV-24 | Recovery | Process/device restart recovery passes |

### Gate A remediation acceptance

Gate A remains **NOT ACCEPTED** until:

- Dashboard is visible and functional.
- Application navigation is present and usable.
- Owner Controls is reachable through navigation.
- Bottom content respects system-bar insets.
- Standalone Owner Controls root is replaced.
- Existing Owner Controls behavior is preserved.
- No fatal crash or ANR occurs in acceptance.
- Reference-device tests pass.

---

# PART L — EXACT-SHA IMPLEMENTATION AND CI SEQUENCE

## 35. Immutable baseline and change control

Accepted baseline: `9c76aea0efa255561d8ee000dd4872829e6a2445`.

A3.7 specification branch: `docs/a3.7-api37-acceptance-spec`.  
A3.7 specification SHA: `d8eaf10a94f23090ace80c560a0cd90f43b8a2ad`.  
PR #4 remains draft and unmerged.

No baseline rewrite, force push, unauthorized merge or deployment.

## 36. First coding milestone — Application Shell and Navigation

**Scope:**
- Application root.
- Dashboard.
- Navigation host and destination registry.
- Owner Controls as a destination.
- Shared scaffold and application state.
- System-bar inset handling.
- Loading/error/offline states.
- Shell-specific unit and UI tests.

**Explicit exclusions:**
- No Iroka AI implementation.
- No automatic answering.
- No call recording.
- No telephony behavior changes.
- No target-SDK change.
- No unrelated refactoring.

**Proposed branch:** `feat/application-shell-navigation`.

Record the implementation SHA only after a real commit. Never predict or fabricate it.

## 37. Dependency-ordered workstream sequence

| Order | Workstream | Prerequisite |
|---|---|---|
| 0 | R1 source reconciliation | Accepted baseline |
| 1 | R2 application shell | R1 |
| 2 | R3 navigation | R2 |
| 3 | R4 design system | R2 |
| 4 | R5 localization | R4 |
| 5 | R6 accessibility | R4/R5 |
| 6 | R7 security architecture | R1 |
| 7 | R8 identity and permissions | R7 |
| 8 | R9 contacts | R8 |
| 9 | R10 productivity | R8/R13 |
| 10 | R11 messaging | R7/R8/R9 |
| 11 | R12 telephony | R7/R8 and feasibility gate |
| 12 | R13 Ethiopian Calendar | R1 |
| 13 | R14 context engine | R8/R13 |
| 14 | R15 communication policies | R12/R14 |
| 15 | R16 Iroka AI | R7/R8 |
| 16 | R17 communication memory | R9/R11/R16 |
| 17 | R18 AI receptionist | R12/R15/R16 |
| 18 | R19 recording | R7/R12/legal and device feasibility |
| 19 | R20 automation | R15/R16 |
| 20 | R21 personal secretary | R10/R13/R16 |
| 21 | R22 knowledge graph | R9/R10/R11 |
| 22 | R23 synchronization | R7/R8/data ownership |
| 23 | R24 personalization | R4/R5 |
| 24 | R25 extensions | Stable core contracts |
| 25 | R26 diagnostics | R2/R7 |
| 26 | R27 quality validation | Implemented workstreams |
| 27 | R28 release readiness | Required gates |

## 38. Mandatory CI execution rules

1. Inventory queued/running workflows before starting any workflow.
2. Execute one workflow at a time in dependency order.
3. Never duplicate or overlap workflows.
4. Prefer push-triggered CI; avoid unnecessary manual dispatch.
5. Stop immediately on first failure.
6. Inspect failed action logs, JUnit and artifacts for the exact SHA.
7. Repair only the evidenced defect.
8. Rerun only the failed action or minimum dependent checks.
9. Do not rerun passed or unrelated jobs without justification.
10. Do not proceed to a dependent workflow until prerequisites pass.
11. Preserve JUnit and build artifacts.
12. Record exact SHA and direct run URL for every workflow mentioned.
13. Keep implementation PRs draft/unmerged until gates pass.
14. No merge, release or deployment without explicit authorization.

## 39. Required CI evidence

For every relevant run retain workflow URL, run ID, exact SHA, state, test summary, JUnit XML, APK/build artifact, checksum, skipped tests/reasons and failure diagnostics.

---

# PART M — DEFINITION OF DONE AND RELEASE BLOCKERS

## 40. Product completion

Completion requires functional screens, consistent navigation, clear data ownership, enforced permissions, effective security, complete Amharic/English support, verified Ethiopian date conversion, deterministic occasion rules, permission-controlled Iroka AI, proven telephony, compliant recording, reliable offline behavior, acceptable performance, accessibility, exact-SHA CI evidence and device acceptance.

## 41. Release blockers

- Broken Dashboard or navigation.
- Unauthorized data access.
- Unprotected sensitive information.
- Unexplained automatic messages or calls.
- Recording without required consent.
- Unreliable emergency handling.
- Incorrect Ethiopian calendar conversion.
- Critical Amharic rendering defects.
- Unresolved critical vulnerabilities.
- Failed mandatory regression.
- Missing exact-SHA evidence.

## 42. Current disposition

| Item | Status |
|---|---|
| Accepted baseline | Preserved |
| Target SDK | 36 |
| Gate A | Not accepted |
| R0 findings | Established |
| R1–R28 | Specified |
| Application implementation | Requires separate authorization |
| CI/workflow modification | Not authorized by this document |
| Gate B | Held |
| Merge/release/deployment | Requires separate authorization |

## 43. Approval and change control

This v2.0 document is the approved product specification once accepted by the project owner. Any material change must identify requirement ID, reason, affected modules, security/dependency implications, acceptance-test changes and approval status.

**First implementation milestone:** Application Shell and Navigation.

**First milestone exit:** Dashboard and navigation defects are corrected, Owner Controls is reachable as a destination, system insets are correct, tests pass on the exact SHA and reference-device acceptance is documented.

**This specification approval does not authorize implementation, CI modification, target-SDK change, Gate B, merge, release or deployment.**

---

## Official technical references

- Android Telecom framework: https://developer.android.com/develop/connectivity/telecom
- InCallService: https://developer.android.com/reference/android/telecom/InCallService
- CallScreeningService: https://developer.android.com/reference/android/telecom/CallScreeningService
- RoleManager: https://developer.android.com/reference/android/app/role/RoleManager
- Google Play SMS and Call Log permissions policy: https://support.google.com/googleplay/android-developer/answer/9047303

**End of AKI SENTRA Product Master Specification v2.0**
