package com.rezzalab.demodata.services

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.rezzalab.demodata.DemoDataApp
import com.rezzalab.demodata.data.local.entity.GpsGoogleEntity
import com.rezzalab.demodata.data.local.entity.GpsSensorsEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class GpsCaptureService : Service() {

    companion object {
        private const val INTERVAL_MS = 5_000L
        private const val SENSOR_TIMEOUT_MS = 5_000L
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "gps_capture_channel"
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var captureJob: Job? = null

    private val gpsRepo by lazy { (application as DemoDataApp).gpsRepository }

    private val fusedClient by lazy {
        LocationServices.getFusedLocationProviderClient(applicationContext)
    }

    private val locationManager by lazy {
        getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (captureJob == null) {
            captureJob = scope.launch {
                while (isActive) {
                    val captureStartedAt = SystemClock.elapsedRealtime()
                    performCaptures()
                    val elapsed = SystemClock.elapsedRealtime() - captureStartedAt
                    delay((INTERVAL_MS - elapsed).coerceAtLeast(0L))
                }
            }
        }
        return START_STICKY
    }

    private suspend fun performCaptures() {
        if (
            ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val now = System.currentTimeMillis()

        try {
            val loc = fusedClient
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .await()

            loc?.let {
                gpsRepo.saveGooglePoint(
                    GpsGoogleEntity(
                        latitude = it.latitude,
                        longitude = it.longitude,
                        accuracy = it.accuracy,
                        speed = if (it.hasSpeed()) it.speed else null,
                        bearing = if (it.hasBearing()) it.bearing else null,
                        timestamp = now
                    )
                )
            }
        } catch (e: Exception) {
        }

        try {
            val sensorLoc = withTimeoutOrNull(SENSOR_TIMEOUT_MS) {
                getRawGpsLocation()
            }

            gpsRepo.saveSensorsPoint(
                GpsSensorsEntity(
                    latitude = sensorLoc?.latitude,
                    longitude = sensorLoc?.longitude,
                    provider = LocationManager.GPS_PROVIDER,
                    altitude = if (sensorLoc?.hasAltitude() == true) sensorLoc.altitude else null,
                    satellites = sensorLoc?.extras?.getInt("satellites")?.takeIf { it > 0 },
                    timestamp = now
                )
            )
        } catch (e: Exception) {
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getRawGpsLocation(): Location? =
        suspendCancellableCoroutine { continuation ->
            lateinit var listener: android.location.LocationListener
            listener = android.location.LocationListener { location ->
                locationManager.removeUpdates(listener)
                if (continuation.isActive) continuation.resume(location, null)
            }

            try {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    0L,
                    0f,
                    listener,
                    mainLooper
                )
            } catch (e: Exception) {
                if (continuation.isActive) {
                    continuation.resumeWith(Result.failure(e))
                }
            }

            continuation.invokeOnCancellation {
                locationManager.removeUpdates(listener)
            }
        }

    override fun onDestroy() {
        super.onDestroy()
        captureJob?.cancel()
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Captura GNSS Activa")
            .setContentText("Registrando coordenadas en paralelo cada 5s...")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Servicio GNSS",
                NotificationManager.IMPORTANCE_LOW
            )

            getSystemService(NotificationManager::class.java)
                ?.createNotificationChannel(channel)
        }
    }
}
