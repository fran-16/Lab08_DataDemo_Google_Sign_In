package com.rezzalab.demodata.util

import android.media.MediaRecorder
import java.io.File

class AudioRecorderManager {
    private var recorder: MediaRecorder? = null

    fun start(file: File) {
        @Suppress("DEPRECATION")
        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
    }

    fun stop() {
        try {
            recorder?.stop()
        } finally {
            recorder?.release()
            recorder = null
        }
    }

    fun release() {
        recorder?.release()
        recorder = null
    }
}
