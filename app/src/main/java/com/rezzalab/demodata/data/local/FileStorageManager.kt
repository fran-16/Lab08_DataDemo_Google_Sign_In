package com.rezzalab.demodata.data.local

import android.content.Context
import java.io.File

class FileStorageManager(context: Context) {
    private val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
    private val videosDir = File(context.filesDir, "videos").apply { mkdirs() }
    private val audiosDir = File(context.filesDir, "audios").apply { mkdirs() }

    fun newPhotoFile() = File(photosDir, "photo_${System.currentTimeMillis()}.jpg")
    fun newVideoFile() = File(videosDir, "video_${System.currentTimeMillis()}.mp4")
    fun newAudioFile() = File(audiosDir, "audio_${System.currentTimeMillis()}.m4a")
    fun deleteFile(path: String) = File(path).takeIf(File::exists)?.delete() ?: false
    fun fileSize(path: String) = File(path).length()
}
