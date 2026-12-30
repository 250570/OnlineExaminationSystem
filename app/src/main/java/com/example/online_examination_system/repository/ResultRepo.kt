package com.example.online_examination_system.repository

import com.example.online_examination_system.model.ResultModel

interface ResultRepo {
    fun submitResult(result: ResultModel, callback: (Boolean, String) -> Unit)
    fun getResultsByStudent(studentId: String, callback: (Boolean, String, List<ResultModel>?) -> Unit)
    fun getAllResults(callback: (Boolean, String, List<ResultModel>?) -> Unit)
}
