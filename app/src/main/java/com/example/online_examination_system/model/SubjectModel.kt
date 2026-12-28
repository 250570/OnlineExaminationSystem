package com.example.online_examination_system.model

data class SubjectModel(
    var id: String = "",
    var name: String = "",
    var code: String = "",
    var description: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "name" to name,
            "code" to code,
            "description" to description
        )
    }
}
