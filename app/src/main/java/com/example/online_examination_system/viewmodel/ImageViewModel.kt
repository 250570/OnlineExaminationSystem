package com.example.online_examination_system.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.online_examination_system.repository.ImageRepo

class ImageViewModel(private val repo: ImageRepo) : ViewModel() {

    private val _uploading = MutableLiveData(false)
    val uploading: LiveData<Boolean> get() = _uploading

    private val _imageUrl = MutableLiveData<String?>()
    val imageUrl: LiveData<String?> get() = _imageUrl

    fun uploadImage(
        context: Context,
        imageUri: Uri,
        callback: (Boolean, String, String?) -> Unit
    ) {
        _uploading.postValue(true)
        repo.uploadImage(context, imageUri) { success, message, url ->
            _uploading.postValue(false)
            if (success) {
                _imageUrl.postValue(url)
            }
            callback(success, message, url)
        }
    }
}
