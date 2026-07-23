package com.rezzalab.demodata.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rezzalab.demodata.DemoDataApp
import com.rezzalab.demodata.data.local.entity.AudioEntity
import com.rezzalab.demodata.data.local.entity.GpsGoogleEntity
import com.rezzalab.demodata.data.local.entity.GpsSensorsEntity
import com.rezzalab.demodata.data.local.entity.MediaEntity
import com.rezzalab.demodata.data.local.entity.MediaType
import com.rezzalab.demodata.ui.viewmodel.SessionViewModel
import com.rezzalab.demodata.ui.viewmodel.SyncViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed class ProfileViewState {
    object Menu : ProfileViewState()
    object MyProfile : ProfileViewState()
    object Records : ProfileViewState()
    object Sync : ProfileViewState()
    object Notifications : ProfileViewState()
    object Settings : ProfileViewState()
}

private enum class RecordsSource(val label: String) {
    All("Todo"),
    Local("Local"),
    Remote("Nube")
}

private enum class RecordsCategory(val label: String) {
    All("Todos"),
    Gnss("GNSS"),
    Photos("Fotos"),
    Videos("Videos"),
    Audios("Audios")
}

private sealed class ActivityItem {
    abstract val id: Long
    abstract val timestamp: Long
    abstract val isRemote: Boolean

    data class Google(
        val data: GpsGoogleEntity,
        override val isRemote: Boolean = false
    ) : ActivityItem() {
        override val id = data.id
        override val timestamp = data.timestamp
    }

    data class Sensor(
        val data: GpsSensorsEntity,
        override val isRemote: Boolean = false
    ) : ActivityItem() {
        override val id = data.id
        override val timestamp = data.timestamp
    }

    data class Media(
        val data: MediaEntity,
        override val isRemote: Boolean = false
    ) : ActivityItem() {
        override val id = data.id
        override val timestamp = data.timestamp
    }

    data class Audio(
        val data: AudioEntity,
        override val isRemote: Boolean = false
    ) : ActivityItem() {
        override val id = data.id
        override val timestamp = data.timestamp
    }
}

private data class ProfileOption(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val target: ProfileViewState
)

@Composable
fun ProfileScreen(
    sessionVm: SessionViewModel,
    syncViewModel: SyncViewModel,
    onLogout: () -> Unit
) {
    var viewState by remember { mutableStateOf<ProfileViewState>(ProfileViewState.Menu) }

    when (viewState) {
        ProfileViewState.Menu -> ProfileMenu(
            sessionVm = sessionVm,
            onNavigate = { viewState = it },
            onLogout = onLogout
        )

        ProfileViewState.MyProfile -> MyProfileScreen(
            sessionVm = sessionVm,
            onBack = { viewState = ProfileViewState.Menu }
        )

        ProfileViewState.Records -> RecordsExplorerScreen(
            onBack = { viewState = ProfileViewState.Menu }
        )

        ProfileViewState.Sync -> NestedScreen(
            title = "Sincronizacion",
            onBack = { viewState = ProfileViewState.Menu }
        ) {
            SyncScreen(syncViewModel)
        }

        ProfileViewState.Notifications -> NestedScreen(
            title = "Notificaciones",
            onBack = { viewState = ProfileViewState.Menu }
        ) {
            NotificationsScreen()
        }

        ProfileViewState.Settings -> SettingsScreen(
            sessionVm = sessionVm,
            onBack = { viewState = ProfileViewState.Menu }
        )
    }
}

