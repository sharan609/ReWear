
package com.example.rewear

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class FirebaseAuthManager(private val context: Context) {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    // Email and password login
    fun login(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, null)
                } else {
                    onResult(false, task.exception?.localizedMessage)
                }
            }
    }

    // Create a new account and save user profile in Firestore
    fun signUp(
        fullName: String,
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val user = auth.currentUser

                    if (user != null) {

                        val userData = hashMapOf(
                            "fullName" to fullName,
                            "email" to email,
                            "createdAt" to FieldValue.serverTimestamp()
                        )

                        db.collection("users")
                            .document(user.uid)
                            .set(userData)
                            .addOnSuccessListener {
                                onResult(true, null)
                            }
                            .addOnFailureListener { error ->
                                onResult(
                                    false,
                                    "Account created, but profile could not be saved: ${error.localizedMessage}"
                                )
                            }

                    } else {
                        onResult(false, "User account could not be accessed.")
                    }

                } else {
                    onResult(
                        false,
                        task.exception?.localizedMessage
                    )
                }
            }
    }

    // Forgot password
    fun resetPassword(
        email: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, null)
                } else {
                    onResult(false, task.exception?.localizedMessage)
                }
            }
    }

    // Google Sign-In
    suspend fun signInWithGoogle(): Result<Boolean> {
        return try {

            val credentialManager = CredentialManager.create(context)

            val clientIdRes = context.resources.getIdentifier(
                "default_web_client_id",
                "string",
                context.packageName
            )
            if (clientIdRes == 0) {
                return Result.failure(
                    IllegalStateException("Google Sign-In requires google-services.json.")
                )
            }

            val googleOption = GetGoogleIdOption.Builder()
                .setServerClientId(
                    context.getString(clientIdRes)
                )
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()

            val result = credentialManager.getCredential(
                context = context,
                request = request
            )

            val credential = result.credential

            if (
                credential is CustomCredential &&
                credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {

                val googleCredential =
                    GoogleIdTokenCredential.createFrom(credential.data)

                val firebaseCredential = GoogleAuthProvider.getCredential(
                    googleCredential.idToken,
                    null
                )

                suspendCoroutine { continuation ->

                    auth.signInWithCredential(firebaseCredential)
                        .addOnCompleteListener { task ->

                            if (task.isSuccessful) {
                                continuation.resume(Result.success(true))
                            } else {
                                continuation.resume(
                                    Result.failure(
                                        task.exception
                                            ?: Exception("Google authentication failed")
                                    )
                                )
                            }
                        }
                }

            } else {
                Result.failure(Exception("Invalid Google credential"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Check current user
    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    // Logout
    fun logout() {
        auth.signOut()
    }
}
