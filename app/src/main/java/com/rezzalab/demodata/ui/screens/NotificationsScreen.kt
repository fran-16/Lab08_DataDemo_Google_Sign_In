package com.rezzalab.demodata.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.rezzalab.demodata.workers.DelayedNotificationWorker
import java.util.concurrent.TimeUnit

@Composable
fun NotificationsScreen() {
    val context = LocalContext.current
    var message by remember { mutableStateOf("Recordatorio del Laboratorio 5") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Programa una notificación que aparecerá en 10 segundos.")
        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Mensaje") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
        )
        Button(onClick = {
            val request = OneTimeWorkRequestBuilder<DelayedNotificationWorker>()
                .setInitialDelay(10, TimeUnit.SECONDS)
                .setInputData(workDataOf("input_message" to message))
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }, modifier = Modifier.fillMaxWidth()) { Text("Programar notificación") }
    }
}
