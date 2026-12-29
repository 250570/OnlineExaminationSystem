package com.example.online_examination_system.repository

import android.content.Context
import android.net.Uri

interface ImageRepo {
    fun uploadImage(
        context: Context,
        imageUri: Uri,
        callback: (Boolean, String, String?) -> Unit
    )
}
