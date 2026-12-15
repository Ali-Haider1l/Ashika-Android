package com.example.data.remote

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

/**
 * Produces diagnostics without writing account identifiers, email addresses,
 * document paths, or provider metadata to Logcat.
 */
@Suppress("UNUSED_PARAMETER")
fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    if (exception is CancellationException) throw exception

    val firestoreError = generateSequence(exception) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()

    val errorType = firestoreError?.code?.name ?: exception.javaClass.simpleName
    val safeMessage = when (firestoreError?.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Cloud access was denied. Check the account and Firestore security rules."
        FirebaseFirestoreException.Code.UNAUTHENTICATED ->
            "Sign in is required before cloud sync can continue."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Cloud service is temporarily unavailable. Check your connection and try again."
        else -> "Cloud sync failed. Check your connection and account permissions."
    }

    Log.e(
        "FirestoreError",
        "Cloud operation failed: operation=${operationType.value}, type=$errorType"
    )

    return JSONObject()
        .put("error", safeMessage)
        .put("operationType", operationType.value)
        .put("errorType", errorType)
        .toString()
}
