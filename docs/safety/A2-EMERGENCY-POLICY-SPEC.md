# A2 — Family Emergency Deterministic Policy Specification

- Document: AKIS-A2-SAFE-002
- Version: 0.1 — deterministic policy baseline
- Status: Proposed; thresholds and timing require owner configuration and device validation

## 1. Authority and invariants

The local policy engine is the sole authority for family-priority transitions. Remote IROKA, local language models and routine availability automation are advisory only.

Hard invariants:
- A configured explicit SOS action or configured trusted-family emergency rule cannot be suppressed by meeting, sleep, driving, DND or auto-reply state.
- AI cannot alter trusted-family membership, confidence rules, deadlines, escalation destinations or emergency state.
- Loss of network or IROKA must not delay local event persistence or alert creation.
- Owner takeover is always available when the app is running and the relevant UI/notification action is delivered.
- Every event reaches a visible terminal state or remains visibly pending; no silent expiry.

## 2. Trigger classes

| Class | Example | Local treatment |
|---|---|---|
| E0 — owner SOS | In-app emergency action | Immediate ALERTING; no AI dependency |
| E1 — explicit configured phrase from trusted contact | Exact owner-configured emergency phrase | Immediate ALERTING; preserve source and match metadata |
| E2 — trusted contact priority call | Incoming call matching owner registry | Priority alert; label identity as number/contact match, not cryptographic proof |
| E3 — ambiguous high-risk signal | Similar phrase, unknown sender or uncertain identity | Candidate alert labelled UNVERIFIED; never represent as verified family identity |
| E4 — AI suggestion only | IROKA predicts possible distress from authorized context | Advisory to owner; cannot independently initiate high-impact external escalation |

The owner configures which phrases and contact tiers activate E1/E2. Amharic phrase sets require native-speaker review and spelling/transliteration testing before release.

## 3. Deterministic evaluation order

1. Validate input channel and whether the platform supplied the event.
2. Normalize only the minimum required fields; preserve original evidence metadata without copying full message content into logs.
3. Check owner SOS and exact configured phrase rules.
4. Match trusted contact using available local identifiers; record identity confidence and source.
5. Apply owner-configured trigger tier.
6. Persist event and transition before attempting notification or external action.
7. Create local alert using permitted Android mechanisms.
8. Evaluate configured escalation deadline and action eligibility.
9. Record each action as pending, attempted, confirmed, failed or blocked.
10. Expose owner takeover and resolution controls.

Routine status rules are evaluated only after family-priority detection and may not override its result.

## 4. Event model and idempotency

Persist at minimum:
- event_id (random unique identifier);
- trigger_class and channel;
- received_at and last_transition_at;
- source reference/tokenized local contact identifier;
- identity_confidence and confidence_reason;
- current_state and terminal_reason;
- policy_version;
- acknowledgement_deadline;
- escalation_step_id and idempotency_key for each external action;
- attempt_count, outcome and platform result metadata.

Avoid persisting full message bodies in the emergency event record. Retention must be owner-configurable and separately reviewed.

Duplicate signals within a configurable coalescing window attach to the active event; they must not reset the original deadline or erase evidence. External actions use stable idempotency keys so process restart does not repeat a confirmed action.

## 5. Timing and retries

Do not hard-code universal deadlines in this baseline. The implementation must define bounded owner-configurable values for:
- notification retry/backoff;
- acknowledgement deadline;
- maximum attempts per escalation step;
- coalescing window;
- event retention.

Defaults must be reviewed for usability and safety before A1/A2 freeze. Retry must stop on confirmed outcome, owner cancellation, permission loss or terminal policy decision. No unbounded retry loop.

## 6. State transition rules

- IDLE -> CANDIDATE: a configured signal is received.
- CANDIDATE -> ALERTING: E0/E1/E2 rule matches, or E3 owner-configured threshold is met.
- ALERTING -> OWNER_ACKNOWLEDGED: owner explicitly acknowledges.
- ALERTING -> ESCALATING: deadline expires and at least one configured step is eligible.
- ESCALATING -> OWNER_ACKNOWLEDGED: owner takes over.
- ESCALATING -> RESOLVED: all configured steps reach terminal outcomes and policy permits closure, or owner resolves.
- Any active state -> RESOLVED: explicit owner resolution with reason.
- Active state -> EXPIRED only by explicit bounded retention/expiry policy; record why and surface expiry to owner.

A notification delivery failure does not erase the event. Persist the failure and expose it on next app launch.

## 7. External escalation guard

Before every call or message:
- verify owner configuration and current permission/role;
- verify target is still in the configured allowlist;
- verify event is active and action has not already succeeded;
- verify approval policy and action expiry;
- execute once using idempotency key;
- inspect actual platform result;
- record confirmed, failed or blocked accurately.

Emergency-services contact is disabled by default and out of scope without a lawful, supported, separately approved integration.

## 8. Android limitation reporting

The app cannot guarantee timely notification if the device is off, app is force-stopped, notification permission/channel is disabled, the OS/OEM blocks delivery, or relevant background execution is restricted. Setup and diagnostics must disclose observed limitations. Do not state that an emergency alert was delivered based solely on successful event creation.

## 9. Required tests

- E0/E1 trigger persists and alerts in airplane mode.
- Meeting, sleep, driving, DND and auto-reply cannot suppress local event creation.
- IROKA false-negative, timeout, malformed response and malicious downgrade proposal have no effect on state.
- E3 is labelled unverified.
- Duplicate event does not reset deadline or duplicate external action.
- Process death/reboot resumes pending state idempotently.
- Permission loss changes action result to blocked.
- Notification failure remains visible and is not described as delivery.
- Owner cancellation and takeover stop pending retries.
- Unknown sender and spoofed-number caveats are visible.


## 10. Normative clarification — local safety versus notification delivery

This section supersedes any wording above that could be read as guaranteeing notification delivery or DND bypass.

The non-suppressible guarantee applies to local signal evaluation, event persistence, state transition and eligibility evaluation. It does not guarantee that Android will display or sound an alert under DND, disabled notification permission/channel, device-off, force-stop, OS/OEM restriction or unavailable background execution.

Track these separately: (1) event persisted, (2) notification submission attempted, (3) platform submission accepted/rejected where observable, (4) owner acknowledgement. Never infer a later state from an earlier one. Record blocked/failed delivery as a delivery outcome without deleting, resolving or silently expiring the event.

E3 remains UNVERIFIED/CANDIDATE unless a deterministic owner-configured rule promotes it. It is visible in the event inbox on next app availability. It cannot trigger external calls/messages by default. Owner acknowledgement, dismissal, resolution and expiry are distinct audited actions. Permission loss blocks only the dependent external action; it does not resolve the event. Restart/reboot must preserve the original deadline and idempotency key.
