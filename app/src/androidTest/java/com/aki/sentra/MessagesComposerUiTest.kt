package com.aki.sentra

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class MessagesComposerUiTest {
    @get:Rule
    val compose = createComposeRule()

    private var launchedIntent: Intent? = null
    private var launchResult = true

    private fun openMessages() {
        val appContext = ApplicationProvider.getApplicationContext<Context>()
        compose.setContent {
            val width = remember { mutableStateOf(390) }
            Box(Modifier.requiredWidth(width.value.dp).height(900.dp)) {
                SentraApp(context = appContext, smsComposerLauncher = {
                    launchedIntent = it
                    launchResult
                })
            }
        }
        compose.onNodeWithText("Workspace").performClick()
        compose.onNodeWithText("Secure messages").performScrollTo().performClick()
        compose.onNodeWithText("Compose a message").assertIsDisplayed()
    }

    @Test
    fun validMessageOpensExternalSmsComposerWithoutSendingFromSentra() {
        openMessages()
        compose.onNodeWithTag("messages-recipient").performTextInput("+251 911 000 101")
        compose.onNodeWithTag("messages-body").performTextInput("Hello from SENTRA")
        compose.onNodeWithTag("messages-open-composer").performClick()

        val intent = launchedIntent
        assertNotNull(intent)
        assertEquals(Intent.ACTION_SENDTO, intent?.action)
        assertEquals("smsto", intent?.data?.scheme)
        assertEquals("+251 911 000 101", intent?.data?.schemeSpecificPart)
        assertEquals("Hello from SENTRA", intent?.getStringExtra("sms_body"))
        compose.onNodeWithText("Messaging app opened. Review and send there; SENTRA cannot verify delivery.").assertIsDisplayed()
    }

    @Test
    fun invalidRecipientDoesNotLaunchExternalComposer() {
        openMessages()
        compose.onNodeWithTag("messages-recipient").performTextInput("not a phone number")
        compose.onNodeWithTag("messages-body").performTextInput("Hello")
        compose.onNodeWithTag("messages-open-composer").performClick()

        assertNull(launchedIntent)
        compose.onNodeWithText("Enter a valid phone number with at least three digits.").assertIsDisplayed()
    }

    @Test
    fun missingMessagingHandlerIsReportedWithoutClaimingDelivery() {
        launchResult = false
        openMessages()
        compose.onNodeWithTag("messages-recipient").performTextInput("+251911000101")
        compose.onNodeWithTag("messages-body").performTextInput("Hello")
        compose.onNodeWithTag("messages-open-composer").performClick()

        compose.onNodeWithText("No compatible messaging app is available on this device.").assertIsDisplayed()
    }
}
