package com.example.online_examination_system.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.online_examination_system.model.UserModel
import com.example.online_examination_system.repository.UserRepo

class UserViewModel(val repo: UserRepo) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    private val _user = MutableLiveData<UserModel?>()
    val user: LiveData<UserModel?> get() = _user

    private val _allUsers = MutableLiveData<List<UserModel>>(emptyList())
    val allUsers: LiveData<List<UserModel>> get() = _allUsers

    private val _userId = MutableLiveData<String?>()
    val userId: LiveData<String?> get() = _userId

    fun loadCurrentUserId(): String? {
        val currentId = repo.getCurrentUserId()
        _userId.value = currentId
        return currentId
    }

    fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        repo.login(email, password) { success, message ->
            _loading.postValue(false)
            if (success) {
                _userId.postValue(repo.getCurrentUserId())
            }
            callback(success, message)
        }
    }

    fun logout(callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.logout { success, message ->
            _loading.postValue(false)
            if (success) {
                _userId.postValue(null)
                _user.postValue(null)
            }
            callback(success, message)
        }
    }

    fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        repo.forgetPassword(email) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        repo.changePassword(currentPassword, newPassword) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun editProfile(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        repo.editProfile(id, model) { success, message ->
            _loading.postValue(false)
            if (success) {
                _user.postValue(model)
            }
            callback(success, message)
        }
    }

    fun createUserAccount(
        email: String,
        password: String,
        callback: (Boolean, String, String?) -> Unit
    ) {
        _loading.postValue(true)
        repo.createUserAccount(email, password) { success, message, uid ->
            _loading.postValue(false)
            callback(success, message, uid)
        }
    }

    fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        repo.addUserToDatabase(id, model) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun getAllUsers() {
        _loading.postValue(true)
        repo.getAllUsers { success, _, users ->
            _loading.postValue(false)
            if (success && users != null) {
                _allUsers.postValue(users)
            }
        }
    }

    fun deleteUser(
        id: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        repo.deleteUser(id) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun getUserById(
        id: String,
        callback: (Boolean, String, UserModel?) -> Unit = { _, _, _ -> }
    ) {
        _loading.postValue(true)
        repo.getUserById(id) { success, message, fetchedUser ->
            _loading.postValue(false)
            if (success) {
                _user.postValue(fetchedUser)
            }
            callback(success, message, fetchedUser)
        }
    }

    fun registerActiveSession(
        uid: String,
        sessionToken: String,
        callback: (Boolean) -> Unit = {}
    ) {
        repo.registerActiveSession(uid, sessionToken, callback)
    }

    fun observeActiveSession(
        uid: String,
        onSessionChanged: (String?) -> Unit
    ) {
        repo.observeActiveSession(uid, onSessionChanged)
    }
}
