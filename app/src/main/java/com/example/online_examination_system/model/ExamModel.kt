package com.example.online_examination_system.model

data class ExamModel(
    var id: String = "",
    var title: String = "",
    var subject: String = "",
    var examDate: String = "",
    var durationMinutes: Int = 60,
    var totalQuestions: Int = 20,
    var status: String = "Scheduled",
    var createdBy: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "title" to title,
            "subject" to subject,
            "examDate" to examDate,
            "durationMinutes" to durationMinutes,
            "totalQuestions" to totalQuestions,
            "status" to status,
            "createdBy" to createdBy
        )
    }
}
