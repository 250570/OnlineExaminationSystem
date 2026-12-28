package com.example.online_examination_system.repository

import com.example.online_examination_system.model.ExamModel

interface ExamRepo {
    fun addExam(exam: ExamModel, callback: (Boolean, String) -> Unit)
    fun getAllExams(callback: (Boolean, String, List<ExamModel>?) -> Unit)
    fun updateExam(id: String, exam: ExamModel, callback: (Boolean, String) -> Unit)
    fun deleteExam(id: String, callback: (Boolean, String) -> Unit)
}
