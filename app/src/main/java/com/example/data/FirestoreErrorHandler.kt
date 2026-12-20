package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val wireName: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String?,
): FirebaseFirestoreException? {
    val firestoreException = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    val user = Firebase.auth.currentUser
    val providers = JSONArray().apply {
        user?.providerData?.forEach { info ->
            put(
                JSONObject().apply {
                    put("providerId", info.providerId)
                    put("email", info.email ?: "")
                }
            )
        }
    }
    val payload = JSONObject().apply {
        put("error", firestoreException?.message ?: error.message ?: "Unknown Firestore error")
        put("code", firestoreException?.code?.name ?: "UNKNOWN")
        put("operationType", operationType.wireName)
        put("path", path ?: "")
        put(
            "authInfo",
            JSONObject().apply {
                put("userId", user?.uid ?: "")
                put("isAuthenticated", user != null)
                put("providerInfo", providers)
            }
        )
    }
    Log.e("FirestoreError", payload.toString(), firestoreException ?: error)
    return firestoreException
}
