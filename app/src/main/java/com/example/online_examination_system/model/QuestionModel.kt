package com.example.online_examination_system.model

data class QuestionModel(
    var id: String = "",
    var examId: String = "",
    var questionText: String = "",
    var optionA: String = "",
    var optionB: String = "",
    var optionC: String = "",
    var optionD: String = "",
    var correctOption: String = "A",
    var marks: Int = 1
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "examId" to examId,
            "questionText" to questionText,
            "optionA" to optionA,
            "optionB" to optionB,
            "optionC" to optionC,
            "optionD" to optionD,
            "correctOption" to correctOption,
            "marks" to marks
        )
    }
}
