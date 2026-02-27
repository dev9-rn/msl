package com.scube.msl.firebase;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

/**
 * MyFirebaseMessagingService used to notify a client app that new email or other data is available to sync
 */
public class MyFirebaseMessagingService extends FirebaseMessagingService {
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        if (remoteMessage.getData().size() > 0) {
            Map<String, String> dataFromCloud = remoteMessage.getData();
            //TODO check if it is asking for location, if so then send it to cloud
        }
    }
}

