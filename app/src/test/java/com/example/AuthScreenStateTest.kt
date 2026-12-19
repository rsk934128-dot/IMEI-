package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.ImeiCheckerTheme
import com.google.firebase.FirebaseApp
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AuthScreenStateTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        FirebaseApp.clearInstancesForTest()
    }

    @Test
    fun `auth screen settles out of session check and enables sign in button`() {
        composeTestRule.setContent {
            ImeiCheckerTheme {
                AuthScreen(onAuthSuccess = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("google_sign_in_button")
            .performScrollTo()
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun `tapping sign in without Firebase shows error reveals fallback and expands diagnostics`() {
        composeTestRule.setContent {
            ImeiCheckerTheme {
                AuthScreen(onAuthSuccess = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("google_sign_in_button")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        val expectedError = context.getString(R.string.auth_error_firebase_missing)
        composeTestRule.onNodeWithText(expectedError)
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("google_sign_in_fallback_button")
            .performScrollTo()
            .assertIsDisplayed()

        // Diagnostics panel should auto-expand on auth error
        composeTestRule.onNodeWithText("Package: ${context.packageName}")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun `diagnostics panel toggles open and closed safely`() {
        composeTestRule.setContent {
            ImeiCheckerTheme {
                AuthScreen(onAuthSuccess = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("auth_diagnostics_toggle")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Package: ${context.packageName}")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("auth_diagnostics_toggle")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Package: ${context.packageName}")
            .assertDoesNotExist()
    }
}
