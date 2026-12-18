package com.music.bitchord.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Melony's own Firebase Authentication wrapper (Google Sign-In + Email/Password).
 *
 * Kept separate from [AuthStore] (which stores YouTube Music WebView cookies for
 * YouTube Music library/playlists) so user accounts live in your Firebase project
 * (`melony-noir-202612`) rather than upstream servers.
 */
object MelonyFirebaseAuth {

    private const val CREDENTIAL_TIMEOUT_MS = 25_000L
    private const val AUTH_TIMEOUT_MS = 20_000L

    data class UserProfile(
        val uid: String,
        val email: String?,
        val displayName: String?,
        val photoUrl: String?,
    )

    private val auth: FirebaseAuth by lazy { Firebase.auth }

    private val _user = MutableStateFlow<UserProfile?>(null)
    val user: StateFlow<UserProfile?> = _user.asStateFlow()

    @Volatile
    private var listenerInstalled = false

    fun ensureInitialized() {
        if (listenerInstalled) return
        synchronized(this) {
            if (listenerInstalled) return
            listenerInstalled = true
            _user.value = auth.currentUser?.toProfile()
            auth.addAuthStateListener { firebaseAuth ->
                _user.value = firebaseAuth.currentUser?.toProfile()
            }
        }
    }

    suspend fun signInWithGoogle(context: Context): Result<UserProfile> = runCatching {
        ensureInitialized()
        val activityContext = context.findActivity() ?: context
        val webClientIdRes = activityContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            activityContext.packageName,
        )
        require(webClientIdRes != 0) { "Google Sign-In is not configured for this build." }
        val webClientId = activityContext.getString(webClientIdRes)
        val credentialManager = CredentialManager.create(activityContext)
        val response = try {
            withTimeout(CREDENTIAL_TIMEOUT_MS) {
                try {
                    // Explicit "Continue with Google" flow opens the native account chooser
                    // reliably instead of silently waiting on One Tap cache.
                    credentialManager.getCredential(
                        request = signInWithGoogleRequest(webClientId),
                        context = activityContext,
                    )
                } catch (e: GetCredentialCancellationException) {
                    throw e
                } catch (_: NoCredentialException) {
                    credentialManager.getCredential(
                        request = googleIdRequest(webClientId),
                        context = activityContext,
                    )
                } catch (_: GetCredentialUnsupportedException) {
                    credentialManager.getCredential(
                        request = googleIdRequest(webClientId),
                        context = activityContext,
                    )
                }
            }
        } catch (_: TimeoutCancellationException) {
            error("Google sign-in timed out. Check Google Play Services or sign in with email below.")
        } catch (_: GetCredentialCancellationException) {
            error("Google sign-in cancelled")
        } catch (e: GetCredentialException) {
            error(e.errorMessage?.toString() ?: e.localizedMessage ?: "Google sign-in failed")
        }
        val cred = response.credential
        val googleCred = if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            GoogleIdTokenCredential.createFrom(cred.data)
        } else {
            error("Unexpected credential type: ${cred.type}")
        }
        val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
        val result = withTimeout(AUTH_TIMEOUT_MS) {
            auth.signInWithCredential(firebaseCred).awaitResult()
        }
        val profile = (result.user ?: auth.currentUser)?.toProfile()
            ?: error("Firebase sign-in returned no user")
        _user.value = profile
        profile
    }

    suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> = runCatching {
        ensureInitialized()
        val result = withTimeout(AUTH_TIMEOUT_MS) {
            auth.signInWithEmailAndPassword(email.trim(), password).awaitResult()
        }
        val profile = (result.user ?: auth.currentUser)?.toProfile()
            ?: error("Firebase sign-in returned no user")
        _user.value = profile
        profile
    }

    suspend fun signUpWithEmail(email: String, password: String): Result<UserProfile> = runCatching {
        ensureInitialized()
        val result = withTimeout(AUTH_TIMEOUT_MS) {
            auth.createUserWithEmailAndPassword(email.trim(), password).awaitResult()
        }
        val profile = (result.user ?: auth.currentUser)?.toProfile()
            ?: error("Firebase registration returned no user")
        _user.value = profile
        profile
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        ensureInitialized()
        withTimeout(AUTH_TIMEOUT_MS) {
            auth.sendPasswordResetEmail(email.trim()).awaitResult()
        }
        Unit
    }

    fun signOut() {
        ensureInitialized()
        auth.signOut()
        _user.value = null
    }

    private fun signInWithGoogleRequest(webClientId: String): GetCredentialRequest =
        GetCredentialRequest.Builder()
            .addCredentialOption(
                GetSignInWithGoogleOption.Builder(webClientId)
                    .build(),
            )
            .build()

    private fun googleIdRequest(webClientId: String): GetCredentialRequest =
        GetCredentialRequest.Builder()
            .addCredentialOption(
                GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .build(),
            )
            .build()

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    private fun FirebaseUser.toProfile() = UserProfile(
        uid = uid,
        email = email,
        displayName = displayName,
        photoUrl = photoUrl?.toString(),
    )

    private suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitResult(): T =
        suspendCancellableCoroutine { cont ->
            addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    @Suppress("UNCHECKED_CAST")
                    cont.resume(task.result as T)
                } else {
                    cont.resumeWithException(task.exception ?: IllegalStateException("Firebase task failed"))
                }
            }
        }
}