@Composable
private fun ProfileMenu(
    sessionVm: SessionViewModel,
    onNavigate: (ProfileViewState) -> Unit,
    onLogout: () -> Unit
) {
    val username by sessionVm.username.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }
    val options = remember {
        listOf(
            ProfileOption("Mis datos", "Cuenta y dispositivo", Icons.Default.Person, ProfileViewState.MyProfile),
            ProfileOption("Registros", "Explorador local y nube", Icons.Default.Receipt, ProfileViewState.Records),
            ProfileOption("Sincronizacion", "Resumen local para envio", Icons.Default.Sync, ProfileViewState.Sync),
            ProfileOption("Notificaciones", "Programar avisos", Icons.Default.Notifications, ProfileViewState.Notifications),
            ProfileOption("Preferencias", "Tema visual", Icons.Default.Settings, ProfileViewState.Settings)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Perfil: ${username ?: "sin sesion"}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        options.forEach { option ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(option.target) }
            ) {
                ListItem(
                    headlineContent = { Text(option.title, fontWeight = FontWeight.SemiBold) },
                    supportingContent = { Text(option.description) },
                    leadingContent = { Icon(option.icon, contentDescription = null) }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        TextButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesion", color = MaterialTheme.colorScheme.error)
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Confirmar cierre de sesion") },
            text = { Text("Volveras a la pantalla de login. Tus datos locales se conservan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Si, cerrar sesion", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun MyProfileScreen(
    sessionVm: SessionViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val username by sessionVm.username.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BackTitle("Mis datos", onBack)
        MetadataRow("Email", username ?: "N/A")
        MetadataRow("Android ID", sessionVm.getDeviceId())
        MetadataRow("Directorio interno", context.filesDir.absolutePath)
    }
}

@Composable
private fun SettingsScreen(
    sessionVm: SessionViewModel,
    onBack: () -> Unit
) {
    val darkPref by sessionVm.isDarkMode.collectAsStateWithLifecycle()
    val dark = darkPref ?: isSystemInDarkTheme()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BackTitle("Preferencias", onBack)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Modo oscuro", modifier = Modifier.weight(1f))
            Switch(checked = dark, onCheckedChange = sessionVm::setDarkMode)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordsExplorerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as DemoDataApp
    val google by app.gpsRepository.googlePoints.collectAsStateWithLifecycle(emptyList())
    val sensors by app.gpsRepository.sensorsPoints.collectAsStateWithLifecycle(emptyList())
    val media by app.mediaRepository.allMedia.collectAsStateWithLifecycle(emptyList())
    val audios by app.audioRepository.allAudios.collectAsStateWithLifecycle(emptyList())
    var localItems by remember { mutableStateOf<List<ActivityItem>>(emptyList()) }
    var detail by remember { mutableStateOf<ActivityItem?>(null) }
    var source by remember { mutableStateOf(RecordsSource.All) }
    var category by remember { mutableStateOf(RecordsCategory.All) }

    LaunchedEffect(google, sensors, media, audios) {
        localItems = withContext(Dispatchers.Default) {
            buildList {
                addAll(google.map { ActivityItem.Google(it) })
                addAll(sensors.map { ActivityItem.Sensor(it) })
                addAll(media.map { ActivityItem.Media(it) })
                addAll(audios.map { ActivityItem.Audio(it) })
            }
        }
    }

    val remoteItems = remember {
        listOf<ActivityItem>(
            ActivityItem.Google(
                GpsGoogleEntity(id = 999, latitude = -12.056, longitude = -77.084, accuracy = 4.5f, timestamp = System.currentTimeMillis() - 86_400_000),
                isRemote = true
            ),
            ActivityItem.Media(
                MediaEntity(id = 888, filePath = "cloud://demo/photo_888.jpg", type = MediaType.PHOTO.name, sizeBytes = 1_245_000, timestamp = System.currentTimeMillis() - 172_800_000),
                isRemote = true
            ),
            ActivityItem.Audio(
                AudioEntity(id = 777, filePath = "cloud://demo/audio_777.m4a", durationMs = 18_000, sizeBytes = 512_000, format = "m4a", timestamp = System.currentTimeMillis() - 259_200_000),
                isRemote = true
            )
        )
    }

    val filtered = remember(localItems, remoteItems, source, category) {
        (localItems + remoteItems)
            .filter { item ->
                when (source) {
                    RecordsSource.All -> true
                    RecordsSource.Local -> !item.isRemote
                    RecordsSource.Remote -> item.isRemote
                }
            }
            .filter { item ->
                when (category) {
                    RecordsCategory.All -> true
                    RecordsCategory.Gnss -> item is ActivityItem.Google || item is ActivityItem.Sensor
                    RecordsCategory.Photos -> item is ActivityItem.Media && item.data.type == MediaType.PHOTO.name
                    RecordsCategory.Videos -> item is ActivityItem.Media && item.data.type == MediaType.VIDEO.name
                    RecordsCategory.Audios -> item is ActivityItem.Audio
                }
            }
            .sortedByDescending { it.timestamp }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BackTitle("Registros", onBack)

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            RecordsSource.entries.forEachIndexed { index, item ->
                SegmentedButton(
                    selected = source == item,
                    onClick = { source = item },
                    shape = SegmentedButtonDefaults.itemShape(index, RecordsSource.entries.size)
                ) {
                    Text(item.label)
                }
            }
        }

        ScrollableTabRow(selectedTabIndex = RecordsCategory.entries.indexOf(category)) {
            RecordsCategory.entries.forEach { item ->
                Tab(
                    selected = category == item,
                    onClick = { category = item },
                    text = { Text(item.label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { "${it::class.simpleName}-${it.id}-${it.isRemote}" }) { item ->
                ActivityRow(item = item, onClick = { detail = item })
            }
        }
    }

    detail?.let { item ->
        AlertDialog(
            onDismissRequest = { detail = null },
            title = { Text(label(item)) },
            text = { Text(details(item)) },
            confirmButton = {
                Row {
                    if (!item.isRemote && (item is ActivityItem.Media || item is ActivityItem.Audio)) {
                        TextButton(onClick = {
                            val path = if (item is ActivityItem.Media) item.data.filePath else (item as ActivityItem.Audio).data.filePath
                            val mime = when {
                                item is ActivityItem.Audio -> "audio/*"
                                (item as ActivityItem.Media).data.type == MediaType.PHOTO.name -> "image/*"
                                else -> "video/*"
                            }
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(path))
                            context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                        }) {
                            Text("Abrir")
                        }
                    }
                    TextButton(onClick = { detail = null }) {
                        Text("Cerrar")
                    }
                }
            }
        )
    }
}

@Composable
private fun NestedScreen(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
            }
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider()
        content()
    }
}

@Composable
private fun BackTitle(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
        }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MetadataRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ActivityRow(item: ActivityItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label(item), fontWeight = FontWeight.SemiBold)
                Text(formatTimestamp(item.timestamp), style = MaterialTheme.typography.bodySmall)
            }
            if (item.isRemote) {
                AssistChip(
                    onClick = {},
                    label = { Text("Cloud") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Cloud,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                )
            } else {
                FilterChip(
                    selected = true,
                    onClick = {},
                    label = { Text("Local") }
                )
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    return SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
}

private fun label(item: ActivityItem) = when (item) {
    is ActivityItem.Google -> "GNSS Google"
    is ActivityItem.Sensor -> "GNSS Sensor"
    is ActivityItem.Media -> if (item.data.type == MediaType.PHOTO.name) "Foto" else "Video"
    is ActivityItem.Audio -> "Audio"
}

private fun details(item: ActivityItem) = when (item) {
    is ActivityItem.Google -> "Lat: ${item.data.latitude}\nLon: ${item.data.longitude}\nPrecision: +/-${item.data.accuracy}m"
    is ActivityItem.Sensor -> "Lat: ${item.data.latitude}\nLon: ${item.data.longitude}\nAltitud: ${item.data.altitude}\nProveedor: ${item.data.provider}"
    is ActivityItem.Media -> "Ruta: ${item.data.filePath}\nTamano: ${item.data.sizeBytes / 1024} KB\nFuente: ${if (item.isRemote) "Nube" else "Local"}"
    is ActivityItem.Audio -> "Ruta: ${item.data.filePath}\nDuracion: ${item.data.durationMs / 1000}s\nFuente: ${if (item.isRemote) "Nube" else "Local"}"
}
