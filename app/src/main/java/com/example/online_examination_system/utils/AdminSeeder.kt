package com.example.online_examination_system.utils

import android.content.Context
import android.util.Log
import com.example.online_examination_system.model.UserModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

/**
 * Seeds the single initial Admin account once (mirroring backend/src/scripts/seedAdmin.js).
 * Uses a secondary FirebaseApp so the primary auth session is never overwritten.
 */
object AdminSeeder {

    const val ADMIN_EMAIL = "admin@exam.local"
    const val ADMIN_PASSWORD = "Admin@98688#"
    const val ADMIN_FIRST_NAME = "System"
    const val ADMIN_LAST_NAME = "Administrator"

    private const val PREF_SEED = "admin_seed_prefs"
    private const val KEY_SEEDED = "admin_seeded"
    private const val SEEDER_APP_NAME = "AdminSeederApp"

    fun seedOnce(context: Context, onComplete: (Boolean, String) -> Unit = { _, _ -> }) {
        val prefs = context.getSharedPreferences(PREF_SEED, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_SEEDED, false)) {
            onComplete(true, "Admin already seeded")
            return
        }

        try {
            val defaultApp = FirebaseApp.getInstance()
            val secondaryApp = FirebaseApp.getApps(context)
                .firstOrNull { it.name == SEEDER_APP_NAME }
                ?: FirebaseApp.initializeApp(context, defaultApp.options, SEEDER_APP_NAME)

            val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)
            secondaryAuth.createUserWithEmailAndPassword(ADMIN_EMAIL, ADMIN_PASSWORD)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = secondaryAuth.currentUser?.uid ?: ""
                        saveAdminProfile(uid) {
                            secondaryAuth.signOut()
                            prefs.edit().putBoolean(KEY_SEEDED, true).apply()
                            onComplete(true, "Initial Admin created ($ADMIN_EMAIL)")
                        }
                    } else {
                        val msg = task.exception?.localizedMessage ?: ""
                        if (msg.contains("already in use", ignoreCase = true)) {
                            prefs.edit().putBoolean(KEY_SEEDED, true).apply()
                            onComplete(true, "Admin already exists")
                        } else {
                            Log.w("AdminSeeder", "Seed skipped: $msg")
                            onComplete(false, msg)
                        }
                    }
                }
        } catch (e: Exception) {
            Log.w("AdminSeeder", "Seed error: ${e.localizedMessage}")
            onComplete(false, e.localizedMessage ?: "Seed failed")
        }
    }

    private fun saveAdminProfile(uid: String, onDone: () -> Unit) {
        if (uid.isBlank()) {
            onDone()
            return
        }
        val adminUser = UserModel(
            id = uid,
            firstName = ADMIN_FIRST_NAME,
            lastName = ADMIN_LAST_NAME,
            email = ADMIN_EMAIL,
            role = "Admin",
            acceptedTerms = true
        )
        FirebaseDatabase.getInstance()
            .getReference("users")
            .child(uid)
            .setValue(adminUser)
            .addOnCompleteListener { onDone() }
    }
}
