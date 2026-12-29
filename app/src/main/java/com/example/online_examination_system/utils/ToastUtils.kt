package com.example.online_examination_system.utils

import android.content.Context
import android.widget.Toast

object ToastUtils {

    fun showShort(context: Context, message: String) {
        if (message.isNotBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    fun showLong(context: Context, message: String) {
        if (message.isNotBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    fun showResult(context: Context, success: Boolean, message: String) {
        val text = if (message.isNotBlank()) {
            message
        } else if (success) {
            "Action completed successfully"
        } else {
            "Action failed"
        }
        Toast.makeText(
            context,
            text,
            if (success) Toast.LENGTH_SHORT else Toast.LENGTH_LONG
        ).show()
    }
}
