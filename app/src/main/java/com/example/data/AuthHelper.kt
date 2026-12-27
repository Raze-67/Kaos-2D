package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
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
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

sealed interface GoogleAuthOutcome {
    data class SignedIn(val user: FirebaseUser) : GoogleAuthOutcome
    data object Cancelled : GoogleAuthOutcome
    data object NoAuthorizedAccount : GoogleAuthOutcome
    data class Error(val messageAr: String) : GoogleAuthOutcome
}

object AuthHelper {
    private const val TAG = "Auth"

    suspend fun attemptAutoSignIn(context: Context): GoogleAuthOutcome {
        val current = Firebase.auth.currentUser
        if (current != null) return GoogleAuthOutcome.SignedIn(current)

        val activity = context.findActivity() ?: return GoogleAuthOutcome.NoAuthorizedAccount
        val webClientId = context.getString(R.string.default_web_client_id)
        if (webClientId.isBlank()) {
            return GoogleAuthOutcome.Error("تعذر تهيئة تسجيل الدخول بحساب Google")
        }

        return try {
            val credentialManager = CredentialManager.create(activity)
            val option = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setAutoSelectEnabled(true)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val response = credentialManager.getCredential(activity, request)
            signInWithCredentialResponse(response.credential)
        } catch (e: CancellationException) {
            throw e
        } catch (_: NoCredentialException) {
            GoogleAuthOutcome.NoAuthorizedAccount
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Auto sign-in cancelled", e)
            GoogleAuthOutcome.Cancelled
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Auto sign-in skipped: ${e.message}", e)
            GoogleAuthOutcome.NoAuthorizedAccount
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected auto sign-in error", e)
            GoogleAuthOutcome.NoAuthorizedAccount
        }
    }

    suspend fun signInWithGoogle(context: Context): GoogleAuthOutcome {
        val activity = context.findActivity()
            ?: return GoogleAuthOutcome.Error("تعذر فتح نافذة تسجيل الدخول")
        val webClientId = context.getString(R.string.default_web_client_id)
        if (webClientId.isBlank()) {
            return GoogleAuthOutcome.Error("معرّف Google غير مهيأ")
        }

        return try {
            val credentialManager = CredentialManager.create(activity)
            val googleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()
            val response = credentialManager.getCredential(activity, request)
            signInWithCredentialResponse(response.credential)
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google sign-in cancelled or rejected: ${e.message}", e)
            val msg = e.message.orEmpty()
            when {
                msg.contains("28444") || msg.contains("Developer console", ignoreCase = true) || msg.contains("caller", ignoreCase = true) ->
                    GoogleAuthOutcome.Error("رفضت Google التوقيع الرقمي لهذا الملف (SHA-1 غير مسجّل). استخدم تبويب (إيميل ورمز) للدخول فوراً.")
                msg.contains("16:") || msg.contains("Cannot find a matching credential", ignoreCase = true) ->
                    GoogleAuthOutcome.Error("تعذر العثور على صلاحية Google لهذا التطبيق. يمكنك الدخول عبر تبويب (إيميل ورمز).")
                msg.isNotBlank() && !msg.contains("activity is cancelled by the user", ignoreCase = true) ->
                    GoogleAuthOutcome.Error("لم يكتمل الدخول بحساب Google ($msg). يمكنك استخدام تبويب (إيميل ورمز).")
                else ->
                    GoogleAuthOutcome.Error("لم يكتمل الدخول بحساب Google. تأكد من مفتاح التوقيع أو استخدم تبويب (إيميل ورمز).")
            }
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credential available", e)
            GoogleAuthOutcome.Error("لا يوجد حساب Google مسجّل على الجهاز")
        } catch (e: GetCredentialException) {
            Log.e(TAG, "CredentialManager error: ${e.type} - ${e.message}", e)
            val msg = e.message.orEmpty()
            when {
                msg.contains("28444") || msg.contains("Developer console", ignoreCase = true) ->
                    GoogleAuthOutcome.Error("إعداد Google OAuth/SHA-1 لا يطابق هذا الـ APK")
                msg.contains("network", ignoreCase = true) ->
                    GoogleAuthOutcome.Error("تأكد من اتصال الإنترنت وحاول مرة أخرى")
                else ->
                    GoogleAuthOutcome.Error("تعذر الدخول بحساب Google (${e.type.substringAfterLast('.')})")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firebase Google auth error", e)
            GoogleAuthOutcome.Error("حدث خطأ أثناء الاتصال بخدمة Google، تأكد من الإنترنت وحاول مجدداً")
        }
    }

    private suspend fun signInWithCredentialResponse(
        credential: androidx.credentials.Credential,
    ): GoogleAuthOutcome {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return try {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCred = GoogleAuthProvider.getCredential(googleIdToken, null)
                val result = Firebase.auth.signInWithCredential(authCred).await()
                val user = result.user
                if (user != null) {
                    GoogleAuthOutcome.SignedIn(user)
                } else {
                    GoogleAuthOutcome.Error("تعذر إتمام تسجيل الدخول بحساب Google")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: GoogleIdTokenParsingException) {
                Log.e(TAG, "Invalid Google ID token", e)
                GoogleAuthOutcome.Error("بيانات Google غير صالحة")
            } catch (e: Exception) {
                Log.e(TAG, "Firebase signInWithCredential failed", e)
                GoogleAuthOutcome.Error("تعذر توثيق حساب Google في السحابة، استخدم تبويب (إيميل ورمز) أو أعد المحاولة.")
            }
        }
        return GoogleAuthOutcome.Error("نوع بيانات الدخول غير مدعوم")
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            try {
                CredentialManager.create(context.applicationContext)
                    .clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state", e)
            }
            Firebase.auth.signOut()
        }
    }
}
