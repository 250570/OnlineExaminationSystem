package com.example.online_examination_system.repository

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import java.io.InputStream
import java.util.concurrent.Executors

class ImageRepoImpl : ImageRepo {

    private val cloudinary = Cloudinary(
        ObjectUtils.asMap(
            "cloud_name", "dwy7k0m5l",
            "api_key", "123456789012345",
            "api_secret", "sample_api_secret"
        )
    )

    override fun uploadImage(
        context: Context,
        imageUri: Uri,
        callback: (Boolean, String, String?) -> Unit
    ) {
        val executor = Executors.newSingleThreadExecutor()
        val mainHandler = Handler(Looper.getMainLooper())

        executor.execute {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(imageUri)
                val fileName = getFileNameFromUri(context, imageUri)
                    ?: "upload_${System.currentTimeMillis()}"
                val response = cloudinary.uploader().upload(
                    inputStream,
                    ObjectUtils.asMap(
                        "public_id", fileName.substringBeforeLast("."),
                        "resource_type", "image"
                    )
                )
                val secureUrl = (response["secure_url"] as? String)
                    ?: (response["url"] as? String)

                mainHandler.post {
                    if (secureUrl != null) {
                        callback(true, "Image uploaded successfully", secureUrl)
                    } else {
                        callback(false, "Upload succeeded without URL", null)
                    }
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(false, e.localizedMessage ?: "Image upload failed", null)
                }
            }
        }
    }

    private fun getFileNameFromUri(context: Context, uri: Uri): String? {
        var name: String? = null
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    name = it.getString(index)
                }
            }
        }
        return name
    }
}
