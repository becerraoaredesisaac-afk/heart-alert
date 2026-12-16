package com.heartalert.phonebridge;

import com.google.android.gms.wearable.DataEvent;
import com.google.android.gms.wearable.DataEventBuffer;
import com.google.android.gms.wearable.DataMapItem;
import com.google.android.gms.wearable.WearableListenerService;
import android.content.Intent;

/** Phone-side Wear OS Data Layer receiver. */
public class HeartAlertWearReceiver extends WearableListenerService {
    public static final String ACTION_HEART_RATE = "com.heartalert.ACTION_HEART_RATE";

    @Override public void onDataChanged(DataEventBuffer events) {
        for (DataEvent event : events) {
            if (event.getType() != DataEvent.TYPE_CHANGED ||
                !"/heart-alert/hr".equals(event.getDataItem().getUri().getPath())) continue;
            var map = DataMapItem.fromDataItem(event.getDataItem()).getDataMap();
            int bpm = map.getInt("bpm");
            if (bpm < 25 || bpm > 240) continue;
            Intent intent = new Intent(ACTION_HEART_RATE);
            intent.setPackage(getPackageName());
            intent.putExtra("bpm", bpm);
            intent.putExtra("timestamp", map.getString("timestamp"));
            intent.putExtra("source", map.getString("source", "WEAR_OS"));
            intent.putExtra("deviceName", map.getString("deviceName", "Wear OS watch"));
            sendBroadcast(intent);
        }
    }
}
