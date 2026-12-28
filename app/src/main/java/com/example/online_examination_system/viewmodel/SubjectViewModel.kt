package com.example.online_examination_system.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.online_examination_system.model.SubjectModel
import com.example.online_examination_system.repository.SubjectRepo

class SubjectViewModel(private val repo: SubjectRepo) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    private val _subjects = MutableLiveData<List<SubjectModel>>(emptyList())
    val subjects: LiveData<List<SubjectModel>> get() = _subjects

    fun fetchAllSubjects() {
        _loading.postValue(true)
        repo.getAllSubjects { success, _, list ->
            _loading.postValue(false)
            if (success && list != null) {
                _subjects.postValue(list)
            }
        }
    }

    fun addSubject(subject: SubjectModel, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.addSubject(subject) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun updateSubject(id: String, subject: SubjectModel, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.updateSubject(id, subject) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun deleteSubject(id: String, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.deleteSubject(id) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }
}
