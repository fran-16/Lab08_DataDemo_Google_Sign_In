package com.rezzalab.demodata.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rezzalab.demodata.data.local.entity.MediaEntity
import com.rezzalab.demodata.data.local.entity.MediaType
import com.rezzalab.demodata.data.repository.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class MediaViewModel(private val repository: MediaRepository) : ViewModel() {
    val media = repository.allMedia.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    fun newPhotoFile(): File = repository.newPhotoFile()
    fun newVideoFile(): File = repository.newVideoFile()
    fun registerPhoto(path: String) = viewModelScope.launch {
        repository.register(path, MediaType.PHOTO)
    }
    fun registerVideo(path: String) = viewModelScope.launch {
        repository.register(path, MediaType.VIDEO)
    }
    fun delete(item: MediaEntity) = viewModelScope.launch { repository.delete(item) }

    class Factory(private val repository: MediaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>) = MediaViewModel(repository) as T
    }
}
