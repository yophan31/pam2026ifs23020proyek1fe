package org.delcom.pam_2026_ifs23020_proyek1_fe.helper

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.delcom.pam_2026_ifs23020_proyek1_fe.BuildConfig
import java.io.File

object ToolsHelper {
    fun getSportEventImage(eventId: String, t: String = "0"): String = "${BuildConfig.BASE_URL}images/sport-events/$eventId?t=$t"
    fun getUserImage(userId: String, t: String = "0"): String = "${BuildConfig.BASE_URL}images/users/$userId?t=$t"
    fun uriToMultipart(context: Context, uri: Uri, partName: String): MultipartBody.Part {
        val file = File.createTempFile("upload", ".tmp", context.cacheDir)
        context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { out -> input.copyTo(out) } }
        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }
}
