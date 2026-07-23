package com.rezzalab.demodata.ui.screens

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.rezzalab.demodata.ui.viewmodel.AudioViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun AudioScreen(viewModel: AudioViewModel) {
    val permission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    val recording by viewModel.isRecording.collectAsStateWithLifecycle()
    val seconds by viewModel.elapsedSeconds.collectAsStateWithLifecycle()
    val audios by viewModel.audios.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("%02d:%02d".format(seconds / 60, seconds % 60), fontFamily = FontFamily.Monospace)
                Button(onClick = {
                    if (recording) viewModel.stopRecording()
                    else if (permission.status.isGranted) viewModel.startRecording()
                    else permission.launchPermissionRequest()
                }) { Text(if (recording) "Detener grabación" else "Iniciar grabación") }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(audios, key = { it.id }) { audio ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Audio ${audio.id}")
                            Text("${audio.durationMs / 1000}s · ${audio.sizeBytes / 1024} KB · ${audio.format}")
                        }
                        IconButton(onClick = { viewModel.delete(audio) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                }
            }
        }
    }
}
