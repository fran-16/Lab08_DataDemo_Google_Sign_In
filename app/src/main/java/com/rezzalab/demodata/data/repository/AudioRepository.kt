package com.rezzalab.demodata.data.repository

import com.rezzalab.demodata.data.local.FileStorageManager
import com.rezzalab.demodata.data.local.dao.AudioDao
import com.rezzalab.demodata.data.local.entity.AudioEntity

class AudioRepository(
    private val dao: AudioDao,
    private val storage: FileStorageManager
) {
    val allAudios = dao.observeAll()
    val count = dao.observeCount()

    fun newAudioFile() = storage.newAudioFile()

    suspend fun register(path: String, durationMs: Long) {
        dao.insert(
            AudioEntity(
                filePath = path,
                durationMs = durationMs,
                sizeBytes = storage.fileSize(path),
                format = "M4A",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun delete(item: AudioEntity) {
        storage.deleteFile(item.filePath)
        dao.delete(item)
    }
}
