package com.example.online_examination_system.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.online_examination_system.model.ExamModel
import com.example.online_examination_system.repository.ExamRepo

class ExamViewModel(private val repo: ExamRepo) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    private val _exams = MutableLiveData<List<ExamModel>>(emptyList())
    val exams: LiveData<List<ExamModel>> get() = _exams

    fun fetchAllExams() {
        _loading.postValue(true)
        repo.getAllExams { success, _, list ->
            _loading.postValue(false)
            if (success && list != null) {
                _exams.postValue(list)
            }
        }
    }

    fun addExam(exam: ExamModel, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.addExam(exam) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun updateExam(id: String, exam: ExamModel, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.updateExam(id, exam) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun deleteExam(id: String, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.deleteExam(id) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }
}
