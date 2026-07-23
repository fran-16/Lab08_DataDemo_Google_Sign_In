package com.rezzalab.demodata.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.rezzalab.demodata.data.local.entity.MediaType
import com.rezzalab.demodata.ui.viewmodel.MediaViewModel
import java.io.File

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MediaScreen(viewModel: MediaViewModel) {
    val context = LocalContext.current
    val media by viewModel.media.collectAsStateWithLifecycle()
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    var pendingPath by remember { mutableStateOf<String?>(null) }

    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) {
        pendingPath?.let { path -> if (it) viewModel.registerPhoto(path) else File(path).delete() }
    }
    val videoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CaptureVideo()) {
        pendingPath?.let { path -> if (it) viewModel.registerVideo(path) else File(path).delete() }
    }

    fun uri(file: File) = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (!cameraPermission.status.isGranted) cameraPermission.launchPermissionRequest()
                else viewModel.newPhotoFile().also { pendingPath = it.absolutePath; photoLauncher.launch(uri(it)) }
            }, modifier = Modifier.weight(1f)) { Text("Tomar foto") }
            Button(onClick = {
                if (!cameraPermission.status.isGranted) cameraPermission.launchPermissionRequest()
                else viewModel.newVideoFile().also { pendingPath = it.absolutePath; videoLauncher.launch(uri(it)) }
            }, modifier = Modifier.weight(1f)) { Text("Grabar video") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(media, key = { it.id }) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = File(item.filePath),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.height(72.dp).weight(1f)
                        )
                        Column(Modifier.weight(2f).padding(horizontal = 12.dp)) {
                            Text(item.type, style = MaterialTheme.typography.titleMedium)
                            Text("${item.sizeBytes / 1024} KB")
                            Text(if (item.type == MediaType.PHOTO.name) "Fotografía" else "Video")
                        }
                        IconButton(onClick = { viewModel.delete(item) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                }
            }
        }
    }
}
