package com.rezzalab.demodata.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rezzalab.demodata.data.local.entity.AudioEntity
import com.rezzalab.demodata.data.repository.AudioRepository
import com.rezzalab.demodata.util.AudioRecorderManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class AudioViewModel(private val repository: AudioRepository) : ViewModel() {
    private val recorder = AudioRecorderManager()
    private var currentFile: File? = null
    private var timerJob: Job? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording = _isRecording.asStateFlow()
    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds = _elapsedSeconds.asStateFlow()
    val audios = repository.allAudios.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    fun startRecording() {
        if (_isRecording.value) return
        currentFile = repository.newAudioFile()
        recorder.start(currentFile!!)
        _isRecording.value = true
        _elapsedSeconds.value = 0
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000)
                _elapsedSeconds.value++
            }
        }
    }

    fun stopRecording() {
        if (!_isRecording.value) return
        recorder.stop()
        timerJob?.cancel()
        _isRecording.value = false
        val duration = _elapsedSeconds.value * 1_000L
        val file = currentFile ?: return
        viewModelScope.launch {
            if (duration >= 1_000) repository.register(file.absolutePath, duration)
            else file.delete()
        }
    }

    fun delete(item: AudioEntity) = viewModelScope.launch { repository.delete(item) }

    override fun onCleared() {
        recorder.release()
    }

    class Factory(private val repository: AudioRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>) = AudioViewModel(repository) as T
    }
}
