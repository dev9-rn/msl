package com.scube.msl;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.google.firebase.messaging.FirebaseMessaging;
import com.scube.msl.utils.Constants;

public class InstallReferrerReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String referrer = intent.getStringExtra("referrer");
//        Toast.makeText(context, "Broadcast Receive" + referrer, Toast.LENGTH_SHORT).show();
        FirebaseMessaging.getInstance().subscribeToTopic(Constants.TOPIC_LIVE);
    }
}
