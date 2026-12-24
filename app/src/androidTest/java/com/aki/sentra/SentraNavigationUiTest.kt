package com.aki.sentra

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
                SentraApp(context = appContext)
            }
        }
    }

    private fun resize(widthDp: Int) {
        compose.runOnIdle { requireNotNull(widthState).value = widthDp }
        compose.waitForIdle()
    }

    @Test
    fun dashboardIsTheInitialRouteAndShowsSystemOverview() {
        render(390)
        compose.onNodeWithText("Dashboard").assertIsDisplayed()
        compose.onNodeWithText("Your personal security space").assertIsDisplayed()
        compose.onNodeWithText("SYSTEM OVERVIEW").assertExists()
    }

    @Test
    fun compactWidthUsesBottomNavigationAndWideWidthUsesNavigationRail() {
        render(390)
        compose.onNodeWithTag("sentra-bottom-navigation").assertExists()
        compose.onNodeWithTag("sentra-navigation-rail").assertDoesNotExist()

        resize(800)
        compose.onNodeWithTag("sentra-navigation-rail").assertExists()
        compose.onNodeWithTag("sentra-bottom-navigation").assertDoesNotExist()
    }

    @Test
    fun primaryNavigationOpensHomeFamilyWorkspaceAndSettings() {
        render(390)
        compose.onNodeWithText("Family").performClick()
        compose.onNodeWithText("Family protection").assertExists()

        compose.onNodeWithText("Workspace").performClick()
        compose.onNodeWithText("Your workspace").assertExists()

        compose.onNodeWithText("Settings").performClick()
        compose.onNodeWithText("Settings & preferences").assertExists()

        compose.onNodeWithText("Home").performClick()
        compose.onNodeWithText("Your personal security space").assertExists()
    }

    @Test
    fun workspaceRoutesExposeEveryCapabilityAndItsTrueState() {
        render(390)
        compose.onNodeWithText("Workspace").performClick()

        compose.onNodeWithText("Smart calling").performClick()
        compose.onNodeWithText("NOT ACTIVE").assertExists()

        compose.onNodeWithText("Workspace").performClick()
        compose.onNodeWithText("Secure messages").performClick()
        compose.onNodeWithText("NOT ACTIVE").assertExists()

        compose.onNodeWithText("Workspace").performClick()
        compose.onNodeWithText("Sentra Vault").performClick()
        compose.onNodeWithText("LOCKED · NOT IMPLEMENTED").assertExists()

        compose.onNodeWithText("Workspace").performClick()
        compose.onNodeWithText("IROKA Intelligence").performClick()
        compose.onNodeWithText("OFFLINE · NOT CONNECTED").assertExists()
    }

    @Test
    fun settingsRoutesExposePrivacyAppearanceLanguageAndDiagnostics() {
        render(390)
        compose.onNodeWithText("Settings").performClick()

        compose.onNodeWithText("Privacy & data").performClick()
        compose.onNodeWithText("LOCAL-FIRST POLICY").assertExists()

        compose.onNodeWithText("Settings").performClick()
        val appearanceCard = compose.onNodeWithText("Appearance")
        appearanceCard.assertExists()
            .performScrollTo()
            .assertIsDisplayed()
            .assertHasClickAction()
        appearanceCard.performClick()
        compose.onNodeWithText("AKI Fusion appearance").assertExists()

        compose.onNodeWithText("Settings").performClick()
        compose.onNodeWithText("Language").performClick()
        compose.onNodeWithText("Amharic-first foundation").assertExists()

        compose.onNodeWithText("Settings").performClick()
        compose.onNodeWithText("Diagnostics").performClick()
        compose.onNodeWithText("Diagnostics").assertExists()
    }

    @Test
    fun settingsAppearanceTransitionDiagnosticAfterPrivacyReturn() {
        render(390)

        compose.onNodeWithText("Settings")
            .assertHasClickAction()
            .performClick()
        compose.onNodeWithText("Settings & preferences").assertExists()

        compose.onNodeWithText("Privacy & data")
            .assertHasClickAction()
            .performClick()
        compose.onNodeWithText("LOCAL-FIRST POLICY").assertExists()

        compose.onNodeWithText("Settings")
            .assertHasClickAction()
            .performClick()
        compose.onNodeWithText("Settings & preferences").assertExists()

        val appearanceCard = compose.onNodeWithText("Appearance")
        appearanceCard.assertExists()
            .performScrollTo()
            .assertIsDisplayed()
            .assertHasClickAction()
        appearanceCard.performClick()
        compose.waitForIdle()

        compose.onNodeWithText("AKI Fusion appearance").assertExists()
        compose.onNodeWithText("DESIGN SYSTEM").assertExists()
    }

    @Test
    fun notificationDialogOpensAndDismissesWithoutClaimingDelivery() {
        render(390)
        compose.onNodeWithContentDescription("Open notification center")
            .assertHasClickAction()
            .performClick()

        compose.onNodeWithText("Notification center").assertExists()
        compose.onNodeWithText(
            "This surface is part of the SENTRA interface foundation. No message delivery, external service, emergency alert or background action is performed by this preview."
        ).assertExists()

        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithText("Notification center").assertDoesNotExist()
    }

    @Test
    fun searchControlHasAccessibleNameAndOpensSearchField() {
        render(390)
        val search = compose.onNodeWithContentDescription("Search SENTRA workspace")
        search.assertHasClickAction()
        search.performClick()
        compose.onNodeWithText("Search SENTRA workspace").assertExists()
    }

    @Test
    fun primaryNavigationAndIconControlsExposeAccessibleActionsAndTouchTargets() {
        render(390)
        compose.onNodeWithText("Family").assertHasClickAction()
        compose.onNodeWithText("Workspace").assertHasClickAction()
        compose.onNodeWithText("Settings").assertHasClickAction()

        compose.onNodeWithContentDescription("Search SENTRA workspace")
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
        compose.onNodeWithContentDescription("Open notification center")
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun wideNavigationRemainsInteractive() {
        render(800)
        compose.onNodeWithText("Family").assertHasClickAction().performClick()
        compose.onNodeWithText("Family protection").assertExists()
        compose.onNodeWithText("Workspace").assertHasClickAction().performClick()
        compose.onNodeWithText("Your workspace").assertExists()
    }
}
