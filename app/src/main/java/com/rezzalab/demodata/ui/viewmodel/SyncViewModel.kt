package com.rezzalab.demodata.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rezzalab.demodata.data.repository.AudioRepository
import com.rezzalab.demodata.data.repository.GpsRepository
import com.rezzalab.demodata.data.repository.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SyncCounts(
    val google: Int = 0,
    val sensors: Int = 0,
    val photos: Int = 0,
    val videos: Int = 0,
    val audios: Int = 0
) {
    val total get() = google + sensors + photos + videos + audios
}

class SyncViewModel(
    gps: GpsRepository,
    media: MediaRepository,
    audio: AudioRepository
) : ViewModel() {
    val counts = combine(
        gps.googleCount, gps.sensorsCount, media.photoCount, media.videoCount, audio.count
    ) { values ->
        SyncCounts(values[0], values[1], values[2], values[3], values[4])
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SyncCounts())

    class Factory(
        private val gps: GpsRepository,
        private val media: MediaRepository,
        private val audio: AudioRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>) =
            SyncViewModel(gps, media, audio) as T
    }
}
