# SENTRA Messages Composer — A3 scope

## Behavior
- The Messages workspace provides an owner-directed SMS draft composer.
- Recipient and body are held only in transient Compose state (remember); they are not saved to preferences, a database, logs, analytics, or backups.
- Continuing launches an external handler with Intent.ACTION_SENDTO, an smsto: URI, and the sms_body extra.
- The owner reviews and sends from the external messaging app. SENTRA does not claim delivery or receive a delivery receipt.

## Explicit exclusions
- No SMS/MMS permissions, provider queries, receivers, services, default-SMS role request, background work, message synchronization, or content archive.
- No network permission, remote IROKA transfer, cloud sync, or cloud backup.
- No SDK, target SDK, app identity, release, merge, or deployment changes.

## Acceptance checks
- Valid phone number and nonblank body open only an SMS-capable external handler.
- Invalid recipient does not launch an intent.
- Missing external handler is surfaced without claiming a send.
- Manifest remains free of SMS permissions and the default-SMS role remains unrequested.
