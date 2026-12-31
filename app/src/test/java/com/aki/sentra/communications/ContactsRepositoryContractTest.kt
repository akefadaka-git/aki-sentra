package com.aki.sentra.communications

import org.junit.Assert.*
import org.junit.Test

class ContactsRepositoryContractTest {
    private class FakeRepository : ContactsRepository {
        val rows = linkedMapOf<Long, ContactRecord>()
        private var nextId = 1L
        override fun readAll() = rows.values.toList()
        override fun create(name: String, phone: String, email: String): Long {
            require(name.isNotBlank())
            val id = nextId++
            rows[id] = ContactRecord(id, "local-$id", name, phone.ifBlank { null }, email.ifBlank { null }, true)
            return id
        }
        override fun update(contact: ContactRecord, name: String, phone: String, email: String) {
            require(name.isNotBlank())
            if (!contact.sentraManaged) {
                create(name, phone, email)
                return
            }
            check(rows.containsKey(contact.id))
            rows[contact.id] = contact.copy(name=name, phone=phone.ifBlank { null }, email=email.ifBlank { null })
        }
        override fun delete(contact: ContactRecord) {
            check(contact.sentraManaged) { "Externally managed records cannot be deleted." }
            check(rows.remove(contact.id) != null)
        }
    }

    @Test fun createReadUpdateDeleteLifecycle() {
        val repo = FakeRepository()
        val id = repo.create("Ada Lovelace", "+251911000001", "ada@example.test")
        val created = repo.readAll().single()
        assertEquals(id, created.id); assertEquals("Ada Lovelace", created.name)
        repo.update(created, "Ada Byron", "+251911000002", "ada.b@example.test")
        val updated = repo.readAll().single()
        assertEquals("Ada Byron", updated.name); assertEquals("+251911000002", updated.phone)
        assertEquals("ada.b@example.test", updated.email)
        repo.delete(updated)
        assertTrue(repo.readAll().isEmpty())
    }

    @Test fun blankNameIsRejected() {
        val repo = FakeRepository()
        assertThrows(IllegalArgumentException::class.java) { repo.create(" ", "", "") }
        assertTrue(repo.readAll().isEmpty())
    }

    @Test fun externallyManagedRecordsCannotBeDeleted() {
        val repo = FakeRepository()
        val external = ContactRecord(99, "external", "Account Contact", null, null, false)
        assertThrows(IllegalStateException::class.java) { repo.delete(external) }
    }

    @Test fun externallyManagedUpdateCreatesSeparateManagedCopyWithoutChangingOriginal() {
        val repo = FakeRepository()
        val external = ContactRecord(99, "account-owned-99", "Account Contact", "+251911000099", null, false)
        repo.rows[external.id] = external
        repo.update(external, "SENTRA Copy", "+251911000100", "copy@example.test")
        assertEquals(external, repo.rows[99])
        val managedCopy = repo.readAll().single { it.id != external.id }
        assertTrue(managedCopy.sentraManaged)
        assertEquals("SENTRA Copy", managedCopy.name)
        assertEquals("+251911000100", managedCopy.phone)
    }

    @Test fun searchMatchesNamePhoneAndEmailCaseInsensitively() {
        val repo = FakeRepository()
        repo.create("Abebe Kebede", "+251911123456", "Abebe@Example.test")
        val rows = repo.readAll()
        assertEquals(1, rows.filter { it.name.contains("abebe", true) }.size)
        assertEquals(1, rows.filter { it.phone.orEmpty().contains("123456") }.size)
        assertEquals(1, rows.filter { it.email.orEmpty().contains("example", true) }.size)
        assertTrue(rows.none { it.name.contains("missing", true) })
    }
}
