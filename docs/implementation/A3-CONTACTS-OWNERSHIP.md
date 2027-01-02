# SENTRA Contacts ownership and privacy — A3.8

## Data boundary
- Contacts are accessed through Android's on-device Contacts Provider.
- SENTRA does not upload, synchronize, archive, or send the address book to a remote service.
- The production Contacts repository does not write contact identifiers, lookup keys, names, phone numbers, email addresses, raw-contact metadata, or provider rows to Logcat.

## Ownership rules
- SENTRA-created raw contacts carry the app-owned `aki-sentra:` source marker.
- Updates and deletes are restricted to SENTRA-marked raw contacts.
- If an aggregate contact is owned by another device account and has no SENTRA-managed raw contact, editing creates a separate SENTRA-managed local copy. It does not modify the original synced/account-owned record.
- Delete is unavailable for externally managed contacts; only SENTRA-managed records can be deleted.

## Owner-facing permission copy
- The Contacts permission center describes the implemented on-device Contacts workspace rather than a future matching/import feature.
- Contacts access remains optional and is requested only after an explicit owner action.
- The Contacts editor explains the separate-copy behavior before saving an edit to an externally managed contact.

## Diagnostics and testing
- Production repository code contains no contact-identity diagnostic logging and does not select diagnostic behavior based on contact-name content.
- Instrumentation diagnostics, where used, remain inside Android test sources and operate on synthetic test contacts only.
- The acceptance suite must continue to cover local create, search, edit, refresh, delete, permission gating, and ownership-safe fallback behavior.
