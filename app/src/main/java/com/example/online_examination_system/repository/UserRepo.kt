package com.example.online_examination_system.repository

import com.example.online_examination_system.model.UserModel

interface UserRepo {
    fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    )

    fun logout(callback: (Boolean, String) -> Unit)

    fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    )

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        callback: (Boolean, String) -> Unit
    )

    fun editProfile(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    )

    fun createUserAccount(
        email: String,
        password: String,
        callback: (Boolean, String, String?) -> Unit
    )

    fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    )

    fun getAllUsers(
        callback: (Boolean, String, List<UserModel>?) -> Unit
    )

    fun deleteUser(
        id: String,
        callback: (Boolean, String) -> Unit
    )

    fun getUserById(
        id: String,
        callback: (Boolean, String, UserModel?) -> Unit
    )

    fun registerActiveSession(
        uid: String,
        sessionToken: String,
        callback: (Boolean) -> Unit
    )

    fun observeActiveSession(
        uid: String,
        onSessionChanged: (String?) -> Unit
    )

    fun getCurrentUserId(): String?
}
