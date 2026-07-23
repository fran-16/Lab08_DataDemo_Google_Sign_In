package com.rezzalab.demodata.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rezzalab.demodata.ui.viewmodel.SyncViewModel

@Composable
fun SyncScreen(viewModel: SyncViewModel) {
    val counts by viewModel.counts.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Resumen local para futura sincronización")
        listOf(
            "GNSS Google" to counts.google,
            "GNSS Sensor" to counts.sensors,
            "Fotos" to counts.photos,
            "Videos" to counts.videos,
            "Audios" to counts.audios,
            "Total" to counts.total
        ).forEach { (label, count) ->
            Card(Modifier.fillMaxWidth()) {
                Text("$label: $count", Modifier.padding(16.dp))
            }
        }
    }
}
