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

    fun getUserById(
        id: String,
        callback: (Boolean, String, UserModel?) -> Unit
    )

    fun getCurrentUserId(): String?
}
