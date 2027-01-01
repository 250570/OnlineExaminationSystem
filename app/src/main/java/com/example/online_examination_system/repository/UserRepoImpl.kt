package com.example.online_examination_system.repository

import com.example.online_examination_system.model.UserModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class UserRepoImpl : UserRepo {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val ref: DatabaseReference = FirebaseDatabase.getInstance().getReference("users")

    override fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Login successful")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Login failed")
                }
            }
    }

    override fun logout(callback: (Boolean, String) -> Unit) {
        try {
            auth.signOut()
            callback(true, "Logged out successfully")
        } catch (e: Exception) {
            callback(false, e.localizedMessage ?: "Logout failed")
        }
    }

    override fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        auth.sendPasswordResetEmail(email.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Password reset email sent to ${email.trim()}")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to send reset email")
                }
            }
    }

    override fun changePassword(
        currentPassword: String,
        newPassword: String,
        callback: (Boolean, String) -> Unit
    ) {
        val currentUser = auth.currentUser
        val email = currentUser?.email
        if (currentUser == null || email.isNullOrBlank()) {
            callback(false, "No signed-in user found")
            return
        }
        val credential = EmailAuthProvider.getCredential(email, currentPassword)
        currentUser.reauthenticate(credential)
            .addOnCompleteListener { reauthTask ->
                if (reauthTask.isSuccessful) {
                    currentUser.updatePassword(newPassword)
                        .addOnCompleteListener { updateTask ->
                            if (updateTask.isSuccessful) {
                                callback(true, "Password updated successfully")
                            } else {
                                callback(
                                    false,
                                    updateTask.exception?.localizedMessage ?: "Failed to update password"
                                )
                            }
                        }
                } else {
                    callback(
                        false,
                        reauthTask.exception?.localizedMessage ?: "Current password is incorrect"
                    )
                }
            }
    }

    override fun editProfile(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).updateChildren(model.toMap())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Profile updated")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Update failed")
                }
            }
    }

    override fun createUserAccount(
        email: String,
        password: String,
        callback: (Boolean, String, String?) -> Unit
    ) {
        try {
            val defaultApp = FirebaseApp.getInstance()
            val context = defaultApp.applicationContext
            val secondaryApp = FirebaseApp.getApps(context)
                .firstOrNull { it.name == "UserProvisionerApp" }
                ?: FirebaseApp.initializeApp(context, defaultApp.options, "UserProvisionerApp")

            val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)
            secondaryAuth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = secondaryAuth.currentUser?.uid
                        secondaryAuth.signOut()
                        callback(true, "User account created", uid)
                    } else {
                        callback(
                            false,
                            task.exception?.localizedMessage ?: "Account creation failed",
                            null
                        )
                    }
                }
        } catch (e: Exception) {
            callback(false, e.localizedMessage ?: "Account creation failed", null)
        }
    }

    override fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).setValue(model)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "User profile saved")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to save user")
                }
            }
    }

    override fun getAllUsers(callback: (Boolean, String, List<UserModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val users = mutableListOf<UserModel>()
                for (child in snapshot.children) {
                    child.getValue(UserModel::class.java)?.let { users.add(it) }
                }
                callback(true, "Users fetched", users)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun deleteUser(
        id: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).removeValue()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "User deleted")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Delete failed")
                }
            }
    }

    override fun getUserById(
        id: String,
        callback: (Boolean, String, UserModel?) -> Unit
    ) {
        ref.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val user = snapshot.getValue(UserModel::class.java)
                    callback(true, "User fetched", user)
                } else {
                    callback(false, "User not found", null)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun registerActiveSession(
        uid: String,
        sessionToken: String,
        callback: (Boolean) -> Unit
    ) {
        ref.child(uid).child("activeSessionId").setValue(sessionToken)
            .addOnCompleteListener { task ->
                callback(task.isSuccessful)
            }
    }

    override fun observeActiveSession(
        uid: String,
        onSessionChanged: (String?) -> Unit
    ) {
        ref.child(uid).child("activeSessionId")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    onSessionChanged(snapshot.getValue(String::class.java))
                }

                override fun onCancelled(error: DatabaseError) {
                    // Ignore listener cancellation
                }
            })
    }

    override fun getCurrentUserId(): String? = auth.currentUser?.uid
}
