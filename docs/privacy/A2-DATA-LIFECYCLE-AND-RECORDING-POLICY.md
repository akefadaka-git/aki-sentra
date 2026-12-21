# A2 — Data Lifecycle, Retention and Recording Policy

- Document: AKIS-A2-DATA-001
- Version: 0.2 — owner-approved retention schedule
- Status: Retention periods approved for v1 on 2026-12-21; jurisdiction-specific legal review remains required

## 1. Data classification

| Category | Examples | Default location / handling |
|---|---|---|
| Public app data | UI assets, bundled help | App package |
| Owner preferences | Language, appearance, feature toggles | Local DataStore; no secrets |
| Operational metadata | Permission state, app diagnostics | Local; content-free |
| Personal records | Contacts selected/imported, calendar metadata, call/SMS metadata | Local database, only with permission and purpose |
| Vault records | Selected private messages, notes, eligible recordings | Separate encrypted vault domain |
| Credentials and keys | IROKA tokens, wrapping keys | Keystore-backed secure storage; never logs/backups |
| Emergency events | Trigger class, source reference, state and outcomes | Local persisted safety store; minimal content |
| Remote task context | Minimized context approved for one IROKA task | Transient encrypted transport; no default content retention |

## 2. Collection and purpose limitation

- Collect only the data required for a feature the owner enabled.
- Explain purpose and storage location before access.
- Calendar, contacts, microphone and communication-provider access are optional and revocable.
- No broad notification scraping or accessibility-service collection as a substitute for platform APIs.
- Do not infer or collect location unless a separately approved feature requires it.
- No analytics by default that contain content, identifiers or secrets.

## 3. Retention schedule — owner approved 2026-12-21

The owner explicitly approved the following v1 retention periods on 2026-12-21:

| Data category | Approved retention | Required handling |
|---|---|---|
| Active emergency events | Until resolved or dismissed | Persist locally; do not purge while active. Record terminal transition and timestamp. |
| Resolved emergency records | 90 days after resolution | Purge after the 90-day period; preserve only the minimum audit evidence required by the security-audit rule. |
| Diagnostic logs | 30 days | Content-free; exclude message bodies, call content, credentials, tokens and secrets. |
| Security audit events | 180 days | Restrict access; record security-relevant actions without communication content. |

Implementation requirements:
- Retention timers use persisted timestamps and deterministic local processing; they must survive process restart and device reboot.
- Deletion jobs must be idempotent, auditable and safe when the device is offline. Do not claim deletion of exported or independently backed-up copies.
- An emergency event that remains active is not subject to the resolved-record 90-day purge.
- The 180-day security-audit schedule applies to security audit events, not to diagnostic logs or communication content.
- No indefinite collection or unbounded retention is permitted.
- These periods are owner-approved product policy, not legal advice or proof of jurisdictional compliance.

The following categories remain excluded or disabled in v1 and therefore have no retention schedule: recordings, transcripts, passive full-content call/SMS archives, cloud sync/backup and remote IROKA task/content retention. Any future activation requires a separate owner decision, purpose, retention rule, deletion route, backup behavior and applicable legal/security review.

## 4. Recording gate

Recording is disabled by default. A recording feature may be enabled only after:
1. jurisdiction-specific legal review for every launch market;
2. participant consent model and withdrawal behavior are approved;
3. supported audio source and device behavior are verified;
4. visible recording indicator, start/stop controls and interruption handling are tested;
5. retention, export, deletion and backup behavior are documented;
6. no platform, carrier or OEM restriction is bypassed.

No secret recording, hidden microphone use, call-audio workaround or assumption of universal cellular call recording. App-owned VoIP recording is a separate feature and still requires consent and legal review.

## 5. Export and deletion

- Export is owner-initiated and shows exactly which categories are included.
- Sensitive exports require owner authentication and an explicit destination choice.
- Delete operations remove app references and encrypted data where feasible; explain flash-storage and external-copy limitations.
- Vault key destruction may render encrypted data inaccessible, but must not be described as guaranteed physical overwrite.
- Provide clear distinction between deleting app-local data and deleting copies already exported or synced elsewhere.

## 6. Backup and sync

- Android backup excludes vault keys, vault database, recordings and sensitive communication content by default.
- No sync is enabled by default.
- Any future sync requires explicit opt-in, encryption, device enrollment, key recovery design, retention disclosures, conflict behavior and revocation.
- Do not sync emergency rules or family contacts without explicit owner configuration and a separately reviewed threat model.
- Restore must not silently weaken encryption or overwrite newer local state.

## 7. Lock-screen and notification privacy

Generic notification text is the default. Message bodies, caller details, transcript excerpts and vault content remain hidden on lock screen unless owner explicitly enables previews. Emergency alert must communicate urgency while minimizing private content.

## 8. Required tests

- Sensitive data is absent from logs, analytics, crash reports and public fixtures.
- Backup inspection confirms excluded categories.
- Export requires owner action and includes only selected categories.
- Deletion and retention jobs are bounded and auditable.
- Revoked permission prevents new collection.
- Recording is unavailable by default and cannot start without the approved consent flow.
- Lock-screen notification previews follow owner setting.
- Remote IROKA receives only task-scoped approved context.

## 9. Release blockers

No recording release before legal and consent approval. No cloud backup/sync before threat model, cryptographic recovery, data processing and revocation review. No IROKA data category before provider retention and processing disclosures are verified.


## 10. Initial-release scope restriction pending owner retention approval

Until the owner approves category-specific retention periods and legal/device evidence, the initial release must not passively archive complete SMS/call bodies, record cellular or VoIP audio, generate/store transcripts, or transmit personal content to remote IROKA. Recording and transcript functionality is disabled and excluded from v1. Remote IROKA and cloud sync/backup remain disabled by default. An explicit owner save/import action may be implemented only for a data category with a defined purpose, deletion path, backup behavior and approved retention rule.

Do not introduce indefinite background collection as a substitute for a retention decision. This restriction does not prevent local reminders or minimal content-free operational metadata required to operate enabled features; such metadata must still have a documented purpose and bounded retention before release.

The owner decision register records the approved initial-release scope and category-specific retention schedule.