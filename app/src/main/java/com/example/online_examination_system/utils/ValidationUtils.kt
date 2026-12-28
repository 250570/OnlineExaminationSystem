package com.example.online_examination_system.utils

object ValidationUtils {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isValidEmail(email: String): Boolean {
        return EMAIL_REGEX.matches(email.trim())
    }

    fun validateLogin(email: String, password: String): String? {
        if (email.isBlank()) return "Please enter your email"
        if (!isValidEmail(email)) return "Please enter a valid email address"
        if (password.isBlank()) return "Please enter your password"
        if (password.length < 6) return "Password must be at least 6 characters"
        return null
    }

    fun validateManagedUser(
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): String? {
        if (firstName.isBlank()) return "Please enter first name"
        if (lastName.isBlank()) return "Please enter last name"
        if (email.isBlank()) return "Please enter email"
        if (!isValidEmail(email)) return "Please enter a valid email address"
        if (password.length < 6) return "Password must be at least 6 characters"
        return null
    }
}
