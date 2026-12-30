package com.aki.sentra

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test

class SentraNavigationUiTest {
    @get:Rule
    val compose = createComposeRule()

    private var widthState: MutableState<Int>? = null

    private fun render(widthDp: Int) {
        val appContext = ApplicationProvider.getApplicationContext<Context>()
        compose.setContent {
            val width = remember { mutableStateOf(widthDp) }
            widthState = width
            Box(Modifier.requiredWidth(width.value.dp).height(900.dp)) {
                SentraRedesignedApp(context = appContext)
            }
        }
    }

    private fun resize(widthDp: Int) {
        compose.runOnIdle { requireNotNull(widthState).value = widthDp }
        compose.waitForIdle()
    }

    @Test
    fun homeOpensAsVisualCommandCenterWithFourPrimaryDestinations() {
        render(390)
        compose.onNodeWithTag("sentra-home-command-center").assertExists()
        compose.onNodeWithText("Your world, in one place.").assertIsDisplayed()
        compose.onNodeWithText("SENTRA CORE").assertIsDisplayed()
        listOf("Home", "Phone", "Family", "Activity").forEach {
            compose.onNodeWithText(it).assertExists()
        }
        compose.onNodeWithTag("sentra-bottom-navigation").assertExists()
    }

    @Test
    fun phoneIsUnifiedHubWithCallsContactsAndMessages() {
        render(390)
        compose.onNodeWithText("Phone").performClick()
        compose.onNodeWithText("CALLING WORKSPACE").assertIsDisplayed()
        listOf("Calls", "Contacts", "Messages").forEach {
            compose.onNodeWithText(it).assertExists()
        }

        compose.onNodeWithText("Messages").performClick()
        compose.onNodeWithText("Prepare a message").assertIsDisplayed()
        compose.onNodeWithText("Continue in Android Messages").assertExists()
        compose.onNodeWithText("SENTRA does not read, send, receive, archive or verify SMS messages.").assertExists()
    }

    @Test
    fun callsKeypadOnlyOffersAndroidDialerHandoff() {
        render(390)
        compose.onNodeWithText("Phone").performClick()
        compose.onNodeWithText("2").assertHasClickAction().performClick()
        compose.onNodeWithText("Open dialer").assertExists()
        compose.onNodeWithText("SENTRA opens Android's dialer. It does not place calls, read call history or request the default-dialer role.").assertExists()
    }

    @Test
    fun activityIsAnExplicitAppEventTimelineNotACommunicationsInbox() {
        render(390)
        compose.onNodeWithText("Activity").performClick()
        compose.onNodeWithText("Your activity stays yours").assertIsDisplayed()
        compose.onNodeWithText("No Activity events have been recorded by this build.").assertIsDisplayed()
        compose.onNodeWithText("No SMS inbox, call history or passive communication monitoring is accessed.").assertExists()
    }

    @Test
    fun familyAndAssistantRemainDistinctAndAssistantIsIntegrated() {
        render(390)
        compose.onNodeWithText("Family").performClick()
        compose.onNodeWithText("People who matter.").assertIsDisplayed()

        compose.onNodeWithTag("sentra-assistant-entry").assertHasClickAction().performClick()
        compose.onNodeWithText("SENTRA Assistant").assertExists()
        compose.onNodeWithText("No personal content is transmitted.").assertExists()
    }

    @Test
    fun compactMediumAndExpandedLayoutsUseResponsiveNavigation() {
        render(390)
        compose.onNodeWithTag("sentra-bottom-navigation").assertExists()
        compose.onNodeWithTag("sentra-navigation-rail").assertDoesNotExist()

        resize(800)
        compose.onNodeWithTag("sentra-navigation-rail").assertExists()
        compose.onNodeWithTag("sentra-bottom-navigation").assertDoesNotExist()

        resize(1100)
        compose.onNodeWithText("YOUR SPACE").assertExists()
        compose.onNodeWithTag("sentra-navigation-rail").assertDoesNotExist()
    }

    @Test
    fun helpAndPrivacyControlsAreReachableFromTheShell() {
        render(390)
        compose.onNodeWithTag("sentra-help").assertHasClickAction().performClick()
        compose.onNodeWithText("How can we help?").assertIsDisplayed()
        compose.onNodeWithText("Activity").assertExists()
    }
}
