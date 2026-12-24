# A2 — Key Lifecycle and Vault Cryptographic Design

- Document: AKIS-A2-KEYS-001
- Version: 0.1 — implementation constraints
- Status: Proposed; cryptographic library and supported-device validation pending

## 1. Security objectives

Protect private records at rest; make key use explicit and auditable; separate ordinary application data from vault data; fail closed when key material is unavailable or invalidated. Do not promise recovery where no recovery secret or independent recovery mechanism exists.

## 2. Key hierarchy

Use a vetted Android cryptographic implementation and standard authenticated encryption. Do not implement primitives, key derivation functions or serialization formats.

Proposed hierarchy:
1. Android Keystore non-exportable key-encryption key (KEK), generated per installation/device profile.
2. Random data-encryption key (DEK) for the vault database or vault data domain.
3. DEK stored only as authenticated-encryption ciphertext wrapped by the KEK.
4. Per-record or per-file nonce/IV generated using a cryptographically secure random source; never reuse a nonce with the same key where the selected algorithm requires uniqueness.

Ordinary database data and vault data use separate key domains. Remote IROKA receives neither KEK nor DEK. Keys are never placed in source, resources, DataStore, logs, analytics, backups or crash reports.

## 3. Algorithm and library selection gate

Before implementation, record and review:
- selected maintained library and exact version;
- supported Android API levels, native ABI coverage and reproducible build behavior;
- authenticated-encryption algorithm, nonce size and tag size;
- database encryption format and migration compatibility;
- licensing and redistribution obligations;
- security advisories, maintenance activity and upgrade procedure.

Prefer platform-supported cryptographic APIs and a maintained database-encryption distribution. SQLCipher remains a candidate, not an approved dependency, until this gate passes. Do not invent an algorithm choice in code before review.

## 4. Keystore and authentication behavior

- Generate the KEK in Android Keystore; mark it non-exportable.
- Configure user-authentication requirements deliberately; distinguish device-credential and biometric policies.
- Use BiometricPrompt only as an authentication gate to a Keystore operation, not as a substitute for encryption.
- Detect permanent key invalidation, missing aliases, authentication failures and unavailable secure lock screen.
- Never silently replace a lost KEK with a new key and present old ciphertext as recoverable.
- Do not make biometric enrollment changes destroy data without a documented warning and recovery path.

## 5. Recovery model

Initial release default: no cloud recovery and no automatic backup of vault ciphertext or keys.

If recovery is later enabled, it must be an explicit opt-in design with:
- a user-generated recovery secret or equivalent independent factor;
- a memory-safe derivation function with reviewed parameters and unique salt;
- authenticated wrapping of a separate recovery key;
- clear warning that loss of both device key and recovery material makes data unrecoverable;
- tested restore on a clean device without transmitting plaintext to a service.

No recovery secret is transmitted to IROKA or stored in the same location as the wrapped vault key. Recovery is out of scope until separately approved.

## 6. Rotation and migration

- Support versioned key metadata and versioned ciphertext envelopes.
- Rotate by creating a new key version, rewrapping or re-encrypting data in bounded transactions, verifying integrity, then retiring the old key.
- Keep rollback-safe migration state until integrity verification succeeds.
- Interrupted migration must resume or safely restore the prior readable state; never delete the only valid key before verification.
- Database schema migration and cryptographic key rotation are separate operations with separate audit events.

## 7. Locking and memory handling

- Lock the vault on configured timeout, app backgrounding where required, owner action and device lock.
- Clear in-memory references to plaintext and key material as soon as practical; acknowledge managed-runtime limitations.
- Do not log decrypted values, key bytes, authentication tokens or cryptographic exceptions containing sensitive context.
- Generic lock-screen notifications by default.

## 8. Required tests

1. New install creates unique key material.
2. Wrong authentication cannot unlock the vault.
3. Key alias missing or invalidated fails closed with actionable recovery status.
4. Ciphertext tampering is detected.
5. Nonce/IV generation does not reuse values in test samples.
6. Process death during migration leaves data recoverable.
7. Rotation preserves record integrity and rejects old-key writes after completion.
8. Backup excludes vault keys and vault plaintext/ciphertext by default.
9. Recovery remains unavailable unless a separately approved recovery feature is enabled.
10. Logs and crash metadata contain no secrets or plaintext.

## 9. Release blockers

No vault release until algorithm/library selection, key invalidation behavior, migration/rotation tests, backup exclusion and owner-facing recovery UX are reviewed and pass on supported devices.


## 10. Normative Keystore invalidation clarification

Biometric enrollment and secure-lock-screen changes can irreversibly invalidate authentication-bound Android Keystore keys depending on API level and the selected authentication configuration. The implementation must choose and document whether the wrapping key requires per-use authentication, a time-bounded authentication window, biometric-only authentication, or device-credential eligibility. These choices have different security and invalidation semantics; they are not interchangeable.

Do not promise that biometric enrollment changes will preserve access. Before enabling the vault, show the owner the consequences of biometric/lock-screen changes and the exact recovery limitation. If a key is permanently invalidated and no independently approved recovery material exists, fail closed and clearly report that the protected data is unrecoverable. Do not silently create a replacement key and imply it decrypts prior data.

Official API behavior must be verified against the selected min/target SDK. The owner decision register records that the cryptographic library and vault release remain gated.
