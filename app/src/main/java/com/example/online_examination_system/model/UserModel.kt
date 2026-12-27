package com.example.online_examination_system.model

data class UserModel(
    var id: String = "",
    var firstName: String = "",
    var lastName: String = "",
    var email: String = "",
    var role: String = "Student",
    var status: String = "Active",
    var profileImageUrl: String = "",
    var acceptedTerms: Boolean = false
) {
    fun fullName(): String = "$firstName $lastName".trim()

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "firstName" to firstName,
            "lastName" to lastName,
            "email" to email,
            "role" to role,
            "status" to status,
            "profileImageUrl" to profileImageUrl,
            "acceptedTerms" to acceptedTerms
        )
    }
}
