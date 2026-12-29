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

    fun validateProfileUpdate(
        firstName: String,
        lastName: String,
        email: String
    ): String? {
        if (firstName.isBlank() || lastName.isBlank()) return "Please enter first and last name"
        if (!isValidEmail(email)) return "Please enter a valid email address"
        return null
    }

    fun validateChangePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): String? {
        if (currentPassword.isBlank()) return "Please enter your current password"
        if (newPassword.length < 6) return "New password must be at least 6 characters"
        if (newPassword != confirmPassword) return "Passwords do not match"
        return null
    }

    fun validateSubject(name: String, code: String): String? {
        if (name.isBlank()) return "Please enter subject name"
        if (code.isBlank()) return "Please enter subject code"
        return null
    }

    fun validateExam(
        title: String,
        examDate: String,
        durationText: String,
        questionsText: String
    ): String? {
        if (title.isBlank()) return "Please enter an exam title"
        if (examDate.isBlank()) return "Please select an exam date"
        val duration = durationText.toIntOrNull()
        if (duration == null || duration <= 0) return "Duration must be greater than 0 minutes"
        val questions = questionsText.toIntOrNull()
        if (questions == null || questions <= 0) return "Total questions must be greater than 0"
        return null
    }

    fun validateQuestion(
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        marksText: String
    ): String? {
        if (questionText.isBlank()) return "Please enter the question text"
        if (optionA.isBlank() || optionB.isBlank() || optionC.isBlank() || optionD.isBlank()) {
            return "Please fill all four options"
        }
        val marks = marksText.toIntOrNull()
        if (marks == null || marks <= 0) return "Marks must be greater than 0"
        return null
    }
}
