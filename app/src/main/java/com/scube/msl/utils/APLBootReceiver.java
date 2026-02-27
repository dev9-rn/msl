package com.scube.msl.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.scube.msl.AlarmLocationService;

/**
 * BroadCastReceiver caller when alarm is triggered directly
 *
 */
public class APLBootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Intent i = new Intent(context, AlarmLocationService.class).putExtra("StartedBy", "APLBootReceiver");
        context.startService(i);
        //Toast.makeText(context, "Started", Toast.LENGTH_LONG).show();
        Log.e("APL", "Boot completed");
    }
}
