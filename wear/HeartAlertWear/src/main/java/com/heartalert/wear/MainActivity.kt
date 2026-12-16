package com.heartalert.wear

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.health.services.client.HealthServices
import androidx.health.services.client.ExerciseClient
import androidx.health.services.client.data.*
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import java.time.Instant

class MainActivity : ComponentActivity() {
    private lateinit var exerciseClient: ExerciseClient
    private var active = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        exerciseClient = HealthServices.getClient(this).exerciseClient
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BODY_SENSORS) != PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.BODY_SENSORS, Manifest.permission.ACTIVITY_RECOGNITION), 71)
        } else startFootballSession()
    }

    private fun startFootballSession() {
        val capabilities = exerciseClient.capabilities
        capabilities.addOnSuccessListener { supported ->
            if (!supported.supportedExerciseTypes.contains(ExerciseType.SOCCER)) return@addOnSuccessListener
            val config = ExerciseConfig.builder(ExerciseType.SOCCER)
                .setDataTypes(setOf(DataType.HEART_RATE_BPM))
                .setIsAutoPauseAndResumeEnabled(false)
                .setIsGpsEnabled(false)
                .build()
            exerciseClient.setUpdateCallback(heartRateCallback)
            exerciseClient.startExercise(config).addOnSuccessListener { active = true }
        }
    }

    private val heartRateCallback = object : ExerciseUpdateCallback {
        override fun onExerciseUpdate(update: ExerciseUpdate) {
            val points = update.latestMetrics.getData(DataType.HEART_RATE_BPM)
            val bpm = points.lastOrNull()?.value?.toInt() ?: return
            if (bpm !in 25..240) return
            val request = PutDataMapRequest.create("/heart-alert/hr").apply {
                dataMap.putInt("bpm", bpm)
                dataMap.putString("timestamp", Instant.now().toString())
                dataMap.putString("source", "WEAR_OS")
                dataMap.putString("deviceName", "Wear OS watch")
            }.asPutDataRequest().setUrgent()
            Wearable.getDataClient(this@MainActivity).putDataItem(request)
        }
        override fun onLapSummary(update: ExerciseLapSummary) {}
        override fun onAvailabilityChanged(dataType: DataType, availability: Availability) {}
    }

    override fun onDestroy() {
        if (active) exerciseClient.endExercise()
        exerciseClient.clearUpdateCallback(heartRateCallback)
        super.onDestroy()
    }
}
