package com.example.online_examination_system.repository

import com.example.online_examination_system.model.QuestionModel

interface QuestionRepo {
    fun addQuestion(question: QuestionModel, callback: (Boolean, String) -> Unit)
    fun getQuestionsByExam(examId: String, callback: (Boolean, String, List<QuestionModel>?) -> Unit)
    fun deleteQuestion(examId: String, questionId: String, callback: (Boolean, String) -> Unit)
}
