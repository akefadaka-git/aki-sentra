package com.aki.sentra

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

class ContactsScreenTest {
    @get:Rule val compose = createComposeRule()
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Before fun grantPermissions() {
        val ui = InstrumentationRegistry.getInstrumentation().uiAutomation
        ui.grantRuntimePermission(context.packageName, Manifest.permission.READ_CONTACTS)
        ui.grantRuntimePermission(context.packageName, Manifest.permission.WRITE_CONTACTS)
    }

    @After fun revokePermissions() {
        try {
            AndroidContactsRepository(context).readAll()
                .filter { it.sentraManaged && it.name.startsWith("SENTRA Contact Test") }
                .forEach { AndroidContactsRepository(context).delete(it) }
        } catch (_: Exception) { }
        val ui = InstrumentationRegistry.getInstrumentation().uiAutomation
        ui.revokeRuntimePermission(context.packageName, Manifest.permission.READ_CONTACTS)
        ui.revokeRuntimePermission(context.packageName, Manifest.permission.WRITE_CONTACTS)
    }

    @Test fun missingReadPermissionShowsExplicitPermissionGate() {
        InstrumentationRegistry.getInstrumentation().uiAutomation.revokeRuntimePermission(context.packageName, Manifest.permission.READ_CONTACTS)
        compose.setContent { ContactsScreen(context) }
        compose.onNodeWithText("Contacts permission required").assertIsDisplayed()
        compose.onNodeWithText("Allow contacts access").assertIsDisplayed()
    }

    @Test fun missingWritePermissionBlocksMutations() {
        InstrumentationRegistry.getInstrumentation().uiAutomation.revokeRuntimePermission(context.packageName, Manifest.permission.WRITE_CONTACTS)
        compose.setContent { ContactsScreen(context) }
        compose.onNodeWithText("Contacts permission required").assertIsDisplayed()
        compose.onNodeWithTag("contacts-create").assertIsNotEnabled()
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
        compose.setContent { ContactsScreen(context) }
        compose.onNodeWithText("Create contact").performClick()
        compose.onNodeWithText("Name").performTextInput("SENTRA Contact Test")
        compose.onNodeWithText("Phone").performTextInput("+251911000099")
        compose.onNodeWithText("Email").performTextInput("sentra-test@example.test")
        compose.onNodeWithText("Save").performClick()
        compose.waitForIdle()
        assertTrue(repository.readAll().any { it.name == "SENTRA Contact Test" && it.sentraManaged })

        compose.onNodeWithTag("contacts-search").performTextInput("SENTRA Contact")
        compose.onNodeWithText("SENTRA Contact Test").assertIsDisplayed()
        compose.onNodeWithText("Refresh").performClick()
        compose.onNodeWithText("Edit").performClick()
        compose.onNodeWithText("Name").performTextClearance()
        compose.onNodeWithText("Name").performTextInput("SENTRA Contact Updated")
        compose.onNodeWithText("Save").performClick()
        compose.waitForIdle()
        assertTrue(repository.readAll().any { it.name == "SENTRA Contact Updated" })

        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Delete local SENTRA contact?").assertIsDisplayed()
        compose.onNodeWithTag("contacts-delete-confirm").performClick()
        compose.waitForIdle()
        assertTrue(repository.readAll().none { it.name == "SENTRA Contact Updated" })
    }

    @Test fun contactsAreLocalAndNoInternetPermissionIsRequested() {
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        val requested = info.requestedPermissions?.toSet().orEmpty()
        assertTrue(Manifest.permission.READ_CONTACTS in requested)
        assertTrue(Manifest.permission.WRITE_CONTACTS in requested)
        assertFalse(Manifest.permission.INTERNET in requested)
    }
}
