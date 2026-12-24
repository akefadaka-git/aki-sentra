# A2 — Android Permission and Role Matrix

- Document: AKIS-A2-PERM-001
- Version: 0.1 — staged permission baseline
- Status: Proposed; API-level and target-device verification pending

## 1. Permission principles

- Ask only when the owner enables a feature that needs the permission or role.
- Explain the feature, data accessed, local/remote handling and consequences before the system prompt.
- Do not request all permissions during first launch.
- A denied or revoked permission disables only dependent functionality; core local notes, local policy and available family-event handling remain usable.
- Re-check roles and permissions when entering a feature and after process recreation. Do not assume a previous grant remains.
- Provide a settings screen showing granted, denied, restricted and not-yet-requested states with a direct route to system settings where available.

## 2. Feature-to-role matrix

| Feature | Android role / permission / access | Request point | Denial or revocation behavior |
|---|---|---|---|
| Basic app, local rules, local contacts entered manually | No sensitive runtime permission | No prompt | Remains available |
| Address-book import/matching | Contacts runtime permission | When owner enables contact import | Manual contacts and non-contact features remain; remove access to provider data |
| Full dialer replacement | Default dialer role; required Telecom integration | Explicit dialer setup flow | Do not claim full dialer control; offer app information and system settings |
| Call screening | Call screening role/service availability for supported API | When owner enables screening | Screening unavailable; no fallback interception |
| SMS/MMS management | Default SMS role and applicable permissions | Explicit messaging setup | Do not read/manage broad SMS provider data; manual drafts remain |
| Calendar availability | Calendar read permission; write only if feature requires it | When owner enables calendar integration | Manual availability and reminders remain; do not infer calendar state |
| Notifications | Notification runtime permission on versions requiring it; channel settings | Before enabling alert-dependent features | Show persistent limitation; never claim alert delivery |
| DND interruption | Notification policy access (special access) | Only when owner configures interruption | Use ordinary notification behavior; explain DND may suppress alert |
| Full-screen emergency alert | Platform policy and special access where applicable | Only after eligibility and owner explanation | Use permitted notification alternative; no guarantee |
| Biometric vault unlock | Secure lock screen and enrolled authenticator; BiometricPrompt | When owner enables vault | Offer configured device-credential fallback or keep vault locked |
| Recording | Microphone permission and legally valid consent; call audio availability is separate | Only in a supported recording flow | Recording unavailable; never attempt hidden capture |
| Speech input/output | Microphone and/or audio permissions as applicable | When owner enables voice feature | Text interface remains available |
| Background reminders | WorkManager / foreground-service policy as applicable | At feature setup; runtime prompt only where required | Show scheduling limitations; no permanent polling workaround |

Exact manifest permissions and API-level requirements must be derived from the selected min/target SDK and official Android documentation during implementation; this matrix is not a substitute for that review.

## 3. Role onboarding sequence

1. First launch: no sensitive role requests. Explain local-first operation.
2. Owner selects a feature (dialer, SMS, screening, calendar, vault, notifications).
3. Show a concise rationale and data-use statement.
4. Launch the relevant Android role or permission flow.
5. Verify the resulting role/permission from system state.
6. Record only minimal permission state metadata, not private content.
7. Provide a feature-specific test and a visible status indicator.

Do not request default dialer and default SMS roles as a bundled condition for using the application.

## 4. Revocation and lifecycle

- Re-check grants before every privileged operation.
- On revocation, cancel pending work that requires the capability and mark it blocked with a precise reason.
- Do not repeatedly prompt after denial. Offer a user-initiated retry from feature settings.
- On role loss, stop presenting the app as the active default handler.
- Remove cached provider data when access is revoked where retention is not otherwise authorized.
- Reconcile state after reboot, app update, package replacement and process death.
- If notification access is unavailable, show the family-alert limitation in setup and diagnostics.

## 5. Required tests

- Fresh install requests no sensitive permissions before feature selection.
- Each role onboarding flow verifies the actual resulting role.
- Denial leaves unrelated features usable.
- Revocation while app is active blocks the next privileged operation.
- Role loss after reboot/update is detected.
- DND and notification settings are reflected accurately.
- Permission state never authorizes IROKA to access a data category.
- No feature reports success when the underlying platform operation is blocked.

## 6. Acceptance gate

A permission-dependent feature is not supported until its manifest, API-level behavior, user-facing rationale, denial path, revocation path and target-device behavior have been verified.


## 7. Normative API-level and delivery clarifications

- Android 13 / API 33 introduced runtime `POST_NOTIFICATIONS` for non-exempt notifications. Permission denial blocks ordinary app notifications; do not treat a foreground service as a way to bypass the notification model.
- Android 14 / API 34 applies restricted eligibility to full-screen intents for apps targeting API 34 or higher. Calling/alarm use cases and user/system eligibility must be verified; check `NotificationManager.canUseFullScreenIntent()`. Do not design family SOS as a presumed full-screen-intent entitlement.
- DND policy access is a separate user-granted special access. It does not establish universal notification delivery or guarantee that an alert will interrupt every mode/OEM implementation.
- Call screening is provided through the user-selected `CallScreeningService`; it is not a general call interception capability. The default dialer role and call-screening role are distinct choices.
- For apps targeting Android 13 / API 33 and above, default dialer qualification includes the required `InCallService` implementation. Revalidate against the selected SDK and official role documentation.

The family emergency invariant is local event processing independent of DND. Alert delivery remains best-effort within explicitly granted platform capabilities and must be reported as attempted/blocked/accepted/acknowledged, never guaranteed.

Official references are recorded in [A2 Owner Decision and Evidence Register](../validation/A2-OWNER-DECISION-AND-EVIDENCE-REGISTER.md).