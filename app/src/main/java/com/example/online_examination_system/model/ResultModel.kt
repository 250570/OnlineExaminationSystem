package com.example.online_examination_system.model

data class ResultModel(
    var id: String = "",
    var examId: String = "",
    var examTitle: String = "",
    var subject: String = "",
    var studentId: String = "",
    var studentEmail: String = "",
    var score: Int = 0,
    var totalMarks: Int = 0,
    var correctCount: Int = 0,
    var totalQuestions: Int = 0,
    var submittedAt: Long = 0L
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "examId" to examId,
            "examTitle" to examTitle,
            "subject" to subject,
            "studentId" to studentId,
            "studentEmail" to studentEmail,
            "score" to score,
            "totalMarks" to totalMarks,
            "correctCount" to correctCount,
            "totalQuestions" to totalQuestions,
            "submittedAt" to submittedAt
        )
    }
}
