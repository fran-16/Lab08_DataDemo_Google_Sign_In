package com.rezzalab.demodata

import android.app.Application
import com.rezzalab.demodata.data.local.DemoDataDatabase
import com.rezzalab.demodata.data.local.FileStorageManager
import com.rezzalab.demodata.data.repository.AudioRepository
import com.rezzalab.demodata.data.repository.GpsRepository
import com.rezzalab.demodata.data.repository.MediaRepository
import com.rezzalab.demodata.data.session.SessionManager

class DemoDataApp : Application() {

    val database by lazy { DemoDataDatabase.getInstance(this) }
    val fileStorage by lazy { FileStorageManager(this) }

    val gpsRepository by lazy {
        GpsRepository(
            database.gpsGoogleDao(),
            database.gpsSensorsDao()
        )
    }

    val sessionManager by lazy {
        SessionManager(this)
    }

    val mediaRepository by lazy {
        MediaRepository(database.mediaDao(), fileStorage)
    }

    val audioRepository by lazy {
        AudioRepository(database.audioDao(), fileStorage)
    }
}
