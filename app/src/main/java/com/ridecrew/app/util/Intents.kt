package com.ridecrew.app.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts

/**
 * The system contact picker, scoped to phone numbers. It does the same job as
 * [ActivityResultContracts.PickContact] (which is final, so it cannot be extended) but asks for a phone row.
 * The person picks the exact number they mean and the app gets temporary access to that one row only,
 * which is why the app does not need the READ_CONTACTS permission.
 */
class PickPhoneContact : ActivityResultContract<Unit?, Uri?>() {
    override fun createIntent(context: Context, input: Unit?): Intent =
        Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? =
        if (resultCode == Activity.RESULT_OK) intent?.data else null
}

data class PickedContact(val name: String, val phone: String)

/** Reads the single name and number behind a URI returned by [PickPhoneContact]. */
fun readPickedContact(context: Context, uri: Uri): PickedContact? {
    val projection = arrayOf(
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
        ContactsContract.CommonDataKinds.Phone.NUMBER,
    )
    return try {
        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) PickedContact(cursor.getString(0).orEmpty(), cursor.getString(1).orEmpty()) else null
        }
    } catch (e: SecurityException) {
        null
    }
}

fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}
