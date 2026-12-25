package com.aki.sentra.communications

import android.content.ContentProviderOperation
import android.content.ContentUris
import android.content.Context
import android.provider.ContactsContract
import java.util.UUID

data class ContactRecord(val id: Long, val lookupKey: String, val name: String, val phone: String?, val email: String?, val sentraManaged: Boolean)

interface ContactsRepository {
    fun readAll(): List<ContactRecord>
    fun create(name: String, phone: String, email: String): Long
    fun update(contact: ContactRecord, name: String, phone: String, email: String)
    fun delete(contact: ContactRecord)
}

/** Uses only Android's on-device Contacts Provider; it has no network or cloud adapter. */
class AndroidContactsRepository(context: Context) : ContactsRepository {
    private val resolver = context.applicationContext.contentResolver
    private val marker = "aki-sentra:"

    override fun readAll(): List<ContactRecord> {
        val result = mutableListOf<ContactRecord>()
        val projection = arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.LOOKUP_KEY, ContactsContract.Contacts.DISPLAY_NAME)
        resolver.query(ContactsContract.Contacts.CONTENT_URI, projection, null, null,
            ContactsContract.Contacts.DISPLAY_NAME + " COLLATE NOCASE ASC")?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
            val keyCol = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.LOOKUP_KEY)
            val nameCol = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                result += ContactRecord(
                    id, cursor.getString(keyCol).orEmpty(),
                    cursor.getString(nameCol).orEmpty().ifBlank { "Unnamed contact" },
                    readValue(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, ContactsContract.CommonDataKinds.Phone.CONTACT_ID, id, ContactsContract.CommonDataKinds.Phone.NUMBER),
                    readValue(ContactsContract.CommonDataKinds.Email.CONTENT_URI, ContactsContract.CommonDataKinds.Email.CONTACT_ID, id, ContactsContract.CommonDataKinds.Email.ADDRESS),
                    findManagedRawId(id) != null
                )
            }
        }
        return result
    }

    override fun create(name: String, phone: String, email: String): Long {
        require(name.isNotBlank()) { "A contact name is required." }
        val operations = mutableListOf<ContentProviderOperation>()
        operations += ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
            .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
            .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
            .withValue(ContactsContract.RawContacts.SOURCE_ID, marker + UUID.randomUUID())
            .build()
        appendFields(operations, 0L, name, phone, email, true)
        val rawUri = resolver.applyBatch(ContactsContract.AUTHORITY, operations).firstOrNull()?.uri
            ?: error("Android did not create the contact.")
        val rawId = ContentUris.parseId(rawUri)
        return resolver.query(ContactsContract.RawContacts.CONTENT_URI, arrayOf(ContactsContract.RawContacts.CONTACT_ID),
            ContactsContract.RawContacts._ID + "=?", arrayOf(rawId.toString()), null)?.use {
            if (it.moveToFirst()) it.getLong(0) else null
        } ?: error("The created contact could not be read back.")
    }

    override fun update(contact: ContactRecord, name: String, phone: String, email: String) {
        require(name.isNotBlank()) { "A contact name is required." }
        val rawId = findManagedRawId(contact.id)
        if (rawId == null) {
            // Never mutate an account-owned record. Save an owner-controlled local copy instead.
            create(name, phone, email)
            return
        }
        val types = listOf(
            ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE
        )
        val placeholders = types.joinToString(",") { "?" }
        val operations = mutableListOf<ContentProviderOperation>()
        operations += ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI)
            .withSelection(
                ContactsContract.Data.RAW_CONTACT_ID + "=? AND " + ContactsContract.Data.MIMETYPE + " IN (" + placeholders + ")",
                (listOf(rawId.toString()) + types).toTypedArray()
            ).build()
        appendFields(operations, rawId, name, phone, email, false)
        resolver.applyBatch(ContactsContract.AUTHORITY, operations)
    }

    override fun delete(contact: ContactRecord) {
        val rawId = findManagedRawId(contact.id)
            ?: throw IllegalStateException("This contact is managed by another device account. SENTRA will not delete synced or externally managed records.")
        val deleted = resolver.delete(
            ContactsContract.RawContacts.CONTENT_URI,
            ContactsContract.RawContacts._ID + "=? AND " + ContactsContract.RawContacts.SOURCE_ID + " LIKE ?",
            arrayOf(rawId.toString(), marker + "%")
        )
        check(deleted > 0) { "The local SENTRA contact could not be deleted." }
    }

    private fun appendFields(ops: MutableList<ContentProviderOperation>, rawId: Long, name: String, phone: String, email: String, backRef: Boolean) {
        fun add(mime: String, fill: (ContentProviderOperation.Builder) -> Unit) {
            val builder = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            if (backRef) builder.withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
            else builder.withValue(ContactsContract.Data.RAW_CONTACT_ID, rawId)
            builder.withValue(ContactsContract.Data.MIMETYPE, mime)
            fill(builder)
            ops += builder.build()
        }
        add(ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE) {
            it.withValue(ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME, name.trim())
        }
        if (phone.isNotBlank()) add(ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE) {
            it.withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phone.trim())
            it.withValue(ContactsContract.CommonDataKinds.Phone.TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)
        }
        if (email.isNotBlank()) add(ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE) {
            it.withValue(ContactsContract.CommonDataKinds.Email.ADDRESS, email.trim())
            it.withValue(ContactsContract.CommonDataKinds.Email.TYPE, ContactsContract.CommonDataKinds.Email.TYPE_HOME)
        }
    }

    private fun readValue(uri: android.net.Uri, idColumn: String, id: Long, valueColumn: String): String? =
        resolver.query(uri, arrayOf(valueColumn), idColumn + "=?", arrayOf(id.toString()), null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }

    private fun findManagedRawId(contactId: Long): Long? =
        resolver.query(
            ContactsContract.RawContacts.CONTENT_URI, arrayOf(ContactsContract.RawContacts._ID),
            ContactsContract.RawContacts.CONTACT_ID + "=? AND " + ContactsContract.RawContacts.SOURCE_ID + " LIKE ?",
            arrayOf(contactId.toString(), marker + "%"), null
        )?.use { if (it.moveToFirst()) it.getLong(0) else null }
}
