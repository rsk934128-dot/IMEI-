package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest

private const val AUTH_TAG = "Auth"

data class AuthDiagnosticInfo(
    val packageName: String,
    val isFirebaseConfigured: Boolean,
    val hasWebClientId: Boolean,
    val apkSha1: String?
)

private fun Context.getDefaultWebClientId(): String? {
    return try {
        getString(R.string.default_web_client_id).takeIf { it.isNotBlank() }
    } catch (e: Exception) {
        Log.w(AUTH_TAG, "Unable to resolve default_web_client_id", e)
        null
    }
}

@Suppress("DEPRECATION")
fun getInstalledApkSha1(context: Context): String? {
    return try {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNING_CERTIFICATES
            )
            info.signingInfo?.let {
                if (it.hasMultipleSigners()) it.apkContentsSigners else it.signingCertificateHistory
            }
        } else {
            val info = context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNATURES
            )
            info.signatures
        }
        val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return null
        val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
        digest.joinToString(":") { "%02X".format(it) }
    } catch (e: Exception) {
        Log.w(AUTH_TAG, "Unable to read APK SHA-1", e)
        null
    }
}

fun getAuthDiagnosticInfo(context: Context): AuthDiagnosticInfo {
    return AuthDiagnosticInfo(
        packageName = context.packageName,
        isFirebaseConfigured = FirebaseApp.getApps(context).isNotEmpty(),
        hasWebClientId = context.getDefaultWebClientId() != null,
        apkSha1 = getInstalledApkSha1(context)
    )
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit
) {
    if (FirebaseApp.getApps(context).isEmpty()) {
        onUnauthenticated()
        return
    }
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = context.getDefaultWebClientId() ?: run {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

internal fun normalizeCancellationDetail(rawMessage: String?): String =
    rawMessage?.trim().takeIf { !it.isNullOrEmpty() } ?: "No message"

internal fun isAccountReauthError(detail: String): Boolean =
    detail.contains("reauth", ignoreCase = true) ||
        detail.contains("[16]") ||
        detail.contains("16:")

internal fun isSignInConfigError(detail: String): Boolean =
    detail.contains("developer", ignoreCase = true) ||
        detail.contains("28444") ||
        detail.contains("10:") ||
        isAccountReauthError(detail) ||
        detail.contains("sha", ignoreCase = true)

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: (String?) -> Unit = {},
    useBottomSheetFallback: Boolean = false
) {
    if (FirebaseApp.getApps(context).isEmpty()) {
        onAuthError(context.getString(R.string.auth_error_firebase_missing))
        return
    }
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onAuthError(context.getString(R.string.auth_error_activity_missing))
        return
    }
    val clientId = context.getDefaultWebClientId() ?: run {
        onAuthError(context.getString(R.string.auth_error_client_id_missing))
        return
    }

    val request = if (useBottomSheetFallback) {
        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(false)
            .build()
        GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()
    } else {
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
    }

    scope.launch {
        try {
            // Reset stale Credential Manager session state when retrying with the alternate chooser
            if (useBottomSheetFallback) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (clearError: CancellationException) {
                    throw clearError
                } catch (clearError: Exception) {
                    Log.w(AUTH_TAG, "Unable to clear stale credential state before fallback: ${clearError.message}")
                }
            }
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
                onAuthSuccess()
            } else {
                onAuthError(context.getString(R.string.auth_error_unexpected_credential, credential.type))
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
            val detail = normalizeCancellationDetail(e.message)
            when {
                isAccountReauthError(detail) -> {
                    onAuthError(context.getString(R.string.auth_error_reauth_failed, detail))
                }
                isSignInConfigError(detail) -> {
                    onAuthError(context.getString(R.string.auth_error_config_mismatch, detail))
                }
                else -> {
                    onAuthCancelled(context.getString(R.string.auth_error_cancelled, detail))
                }
            }
        } catch (e: NoCredentialException) {
            Log.e(AUTH_TAG, "No Google credential available", e)
            onAuthError(
                context.getString(
                    R.string.auth_error_no_credential,
                    e.localizedMessage ?: "NoCredentialException"
                )
            )
        } catch (e: GetCredentialException) {
            Log.e(AUTH_TAG, "Credential Manager error: ${e.type}", e)
            onAuthError(
                context.getString(
                    R.string.auth_error_credential_failed,
                    e.type,
                    e.localizedMessage ?: context.getString(R.string.auth_error_generic)
                )
            )
        } catch (e: FirebaseAuthException) {
            Log.e(AUTH_TAG, "Firebase Auth error: ${e.errorCode}", e)
            onAuthError(
                context.getString(
                    R.string.auth_error_firebase_failed,
                    e.errorCode,
                    e.localizedMessage ?: context.getString(R.string.auth_error_generic)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: context.getString(R.string.auth_error_generic))
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onComplete()
            }
        }
    }
}
