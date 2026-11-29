package com.ridecrew.app.util

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/** An error whose message is already written for the person using the app. */
class AppException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** Turns any exception into plain English. Never shows stack traces or SDK jargon. */
fun Throwable.friendlyMessage(): String = when (this) {
    is AppException -> message ?: "Something went wrong."
    is FirebaseNetworkException -> "No internet connection. Check your network and try again."
    is FirebaseAuthInvalidUserException -> "We couldn't find an account with that email."
    is FirebaseAuthInvalidCredentialsException -> when (errorCode) {
        "ERROR_INVALID_EMAIL" -> "That email address doesn't look right."
        "ERROR_WEAK_PASSWORD" -> "Choose a stronger password (at least 8 characters)."
        else -> "Email or password is incorrect."
    }
    is FirebaseAuthException -> when (errorCode) {
        "ERROR_EMAIL_ALREADY_IN_USE" -> "An account with that email already exists. Try logging in."
        "ERROR_WEAK_PASSWORD" -> "Choose a stronger password (at least 8 characters)."
        "ERROR_INVALID_EMAIL" -> "That email address doesn't look right."
        "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Wait a moment and try again."
        "ERROR_USER_DISABLED" -> "This account has been disabled."
        else -> "Email or password is incorrect."
    }
    is FirebaseFirestoreException -> when (code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> "You don't have permission to do that."
        FirebaseFirestoreException.Code.UNAVAILABLE -> "Can't reach the server. Check your connection."
        FirebaseFirestoreException.Code.NOT_FOUND -> "That item no longer exists."
        else -> "The server had a problem. Try again in a moment."
    }
    is HttpException -> when (code()) {
        401, 403 -> "The routing service rejected the API key. Check ORS_API_KEY in local.properties."
        404 -> "No result found."
        429 -> "Too many requests to the routing service. Wait a minute and try again."
        else -> "The service returned an error (${code()}). Try again."
    }
    is IOException -> "No internet connection. Check your network and try again."
    else -> message?.takeIf { it.isNotBlank() } ?: "Something went wrong. Try again."
}

/** Runs [block], turning failures into [Result.failure] but letting coroutine cancellation through. */
inline fun <T> runCatchingCancellable(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Throwable) {
    Result.failure(e)
}
