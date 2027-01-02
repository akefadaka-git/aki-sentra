package com.aki.sentra

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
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
            SentraRedesignedApp(
                context = appContext,
                modifier = Modifier.fillMaxSize(),
                windowWidthOverride = width.value.dp
            )
        }
    }

    private fun resize(widthDp: Int) {
        compose.runOnIdle { requireNotNull(widthState).value = widthDp }
        compose.waitForIdle()
    }

    @Test
    fun homeOpensAsVisualCommandCenterWithFourPrimaryDestinations() {
        render(390)
        compose.onNodeWithTag("sentra-home-command-center").assertIsDisplayed()
        compose.onNodeWithText("Your world, in one place.").assertIsDisplayed()
        compose.onNodeWithText("SENTRA CORE").assertIsDisplayed()
        listOf("nav-home", "nav-phone", "nav-family", "nav-activity").forEach {
            compose.onNodeWithTag(it).assertIsDisplayed()
        }
        compose.onNodeWithTag("sentra-bottom-navigation").assertExists()
    }

    @Test
    fun phoneIsUnifiedHubWithCallsContactsAndMessages() {
        render(390)
        compose.onNodeWithTag("nav-phone").performClick()
        compose.onNodeWithText("CALLING WORKSPACE").assertIsDisplayed()
        listOf("Calls", "Contacts", "Messages").forEach {
            compose.onNodeWithText(it).assertExists()
        }

        compose.onNodeWithText("Messages").performClick()
        compose.onNodeWithText("Compose a message").assertIsDisplayed()
        compose.onNodeWithText("Continue in messaging app").assertExists()
        compose.onNodeWithText("SENTRA does not send, read, receive, or archive SMS.", substring = true).assertExists()
    }

    @Test
    fun callsKeypadOnlyOffersAndroidDialerHandoff() {
        render(390)
        compose.onNodeWithText("Phone").performClick()
        compose.onNodeWithText("2").assertHasClickAction().performClick()
        compose.onNodeWithText("Open dialer").assertExists()
        compose.onNodeWithText("SENTRA opens Android's dialer.", substring = true).assertExists()
    }

    @Test
    fun activityIsAnExplicitAppEventTimelineNotACommunicationsInbox() {
        render(390)
        compose.onNodeWithTag("nav-activity").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodes(hasTestTag("sentra-activity-center")).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("sentra-activity-center").assertIsDisplayed()
        compose.onNodeWithText("Your activity stays yours").assertExists()
        compose.onNodeWithText("No Activity events have been recorded by this build.").assertExists()
        compose.onNodeWithText("No SMS inbox, call history or passive communication monitoring is accessed.", substring = true).assertExists()
    }

    @Test
    fun familyAndAssistantRemainDistinctAndAssistantIsIntegrated() {
        render(390)
        compose.onNodeWithTag("nav-family").performClick()
        compose.onNodeWithText("People who matter.").assertIsDisplayed()

        compose.onNodeWithTag("sentra-assistant-entry").assertHasClickAction().performClick()
        compose.onNodeWithText("SENTRA Assistant").assertExists()
        compose.onNodeWithText("does not transmit personal content.", substring = true).assertIsDisplayed()
    }

    @Test
    fun compactMediumAndExpandedLayoutsUseResponsiveNavigation() {
        render(390)
        compose.onNodeWithTag("sentra-bottom-navigation").assertExists()

        resize(800)
        compose.onNodeWithTag("sentra-navigation-rail").assertExists()

        resize(1100)
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodes(hasTestTag("sentra-expanded-navigation-title")).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("sentra-expanded-navigation-title").assertIsDisplayed()
        assert(compose.onAllNodes(hasTestTag("sentra-navigation-rail")).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun trueCallersOpensLocalCallerRulesAndExplainsUnknownCallerDefault() {
        render(390)
        compose.onNodeWithTag("nav-phone").performClick()
        compose.onNodeWithTag("true-callers-entry").performClick()
        compose.onNodeWithText("TRUE CALLERS").assertIsDisplayed()
        compose.onNodeWithTag("true-callers-default-policy").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Add caller rule").assertExists()
        compose.onNodeWithText("Unknown numbers are allowed when Occasion is Off", substring = true).assertExists()
    }

    @Test
    fun helpAndPrivacyControlsAreReachableFromTheShell() {
        render(390)
        compose.onNodeWithTag("sentra-help").assertHasClickAction().performClick()
        compose.onNodeWithText("How can we help?").assertIsDisplayed()
        compose.onNodeWithText("Phone").assertExists()
    }
}
