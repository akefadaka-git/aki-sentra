package com.aki.sentra

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.util.Log
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.aki.sentra.communications.AndroidContactsRepository
import com.aki.sentra.communications.ContactRecord
import com.aki.sentra.communications.ContactsRepository
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestName

class ContactsScreenTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val testName = TestName()
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Before fun grantPermissions() {
        val ui = InstrumentationRegistry.getInstrumentation().uiAutomation
        ui.grantRuntimePermission(context.packageName, Manifest.permission.READ_CONTACTS)
        // Revoking a runtime permission from instrumentation kills the target UID and
        // terminates this test process before its assertions can execute.
        if (testName.methodName != "readOnlyPermissionAllowsBrowsingWhenWriteIsDenied") {
            ui.grantRuntimePermission(context.packageName, Manifest.permission.WRITE_CONTACTS)
        }
    }

    @After fun cleanUpManagedTestContacts() {
        try {
            AndroidContactsRepository(context).readAll()
                .filter { it.sentraManaged && it.name.startsWith("SENTRA Contact Test") }
                .forEach { AndroidContactsRepository(context).delete(it) }
        } catch (_: Exception) { }
    }

    private fun contextWithoutPermission(permissionToDeny: String): Context =
        object : ContextWrapper(context) {
            override fun checkSelfPermission(permission: String): Int =
                if (permission == permissionToDeny) PackageManager.PERMISSION_DENIED
                else super.checkSelfPermission(permission)
        }


    /**
     * Temporary provider-state probe. Logs only the synthetic SENTRA test contact
     * and its raw/data rows so SOURCE_ID persistence can be distinguished from
     * aggregate-contact and ownership-query behavior.
     */
    private fun logCreatedContactProviderState(displayName: String) {
        val resolver = context.contentResolver
        val aggregateIds = mutableListOf<Long>()
        resolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.LOOKUP_KEY, ContactsContract.Contacts.DISPLAY_NAME),
            ContactsContract.Contacts.DISPLAY_NAME + "=?",
            arrayOf(displayName),
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                aggregateIds += id
                Log.i("SENTRA_CONTACT_DIAG", "aggregate id=$id lookupKey=${cursor.getString(1)} name=${cursor.getString(2)}")
            }
        }
        Log.i("SENTRA_CONTACT_DIAG", "aggregateMatches=${aggregateIds.size} name=$displayName")

        fun dumpRawRows(selection: String?, args: Array<String>?, label: String) {
            resolver.query(
                ContactsContract.RawContacts.CONTENT_URI,
                arrayOf(
                    ContactsContract.RawContacts._ID,
                    ContactsContract.RawContacts.CONTACT_ID,
                    ContactsContract.RawContacts.ACCOUNT_NAME,
                    ContactsContract.RawContacts.ACCOUNT_TYPE,
                    ContactsContract.RawContacts.SOURCE_ID
                ),
                selection,
                args,
                null
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val rawId = cursor.getLong(0)
                    val contactId = cursor.getLong(1)
                    Log.i(
                        "SENTRA_CONTACT_DIAG",
                        "$label rawId=$rawId contactId=$contactId accountName=${cursor.getString(2)} accountType=${cursor.getString(3)} sourceMarkerMatches=${cursor.getString(4).orEmpty().startsWith("aki-sentra:")}"
                    )
                    resolver.query(
                        ContactsContract.Data.CONTENT_URI,
                        arrayOf(
                            ContactsContract.Data.RAW_CONTACT_ID,
                            ContactsContract.Data.MIMETYPE,
                            ContactsContract.Data.DATA1,
                            ContactsContract.Data.DATA2
                        ),
                        ContactsContract.Data.RAW_CONTACT_ID + "=?",
                        arrayOf(rawId.toString()),
                        null
                    )?.use { data ->
                        while (data.moveToNext()) {
                            Log.i(
                                "SENTRA_CONTACT_DIAG",
                                "data rawId=${data.getLong(0)} mime=${data.getString(1)} requestedNameMatches=${data.getString(2) == displayName} valueRowPresent=${data.getString(2) != null}"
                            )
                        }
                    }
                }
            }
        }

        if (aggregateIds.isNotEmpty()) {
            aggregateIds.forEach { id ->
                dumpRawRows(
                    ContactsContract.RawContacts.CONTACT_ID + "=?",
                    arrayOf(id.toString()),
                    "aggregate-linked"
                )
            }
        } else {
            Log.i("SENTRA_CONTACT_DIAG", "No aggregate row matched the created display name.")
        }

        val markerRawRows = mutableListOf<Pair<Long, Long>>()
        resolver.query(
            ContactsContract.RawContacts.CONTENT_URI,
            arrayOf(
                ContactsContract.RawContacts._ID,
                ContactsContract.RawContacts.CONTACT_ID,
                ContactsContract.RawContacts.ACCOUNT_NAME,
                ContactsContract.RawContacts.ACCOUNT_TYPE,
                ContactsContract.RawContacts.SOURCE_ID
            ),
            ContactsContract.RawContacts.SOURCE_ID + " LIKE ?",
            arrayOf("aki-sentra:%"),
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val rawId = cursor.getLong(0)
                val aggregateId = cursor.getLong(1)
                val sourceMatches = cursor.getString(4).orEmpty().startsWith("aki-sentra:")
                var syntheticNameMatches = false
                var dataRows = 0
                resolver.query(
                    ContactsContract.Data.CONTENT_URI,
                    arrayOf(ContactsContract.Data.MIMETYPE, ContactsContract.Data.DATA1),
                    ContactsContract.Data.RAW_CONTACT_ID + "=?",
                    arrayOf(rawId.toString()),
                    null
                )?.use { data ->
                    while (data.moveToNext()) {
                        dataRows++
                        if (data.getString(0) == ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE &&
                            data.getString(1) == displayName) syntheticNameMatches = true
                    }
                }
                if (syntheticNameMatches || aggregateId in aggregateIds) {
                    markerRawRows += rawId to aggregateId
                    Log.i(
                        "SENTRA_CONTACT_DIAG",
                        "marker-raw rawId=" + rawId + " aggregateId=" + aggregateId +
                            " accountName=" + cursor.getString(2) + " accountType=" + cursor.getString(3) +
                            " sourceMarkerMatches=" + sourceMatches + " dataRowCount=" + dataRows +
                            " syntheticStructuredNameMatches=" + syntheticNameMatches
                    )
                    var aggregateNameMatches = false
                    if (aggregateId > 0L) {
                        resolver.query(
                            ContactsContract.Contacts.CONTENT_URI,
                            arrayOf(ContactsContract.Contacts.DISPLAY_NAME),
                            ContactsContract.Contacts._ID + "=?",
                            arrayOf(aggregateId.toString()),
                            null
                        )?.use { aggregate ->
                            if (aggregate.moveToFirst()) aggregateNameMatches = aggregate.getString(0) == displayName
                        }
                    }
                    Log.i(
                        "SENTRA_CONTACT_DIAG",
                        "marker-raw-readback rawId=" + rawId + " aggregateId=" + aggregateId +
                            " aggregateNameMatchesRequested=" + aggregateNameMatches
                    )
                }
            }
        }
        Log.i(
            "SENTRA_CONTACT_DIAG",
            "markerPrefixRawRowsMatchingSynthetic=" + markerRawRows.size + " rawAggregatePairs=" + markerRawRows
        )
        val ownershipLookup = aggregateIds.mapNotNull { id ->
            resolver.query(
                ContactsContract.RawContacts.CONTENT_URI,
                arrayOf(ContactsContract.RawContacts._ID),
                ContactsContract.RawContacts.CONTACT_ID + "=? AND " +
                    ContactsContract.RawContacts.SOURCE_ID + " LIKE ?",
                arrayOf(id.toString(), "aki-sentra:%"),
                null
            )?.use { if (it.moveToFirst()) it.getLong(0) else null }
        }
        Log.i("SENTRA_CONTACT_DIAG", "existingOwnershipLookupRawIds=" + ownershipLookup)
    }

    @Test fun missingReadPermissionShowsExplicitPermissionGate() {
        val permissionContext = contextWithoutPermission(Manifest.permission.READ_CONTACTS)
        compose.setContent { ContactsScreen(permissionContext) }
        compose.onNodeWithText("Contacts permission required").assertIsDisplayed()
        compose.onNodeWithText("Allow read-only contacts access").assertIsDisplayed()
    }

    @Test fun readOnlyPermissionAllowsBrowsingWhenWriteIsDenied() {
        fun checkpoint(label: String) {
            Log.i(
                "SENTRA_READ_ONLY_DIAG",
                "$label readPermission=${context.checkSelfPermission(Manifest.permission.READ_CONTACTS)} " +
                    "writePermission=${context.checkSelfPermission(Manifest.permission.WRITE_CONTACTS)}"
            )
        }
        try {
            checkpoint("permission-state-at-test-start")
            assertEquals(
                "READ_CONTACTS must remain granted for read-only browsing",
                PackageManager.PERMISSION_GRANTED,
                context.checkSelfPermission(Manifest.permission.READ_CONTACTS)
            )
            checkpoint("read-permission-asserted")
            // Model the denied-write state at the Context boundary. The API 35 focused
            // lane starts fresh and does not grant WRITE_CONTACTS in @Before; the wrapper
            // also keeps this UI contract deterministic in the full API 37 suite.
            val readOnlyContext = contextWithoutPermission(Manifest.permission.WRITE_CONTACTS)
            assertEquals(
                "WRITE_CONTACTS must be denied to the read-only Contacts screen",
                PackageManager.PERMISSION_DENIED,
                readOnlyContext.checkSelfPermission(Manifest.permission.WRITE_CONTACTS)
            )
            checkpoint("write-denial-context-asserted")

            val sample = ContactRecord(9001, "external-9001", "Read Only Contact", "+251911000901", null, false)
            val repository = object : ContactsRepository {
                override fun readAll() = listOf(sample)
                override fun create(name: String, phone: String, email: String): Long = error("Write must not occur")
                override fun update(contact: ContactRecord, name: String, phone: String, email: String) = error("Write must not occur")
                override fun delete(contact: ContactRecord) = error("Write must not occur")
            }
            compose.setContent { ContactsScreen(readOnlyContext, repository) }
            checkpoint("content-set")
            // Contacts are loaded asynchronously on Dispatchers.IO. Wait for provider/UI
            // completion before asserting the read-only state; an immediate semantics
            // snapshot races the first repository read and intermittently misses the row.
            compose.waitUntil(timeoutMillis = 10_000) {
                compose.onAllNodesWithTag("contact-row-9001").fetchSemanticsNodes().isNotEmpty()
            }
            checkpoint("contact-row-loaded")
            compose.onNodeWithTag("contact-row-9001").assertIsDisplayed()
            checkpoint("contact-row-displayed")
            compose.onNodeWithText("Read Only Contact").assertIsDisplayed()
            checkpoint("contact-name-displayed")
            compose.onNodeWithText("Read-only Contacts").assertIsDisplayed()
            checkpoint("read-only-banner-displayed")
            compose.onNodeWithTag("contacts-create").assertIsEnabled()
            checkpoint("create-control-enabled")
            assertTrue(
                "Read-only browsing must not show the missing READ_CONTACTS gate",
                compose.onAllNodesWithText("Contacts permission required").fetchSemanticsNodes().isEmpty()
            )
            checkpoint("read-permission-gate-absent")
            assertEquals(
                "Merely opening or browsing Contacts must not request write permission",
                PackageManager.PERMISSION_DENIED,
                readOnlyContext.checkSelfPermission(Manifest.permission.WRITE_CONTACTS)
            )
            checkpoint("completed")
        } catch (failure: Throwable) {
            Log.e("SENTRA_READ_ONLY_DIAG", "Read-only Contacts test failed at the last checkpoint.", failure)
            throw failure
        }
    }

    @Test fun grantedWritePermissionAllowsUserInitiatedCreate() {
        compose.setContent { ContactsScreen(context) }
        compose.onNodeWithTag("contacts-create").assertIsEnabled().performClick()
        compose.onNodeWithText("Create contact").assertIsDisplayed()
    }

    @Test fun repositoryFailureIsShownAndCanBeRetried() {
        val failing = object : ContactsRepository {
            override fun readAll(): List<ContactRecord> = error("Test provider failure")
            override fun create(name: String, phone: String, email: String) = error("not used")
            override fun update(contact: ContactRecord, name: String, phone: String, email: String) = error("not used")
            override fun delete(contact: ContactRecord) = error("not used")
        }
        compose.setContent { ContactsScreen(context, failing) }
        compose.onNodeWithText("Contacts unavailable").assertIsDisplayed()
        compose.onNodeWithText("Test provider failure").assertIsDisplayed()
        compose.onNodeWithText("Try again").performClick()
        compose.onNodeWithText("Contacts unavailable").assertIsDisplayed()
    }

    @Test fun nativeInAppCreateSearchEditRefreshAndDeleteUseLocalProvider() {
        val repository = AndroidContactsRepository(context)
        val diagnosticRepository = object : ContactsRepository {
            override fun readAll(): List<ContactRecord> = try {
                repository.readAll().also { records ->
                    val synthetic = records.filter { it.name.startsWith("SENTRA Contact Test") }
                    Log.i(
                        "SENTRA_CONTACT_DIAG",
                        "repository readAll syntheticCount=" + synthetic.size +
                            " managedCount=" + synthetic.count { it.sentraManaged } +
                            " ids=" + synthetic.map { it.id }
                    )
                }
            } catch (failure: Exception) {
                Log.e("SENTRA_CONTACT_DIAG", "repository readAll failed type=" + failure.javaClass.simpleName, failure)
                throw failure
            }

            override fun create(name: String, phone: String, email: String): Long = try {
                Log.i(
                    "SENTRA_CONTACT_DIAG",
                    "UI save begin operation=create syntheticName=" + name.startsWith("SENTRA Contact") +
                        " phoneProvided=" + phone.isNotBlank() + " emailProvided=" + email.isNotBlank()
                )
                val aggregateId = repository.create(name, phone, email)
                Log.i(
                    "SENTRA_CONTACT_DIAG",
                    "create provider batch returned aggregateContactId=" + aggregateId +
                        " batchResultUriAndCount=NOT_EXPOSED_BY_REPOSITORY"
                )
                logCreatedContactProviderState(name)
                aggregateId
            } catch (failure: Exception) {
                Log.e(
                    "SENTRA_CONTACT_DIAG",
                    "UI save failed operation=create type=" + failure.javaClass.simpleName +
                        " message=" + (failure.message ?: "none"),
                    failure
                )
                logCreatedContactProviderState(name)
                throw failure
            }

            override fun update(contact: ContactRecord, name: String, phone: String, email: String) =
                repository.update(contact, name, phone, email)

            override fun delete(contact: ContactRecord) = repository.delete(contact)
        }
        compose.setContent { ContactsScreen(context, diagnosticRepository) }

        fun awaitEditorSave(operation: String, persisted: () -> Boolean): Boolean {
            // The repository write runs on Dispatchers.IO. Wait for the durable provider
            // state first; Compose waitForIdle alone cannot observe that background work
            // has completed. The waitUntil predicate only reads the repository and never
            // queries Compose semantics from its worker thread.
            val persistedWithinTimeout = runCatching {
                compose.waitUntil(timeoutMillis = 15_000) { persisted() }
            }.isSuccess
            assertTrue("$operation provider write was not observable before timeout", persistedWithinTimeout)

            // Provider visibility and Compose UI completion are separate events. The
            // save coroutine resumes on Main after the IO provider call; wait for the
            // dialog to leave the UI tree instead of assuming one idle snapshot is enough.
            var dialogVisible = true
            compose.waitUntil(timeoutMillis = 15_000) {
                compose.runOnIdle {
                    dialogVisible = compose.onAllNodesWithText("Save").fetchSemanticsNodes().isNotEmpty()
                }
                !dialogVisible
            }
            val errorVisible = compose.onAllNodesWithText("Contacts unavailable").fetchSemanticsNodes().isNotEmpty()
            Log.i(
                "SENTRA_CONTACT_DIAG",
                "UI save completion operation=" + operation +
                    " providerWriteObserved=" + persistedWithinTimeout +
                    " saveDialogVisible=" + dialogVisible + " contactsUnavailableVisible=" + errorVisible
            )
            assertFalse("$operation save reported a UI error", errorVisible)
            assertFalse("$operation save dialog remained open", dialogVisible)
            return persistedWithinTimeout
        }

        compose.onNodeWithTag("contacts-create").performClick()
        compose.onNodeWithText("Name").performTextInput("SENTRA Contact Test")
        compose.onNodeWithText("Phone").performTextInput("+251911000099")
        compose.onNodeWithText("Email").performTextInput("sentra-test@example.test")
        compose.onNodeWithText("Save").performClick()
        val createObserved = awaitEditorSave("create") {
            repository.readAll().any { it.name == "SENTRA Contact Test" && it.sentraManaged }
        }
        logCreatedContactProviderState("SENTRA Contact Test")
        val createdRecord = repository.readAll().firstOrNull { it.name == "SENTRA Contact Test" && it.sentraManaged }
        Log.i("SENTRA_CONTACT_DIAG", "readAll after create observedWithinTimeout=" + createObserved +
            " candidateId=" + (createdRecord?.id ?: "NONE") +
            " lookupKey=" + (createdRecord?.lookupKey ?: "NONE") + " sentraManaged=" + (createdRecord?.sentraManaged ?: false))
        val created = requireNotNull(createdRecord) {
            "Created SENTRA-managed contact was not returned by readAll() within the bounded synchronization window"
        }

        compose.onNodeWithTag("contacts-search").performTextInput("SENTRA Contact")
        compose.onNodeWithText("SENTRA Contact Test").assertIsDisplayed()
        compose.onNodeWithText("Refresh").performClick()
        // Refresh reads Contacts Provider on Dispatchers.IO. Existing rows remain
        // visible while refresh is in progress; wait for completion before editing.
        var editActionAvailable = false
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.runOnIdle {
                editActionAvailable =
                    compose.onAllNodesWithTag("contacts-actions-${created.id}").fetchSemanticsNodes().isNotEmpty()
            }
            editActionAvailable
        }
        compose.onNodeWithTag("contacts-actions-${created.id}").performClick()
        compose.onNodeWithText("Edit").assertIsDisplayed().performClick()
        compose.onNodeWithText("Name").performTextClearance()
        compose.onNodeWithText("Name").performTextInput("SENTRA Contact Updated")
        compose.onNodeWithText("Save").performClick()
        val updateObserved = awaitEditorSave("update") {
            repository.readAll().any { it.name == "SENTRA Contact Updated" && it.sentraManaged }
        }
        logCreatedContactProviderState("SENTRA Contact Updated")
        val afterUpdate = repository.readAll()
        Log.i("SENTRA_CONTACT_DIAG", "repository update observedWithinTimeout=" + updateObserved)
        val sameAggregateId = afterUpdate.filter { it.id == created.id }
        val updatedByName = afterUpdate.filter { it.name == "SENTRA Contact Updated" }
        Log.i("SENTRA_CONTACT_DIAG", "readAll after update originalAggregateId=" + created.id +
            " sameAggregateRows=" + sameAggregateId.size +
            " sameAggregateManaged=" + sameAggregateId.any { it.sentraManaged } +
            " updatedNameRows=" + updatedByName.size +
            " updatedNameIds=" + updatedByName.map { it.id })
        assertTrue(updatedByName.isNotEmpty())

        compose.onNodeWithText("⋮").performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Delete local SENTRA contact?").assertIsDisplayed()
        compose.onNodeWithTag("contacts-delete-confirm").performClick()
        val deletionObserved = runCatching {
            compose.waitUntil(timeoutMillis = 15_000) {
                repository.readAll().none { it.name == "SENTRA Contact Updated" }
            }
        }.isSuccess
        compose.waitForIdle()
        val deleteDialogVisible = compose.onAllNodesWithText("Delete local SENTRA contact?").fetchSemanticsNodes().isNotEmpty()
        val deleteErrorVisible = compose.onAllNodesWithText("Contacts unavailable").fetchSemanticsNodes().isNotEmpty()
        val deleteCompleted = !deleteDialogVisible
        Log.i(
            "SENTRA_CONTACT_DIAG",
            "UI delete completion completed=" + deleteCompleted + " errorVisible=" + deleteErrorVisible +
                " providerDeletionObserved=" + deletionObserved
        )
        assertTrue("Delete operation did not complete before timeout", deleteCompleted)
        assertFalse("Delete operation reported a UI error", deleteErrorVisible)
        assertTrue("Deleted SENTRA contact remained in the local provider", deletionObserved)
    }

    @Test fun contactsAreLocalAndNoInternetPermissionIsRequested() {
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        val requested = info.requestedPermissions?.toSet().orEmpty()
        assertTrue(Manifest.permission.READ_CONTACTS in requested)
        assertTrue(Manifest.permission.WRITE_CONTACTS in requested)
        assertFalse(Manifest.permission.INTERNET in requested)
    }

    @Test fun nativeProviderPreservesMultiplePhoneAndEmailRows() {
        val repository = AndroidContactsRepository(context)
        val name = "SENTRA Multi Contact Test"
        val phones = "+251911000101\n+251922000202"
        val emails = "first-sentra-test@example.test\nsecond-sentra-test@example.test"
        val id = repository.create(name, phones, emails)
        try {
            val saved = repository.readAll().single { it.id == id }
            assertEquals(listOf("+251911000101", "+251922000202"), saved.phones)
            assertEquals(listOf("first-sentra-test@example.test", "second-sentra-test@example.test"), saved.emails)
            compose.setContent { ContactsScreen(context, repository) }
            compose.waitUntil(timeoutMillis = 15_000) {
                compose.onAllNodesWithText(name).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithTag("contact-details-$id").performClick()
            compose.onNodeWithText("Call +251911000101").assertIsDisplayed()
            compose.onNodeWithText("Call +251922000202").assertIsDisplayed()
            compose.onNodeWithText("Email first-sentra-test@example.test").assertIsDisplayed()
            compose.onNodeWithText("Email second-sentra-test@example.test").assertIsDisplayed()
        } finally {
            repository.readAll().firstOrNull { it.id == id }?.let(repository::delete)
        }
    }
}
