# Family Emergency Priority — Local State Machine

- Document: AKIS-A2-SAFE-001
- Version: 0.1
- Status: Proposed safety baseline; owner configuration and device validation pending

## 1. Non-negotiable invariant

A configured trusted-family emergency signal must never be silently blocked, delayed by routine automation, or downgraded by remote IROKA. The local policy engine owns the decision. Cloud availability is irrelevant to trigger recognition and local alert creation.

## 2. Inputs

- Incoming call from a locally registered trusted-family number/contact.
- Explicit configured emergency phrase in an eligible message channel.
- Owner-configured in-app SOS action.
- Optional verified in-app identity signal.
- Optional AI-assisted contextual risk suggestion, never the sole authority for urgent escalation.

Caller ID can be spoofed or withheld. A matching number is a useful signal, not cryptographic proof of identity. The app must display identity confidence and source.

## 3. States

- IDLE: no active priority event.
- CANDIDATE: trigger detected; source and confidence being checked.
- ALERTING: local high-priority alert issued through available Android mechanisms.
- OWNER_ACKNOWLEDGED: owner has acknowledged and can take over.
- ESCALATING: execute owner-configured fallback steps.
- RESOLVED: owner or configured resolution condition completed.
- EXPIRED: event closed with an explicit reason; never silently discarded.

## 4. Transition outline

1. IDLE -> CANDIDATE on configured family signal.
2. CANDIDATE -> ALERTING when trusted-contact/explicit-command rule matches.
3. CANDIDATE -> ALERTING also for configured ambiguous high-risk signal, clearly labelled unverified.
4. ALERTING -> OWNER_ACKNOWLEDGED on owner action.
5. ALERTING -> ESCALATING when configured acknowledgement deadline expires and platform permits.
6. ESCALATING -> OWNER_ACKNOWLEDGED when owner takes over.
7. ESCALATING -> RESOLVED only after an action result is confirmed or owner closes the event.
8. Any state -> RESOLVED by owner, with audit reason.
9. Process restart restores active event state from local persistence and re-evaluates pending steps idempotently.

## 5. Local alert behavior

- Use a dedicated high-importance notification channel and appropriate category.
- Full-screen intent only where Android permits and the use case qualifies; do not assume it is always granted.
- DND interruption requires appropriate user-granted policy access and remains subject to OS/OEM rules.
- Provide an obvious call-back/takeover action.
- Avoid exposing message content on lock screen by default.
- If notifications are disabled, show the limitation in setup and status.
- Do not claim an alert is guaranteed while app is force-stopped, device is off, notification permission is denied, or OEM restrictions prevent delivery.

## 6. Escalation policy

Owner-configurable steps may include repeat local alert, call trusted contact, send a pre-approved SMS, or notify another configured contact. Each action requires explicit setup, current permission and a deterministic outcome check. Emergency services are not contacted automatically unless a lawful, supported, explicitly configured integration exists.

- Do not invent dispatch status.
- Track each step as pending, attempted, confirmed, failed or blocked.
- Use idempotency keys to prevent duplicate calls/messages after process restart.
- Never let IROKA rewrite escalation destinations or timing.
- Owner can always stop or take over.

## 7. Amharic and English command examples

Candidate phrases, not frozen vocabulary:
- English: “CALL ME NOW”, “EMERGENCY”, “SEND HELP”, “I'M NOT SAFE”, “MEDICAL HELP”.
- Amharic equivalents must be reviewed with native speakers and tested against spelling, transliteration and speech variation before release.

Text phrase matching should be deterministic and configurable. Voice recognition must account for model uncertainty and should not be the sole trigger for emergency escalation.

## 8. Required tests

- Trigger works in airplane mode.
- Routine DND/meeting/auto-reply policies cannot suppress the event.
- Remote IROKA unavailable or malicious cannot downgrade it.
- Duplicate triggers are coalesced without losing the event.
- Owner takeover is available from the alert.
- Permission denial and notification disablement are surfaced honestly.
- Restart/process death restores pending state without duplicate escalation.
- Spoofed/unknown caller is labelled unverified.
- Each escalation result is accurately recorded.
