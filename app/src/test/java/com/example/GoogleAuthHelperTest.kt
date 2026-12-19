package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.test.core.app.ApplicationProvider
import com.example.auth.attemptAutoSignIn
import com.example.auth.findActivity
import com.example.auth.getAuthDiagnosticInfo
import com.example.auth.getInstalledApkSha1
import com.example.auth.isAccountReauthError
import com.example.auth.isSignInConfigError
import com.example.auth.normalizeCancellationDetail
import com.example.auth.onGoogleSignInClicked
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GoogleAuthHelperTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // Ensure clean state for Firebase-uninitialized edge-case tests
        FirebaseApp.clearInstancesForTest()
    }

    @Test
    fun `default_web_client_id resolves non-blank from google-services config`() {
        val clientId = context.getString(R.string.default_web_client_id)
        assertTrue("Expected default_web_client_id to be non-blank", clientId.isNotBlank())
    }

    @Test
    fun `all auth error string resources resolve and format cleanly`() {
        assertTrue(context.getString(R.string.auth_error_firebase_missing).isNotBlank())
        assertTrue(context.getString(R.string.auth_error_activity_missing).isNotBlank())
        assertTrue(context.getString(R.string.auth_error_client_id_missing).isNotBlank())
        assertTrue(context.getString(R.string.auth_error_generic).isNotBlank())
        assertTrue(
            context.getString(R.string.auth_error_unexpected_credential, "custom_type")
                .contains("custom_type")
        )
        assertTrue(
            context.getString(R.string.auth_error_config_mismatch, "28444")
                .contains("28444")
        )
        assertTrue(
            context.getString(R.string.auth_error_reauth_failed, "[16] Account reauth failed.")
                .contains("[16] Account reauth failed.")
        )
        assertTrue(context.getString(R.string.auth_sha1_tip).isNotBlank())
        assertTrue(
            context.getString(R.string.auth_error_cancelled, "activity is cancelled by the user.")
                .contains("activity is cancelled by the user.")
        )
        assertTrue(
            context.getString(R.string.auth_error_no_credential, "NoCredentialException")
                .contains("NoCredentialException")
        )
        assertTrue(
            context.getString(R.string.auth_error_credential_failed, "TYPE_ERROR", "boom")
                .contains("TYPE_ERROR")
        )
        assertTrue(
            context.getString(R.string.auth_error_firebase_failed, "ERROR_INVALID", "bad token")
                .contains("ERROR_INVALID")
        )
    }

    @Test
    fun `findActivity handles null application and nested ContextWrapper safely`() {
        val nullContext: Context? = null
        assertNull(nullContext.findActivity())
        assertNull(context.findActivity())

        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val innerWrapper = object : ContextWrapper(activity) {}
        val outerWrapper = object : ContextWrapper(innerWrapper) {}
        assertSame(activity, outerWrapper.findActivity())

        // Wrapper around a null baseContext must not throw NPE
        val nullBaseWrapper = object : ContextWrapper(null) {}
        assertNull(nullBaseWrapper.findActivity())
    }

    @Test
    fun `cancellation detail normalization and config error classification`() {
        assertEquals("No message", normalizeCancellationDetail(null))
        assertEquals("No message", normalizeCancellationDetail("   "))
        assertEquals("cancelled", normalizeCancellationDetail("  cancelled  "))

        assertTrue(isAccountReauthError("[16] Account reauth failed."))
        assertTrue(isAccountReauthError("16: reauth required"))
        assertFalse(isAccountReauthError("activity is cancelled by the user."))
        assertTrue(isSignInConfigError("Developer console is not set up correctly"))
        assertTrue(isSignInConfigError("[28444] Developer error"))
        assertTrue(isSignInConfigError("Status code 10: mismatch"))
        assertTrue(isSignInConfigError("Reauth failed"))
        assertTrue(isSignInConfigError("[16] Account reauth failed."))
        assertTrue(isSignInConfigError("SHA-1 fingerprint missing"))
        assertFalse(isSignInConfigError("activity is cancelled by the user."))
        assertFalse(isSignInConfigError("No message"))
    }

    @Test
    fun `diagnostic info reports missing Firebase without crashing`() {
        val info = getAuthDiagnosticInfo(context)
        assertEquals(context.packageName, info.packageName)
        assertFalse(info.isFirebaseConfigured)
        assertTrue(info.hasWebClientId)
        // Must not throw under Robolectric even without real signing certificates
        val sha1 = getInstalledApkSha1(context)
        assertTrue(sha1 == null || sha1.contains(":"))
    }

    @Test
    fun `attemptAutoSignIn calls onUnauthenticated when Firebase is not initialized`() = runTest {
        val credentialManager = CredentialManager.create(context)
        var unauthenticatedCalled = false
        var successCalled = false

        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = this,
            onAuthSuccess = { successCalled = true },
            onUnauthenticated = { unauthenticatedCalled = true }
        )

        assertTrue(unauthenticatedCalled)
        assertFalse(successCalled)
    }

    @Test
    fun `onGoogleSignInClicked reports localized error when Firebase is not initialized`() = runTest {
        val credentialManager = CredentialManager.create(context)
        var capturedError: String? = null
        var successCalled = false

        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            scope = this,
            onAuthSuccess = { successCalled = true },
            onAuthError = { capturedError = it }
        )

        assertFalse(successCalled)
        assertNotNull(capturedError)
        assertEquals(context.getString(R.string.auth_error_firebase_missing), capturedError)
    }
}
