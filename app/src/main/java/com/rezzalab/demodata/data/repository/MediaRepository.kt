package com.rezzalab.demodata.data.repository

import com.rezzalab.demodata.data.local.FileStorageManager
import com.rezzalab.demodata.data.local.dao.MediaDao
import com.rezzalab.demodata.data.local.entity.MediaEntity
import com.rezzalab.demodata.data.local.entity.MediaType

class MediaRepository(
    private val dao: MediaDao,
    private val storage: FileStorageManager
) {
    val allMedia = dao.observeAll()
    val photoCount = dao.observePhotoCount()
    val videoCount = dao.observeVideoCount()

    fun newPhotoFile() = storage.newPhotoFile()
    fun newVideoFile() = storage.newVideoFile()

    suspend fun register(path: String, type: MediaType, durationMs: Long? = null) {
        dao.insert(
            MediaEntity(
                filePath = path,
                type = type.name,
                sizeBytes = storage.fileSize(path),
                durationMs = durationMs,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun delete(item: MediaEntity) {
        storage.deleteFile(item.filePath)
        dao.delete(item)
    }
}
