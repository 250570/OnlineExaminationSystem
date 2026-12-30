package com.example.online_examination_system.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.online_examination_system.model.ResultModel
import com.example.online_examination_system.repository.ResultRepo

class ResultViewModel(private val repo: ResultRepo) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    private val _results = MutableLiveData<List<ResultModel>>(emptyList())
    val results: LiveData<List<ResultModel>> get() = _results

    fun submitResult(result: ResultModel, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.submitResult(result) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun fetchResultsByStudent(studentId: String) {
        _loading.postValue(true)
        repo.getResultsByStudent(studentId) { success, _, list ->
            _loading.postValue(false)
            if (success && list != null) {
                _results.postValue(list)
            }
        }
    }

    fun fetchAllResults() {
        _loading.postValue(true)
        repo.getAllResults { success, _, list ->
            _loading.postValue(false)
            if (success && list != null) {
                _results.postValue(list)
            }
        }
    }
}
