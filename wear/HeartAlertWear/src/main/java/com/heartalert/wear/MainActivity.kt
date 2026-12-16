package com.heartalert.wear

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import androidx.health.services.client.HealthServices
import androidx.health.services.client.ExerciseClient
import androidx.health.services.client.ExerciseUpdateCallback
import androidx.health.services.client.data.*
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.launch
import kotlinx.coroutines.guava.await
import java.time.Instant

class MainActivity : ComponentActivity() {
    private lateinit var exerciseClient: ExerciseClient
    private var active = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        exerciseClient = HealthServices.getClient(this).exerciseClient
        val permissions = arrayOf(Manifest.permission.BODY_SENSORS, Manifest.permission.ACTIVITY_RECOGNITION)
        if (permissions.any { ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }) {
            ActivityCompat.requestPermissions(this, permissions, 71)
        } else startFootballSession()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 71 && grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            startFootballSession()
        }
    }

    private fun startFootballSession() {
        lifecycleScope.launch {
            try {
                val capabilities = exerciseClient.getCapabilitiesAsync().await()
                val typeCapabilities = capabilities.getExerciseTypeCapabilities(ExerciseType.SOCCER)
                if (DataType.HEART_RATE_BPM !in typeCapabilities.supportedDataTypes) return@launch
                val config = ExerciseConfig(
                    exerciseType = ExerciseType.SOCCER,
                    dataTypes = setOf(DataType.HEART_RATE_BPM),
                    isAutoPauseAndResumeEnabled = false,
                    isGpsEnabled = false
                )
                exerciseClient.setUpdateCallback(heartRateCallback)
                exerciseClient.startExerciseAsync(config).await()
                active = true
            } catch (_: Exception) {
                active = false
            }
        }
    }

    private val heartRateCallback = object : ExerciseUpdateCallback {
        override fun onExerciseUpdateReceived(update: ExerciseUpdate) {
            val bpm = update.latestMetrics.getData(DataType.HEART_RATE_BPM).lastOrNull()?.value?.toInt() ?: return
            if (bpm !in 25..240) return
            val request = PutDataMapRequest.create("/heart-alert/hr").apply {
                dataMap.putInt("bpm", bpm)
                dataMap.putString("timestamp", Instant.now().toString())
                dataMap.putString("source", "WEAR_OS")
                dataMap.putString("deviceName", "Wear OS watch")
            }.asPutDataRequest().setUrgent()
            Wearable.getDataClient(this@MainActivity).putDataItem(request)
        }
        override fun onLapSummaryReceived(lapSummary: ExerciseLapSummary) {}
        override fun onAvailabilityChanged(dataType: DataType<*, *>, availability: Availability) {}
    }

    override fun onDestroy() {
        if (active) exerciseClient.endExerciseAsync()
        exerciseClient.clearUpdateCallbackAsync(heartRateCallback)
        super.onDestroy()
    }
}
