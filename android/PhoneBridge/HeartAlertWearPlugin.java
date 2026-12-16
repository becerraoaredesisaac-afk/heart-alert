package com.heartalert.phonebridge;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.core.content.ContextCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "HeartAlertWear")
public class HeartAlertWearPlugin extends Plugin {
    private BroadcastReceiver receiver;

    @Override
    public void load() {
        receiver = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                JSObject data = new JSObject();
                data.put("bpm", intent.getIntExtra("bpm", 0));
                data.put("timestamp", intent.getStringExtra("timestamp"));
                data.put("source", intent.getStringExtra("source"));
                data.put("deviceName", intent.getStringExtra("deviceName"));
                notifyListeners("heartRate", data);
            }
        };
        ContextCompat.registerReceiver(getContext(), receiver,
            new IntentFilter(HeartAlertWearReceiver.ACTION_HEART_RATE),
            ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @PluginMethod
    public void start(PluginCall call) { call.resolve(); }

    @PluginMethod
    public void stop(PluginCall call) { call.resolve(); }

    @Override
    protected void handleOnDestroy() {
        if (receiver != null) {
            try { getContext().unregisterReceiver(receiver); } catch (Exception ignored) {}
            receiver = null;
        }
    }
}
