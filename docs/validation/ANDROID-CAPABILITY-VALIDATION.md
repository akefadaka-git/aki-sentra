# Android Capability Validation Plan

- Document: AKIS-A2-ANDROID-001
- Version: 0.1
- Status: Planned; no device tests executed

## 1. Purpose

Validate the platform capabilities required by AKI SENTRA on supported Android versions and OEM builds. API documentation alone is not proof of behavior on the target handset.

## 2. Capability matrix

| Capability | Platform path | Preconditions | Validation status |
|---|---|---|---|
| Dialer UI and call control | RoleManager, InCallService, Telecom | User grants default dialer role | Not tested |
| Call screening | CallScreeningService / applicable role | User selects screening app; API-level constraints | Not tested |
| SMS/MMS handling | Default SMS role and SMS Provider | User selects default SMS app | Not tested |
| Contacts | Contacts Provider | Runtime permission | Not tested |
| Calendar | Calendar Provider | Runtime permission | Not tested |
| High-priority notifications | Notification channels and runtime permission | User permission and channel settings | Not tested |
| Full-screen alert | Notification full-screen intent | OS policy, special access and qualifying use case | Not tested |
| DND interruption | Notification policy access | Explicit user-granted access; OEM-dependent | Not tested |
| Biometric vault unlock | BiometricPrompt + Keystore | Secure lock screen and enrolled authenticator | Not tested |
| Encrypted local DB | Room + selected encryption implementation | Build, migration and recovery verification | Not tested |
| Cellular call recording | OEM/carrier/device-specific | Legal consent and supported audio path | Not guaranteed |
| Cellular voice response injection | Carrier/OEM-specific | Not generally available to ordinary third-party apps | Not guaranteed |
| VoIP call audio/recording | App-owned VoIP stack | User consent and lawful implementation | Future scope |

## 3. Target-device test protocol

Before declaring support, record:
- exact manufacturer and model;
- Android version, API level and security patch;
- build fingerprint and OEM software version;
- battery optimization state;
- notification permission/channel settings;
- DND and full-screen intent settings;
- default dialer/SMS role grant state;
- call screening availability;
- microphone/audio route behavior.

Test incoming/outgoing calls, SMS/MMS delivery, role revocation, app process death, reboot, airplane mode, DND, battery saver, locked screen and denied permissions. Capture reproducible evidence without storing personal call/message content.

## 4. Safety acceptance criteria

- Family event creates a local state record without internet.
- App reports notification limitations during onboarding and in diagnostics.
- No test claims guaranteed delivery when OS settings or process restrictions prevent it.
- Routine automation cannot suppress family priority.
- Failed call/SMS escalation is reported as failed or blocked, not successful.
- No cellular call recording or voice-injection promise is made absent device-specific evidence.

## 5. Current validation result

No Android build, emulator run or physical-device test has been performed for this repository. Device metadata previously available suggests a Samsung SM-A165F, but exact Android build and actual capability behavior must be confirmed before relying on it.
