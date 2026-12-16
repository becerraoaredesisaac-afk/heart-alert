package com.heartalert.phonebridge

import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import android.content.Intent

/**
 * Add this service to the Android phone host app. HEART ALERT's Capacitor
 * plugin should subscribe to ACTION_HEART_RATE and forward the payload to JS.
 */
class HeartAlertWearReceiver : WearableListenerService() {
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        dataEvents.forEach { event ->
            if (event.type != DataEvent.TYPE_CHANGED || event.dataItem.uri.path != "/heart-alert/hr") return@forEach
            val map = DataMapItem.fromDataItem(event.dataItem).dataMap
            val bpm = map.getInt("bpm")
            if (bpm !in 25..240) return@forEach
            val intent = Intent(ACTION_HEART_RATE).apply {
                setPackage(packageName)
                putExtra("bpm", bpm)
                putExtra("timestamp", map.getString("timestamp"))
                putExtra("source", map.getString("source") ?: "WEAR_OS")
                putExtra("deviceName", map.getString("deviceName") ?: "Wear OS watch")
            }
            sendBroadcast(intent)
        }
    }

    companion object {
        const val ACTION_HEART_RATE = "com.heartalert.ACTION_HEART_RATE"
    }
}
