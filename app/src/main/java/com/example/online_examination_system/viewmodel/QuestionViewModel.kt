package com.example.online_examination_system.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.online_examination_system.model.QuestionModel
import com.example.online_examination_system.repository.QuestionRepo

class QuestionViewModel(private val repo: QuestionRepo) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    private val _questions = MutableLiveData<List<QuestionModel>>(emptyList())
    val questions: LiveData<List<QuestionModel>> get() = _questions

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> get() = _error

    fun fetchQuestionsByExam(examId: String) {
        _loading.postValue(true)
        _error.postValue(null)
        repo.getQuestionsByExam(examId) { success, message, list ->
            _loading.postValue(false)
            if (success && list != null) {
                _questions.postValue(list)
            } else {
                _error.postValue(message)
            }
        }
    }

    fun addQuestion(question: QuestionModel, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.addQuestion(question) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun deleteQuestion(examId: String, questionId: String, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.deleteQuestion(examId, questionId) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }
}
