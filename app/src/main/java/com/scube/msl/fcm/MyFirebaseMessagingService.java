package com.scube.msl.fcm;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.text.TextUtils;
import android.util.Log;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.scube.msl.R;
import com.scube.msl.activities.ComplaintListActivity;
import com.scube.msl.activities.MainActivity;
import com.scube.msl.activities.OutdoorEntryActivity;
import com.scube.msl.pojos.Notifications;
import com.scube.msl.utils.DatabaseHandler;

import org.json.JSONException;
import org.json.JSONObject;

import static android.app.Notification.GROUP_ALERT_SUMMARY;
import static android.content.Context.NOTIFICATION_SERVICE;

/**
 * Base class for receiving messages from Firebase Cloud Messaging.
 */
public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private static final String TAG = MyFirebaseMessagingService.class.getSimpleName();
    private NotificationUtils notificationUtils;
    public static final String PUSH_NOTIFICATION = "pushNotification";
    JSONObject json;
    DatabaseHandler handler;
    int requestID = (int) System.currentTimeMillis();
    NotificationCompat.Builder notificationBuilder;
    NotificationManager notificationManager;
    private Context mContext;
    String activity;
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Log.e(TAG, "From: " + remoteMessage.getFrom());
        handler = new DatabaseHandler(this.mContext);
        notificationBuilder = new NotificationCompat.Builder(this.mContext);
        if (remoteMessage == null)
            return;
//        ------------------------
        Intent intent = new Intent(this.mContext, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this.mContext, 0, intent, PendingIntent.FLAG_MUTABLE);
        String channelId = "1";

        NotificationCompat.Builder builder = new  NotificationCompat.Builder(this.mContext, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("MSL Sales App")
                .setContentText(remoteMessage.getNotification().getBody())
                .setStyle(new NotificationCompat.BigTextStyle()
                        .setBigContentTitle("MSL Sales App")
                        .bigText(remoteMessage.getNotification().getBody())
                        .setSummaryText("Notification"))
                .setAutoCancel(true)
                .setGroupAlertBehavior(GROUP_ALERT_SUMMARY)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(pendingIntent);
        NotificationManager manager = (NotificationManager) mContext.getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "notify", NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(channel);
        }
        manager.notify(0, builder.build());
//        ----------------------
        // Check if message contains a notification payload.
        if (remoteMessage.getNotification() != null) {
            Log.e(TAG, "Notification Body: " + remoteMessage.getNotification().getBody());
            handleNotification(remoteMessage.getNotification().getBody());
        }
        // Check if message contains a data payload.
        if (remoteMessage.getData().size() > 0) {
            Log.e(TAG, "Data Payload: " + remoteMessage.getData().toString());
            try {
                json = new JSONObject(remoteMessage.getData().toString());
                handleDataMessage(json);
                /*Intent intent = new Intent(this, OutdoorEntryActivity.class);
                PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_MUTABLE);
                notificationBuilder = new NotificationCompat.Builder(this);
                notificationBuilder.setContentIntent(pendingIntent);
                notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                notificationManager.notify(0, notificationBuilder.build());*/
            } catch (Exception e) {
                Log.e(TAG, "Exception: " + e.getMessage());
            }
        }
    }
    private void handleNotification(String message) {
        if (!NotificationUtils.isAppIsInBackground(mContext.getApplicationContext())) {
            // app is in foreground, broadcast the push message
            Intent pushNotification = new Intent(PUSH_NOTIFICATION);
            pushNotification.putExtra("message", message);
            LocalBroadcastManager.getInstance(this.mContext).sendBroadcast(pushNotification);
            // play notification sound
            NotificationUtils notificationUtils = new NotificationUtils(mContext.getApplicationContext());
            notificationUtils.playNotificationSound();
//            handleDataMessage(json);
        } else {
//             If the app is in background, firebase itself handles the notification
        }
    }
    private void handleDataMessage(JSONObject json) {
        Log.e(TAG, "push json: " + json.toString());
        try {
            JSONObject data = json.getJSONObject("data");
            String title = data.getString("title");
            String message = data.getString("message");
            boolean isBackground = data.getBoolean("is_background");
            String imageUrl = data.getString("image");
            String timestamp = data.getString("timestamp");
            JSONObject payload = data.getJSONObject("payload");
            String id = payload.getString("id");
            activity = payload.getString("activity");
            Log.e(TAG, "title: " + title);
            Log.e(TAG, "message: " + message);
            Log.e(TAG, "isBackground: " + isBackground);
            Log.e(TAG, "payload: " + payload.toString());
            Log.e(TAG, "imageUrl: " + imageUrl);
            Log.e(TAG, "timestamp: " + timestamp);
            Log.e(TAG, "id : " + id);
            Log.e(TAG, "activity : " + activity);
            if (!NotificationUtils.isAppIsInBackground(mContext.getApplicationContext())) {
                // app is in foreground, broadcast the push message
                Intent pushNotification = new Intent(PUSH_NOTIFICATION);
                pushNotification.putExtra("message", message);
                LocalBroadcastManager.getInstance(mContext).sendBroadcast(pushNotification);
                // play notification sound
                NotificationUtils notificationUtils = new NotificationUtils(mContext.getApplicationContext());
                notificationUtils.playNotificationSound();
                showNotificationMessage(mContext.getApplicationContext(), title, message, timestamp, pushNotification);
                Notifications notifications = new Notifications();
                notifications.setId(payload.getString("id"));
                notifications.setTitle(data.getString("title"));
                notifications.setMessage(data.getString("message"));
                notifications.setActivity(activity);
//                notifications.(data.getString("imageUrl"));
                notifications.setTimestamp(data.getString("timestamp"));
                handler.insertNotifications(notifications);
            } else {
                // app is in background, show the notification in notification tray
                Intent resultIntent = new Intent(mContext.getApplicationContext(), OutdoorEntryActivity.class);
                resultIntent.putExtra("message", message);
                resultIntent.putExtra("id", id);
                // check for image attachment
                if (TextUtils.isEmpty(imageUrl)) {
                    showNotificationMessage(mContext.getApplicationContext(), title, message, timestamp, resultIntent);
                } else {
                    // image is present, show notification with image
                    showNotificationMessageWithBigImage(mContext.getApplicationContext(), title, message, timestamp, resultIntent, imageUrl);
                }
                Intent pushNotification = new Intent(PUSH_NOTIFICATION);
                pushNotification.putExtra("message", message);
                LocalBroadcastManager.getInstance(mContext).sendBroadcast(pushNotification);
                // play notification sound
                NotificationUtils notificationUtils = new NotificationUtils(mContext.getApplicationContext());
                notificationUtils.playNotificationSound();
//                showNotificationMessage(getApplicationContext(), title, message, timestamp, pushNotification);
                Notifications notifications = new Notifications();
                notifications.setId(payload.getString("id"));
                notifications.setTitle(data.getString("title"));
                notifications.setMessage(data.getString("message"));
                notifications.setActivity(activity);
//                notifications.setImagUrl(data.getString("imageUrl"));
                notifications.setTimestamp(data.getString("timestamp"));
                handler.insertNotifications(notifications);
                if (activity.equalsIgnoreCase("Complaint")) {
                    Intent resultIntent1 = new Intent(mContext, ComplaintListActivity.class);
                    resultIntent1.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    PendingIntent resultPendingIntent = PendingIntent.getActivity(mContext, requestID, resultIntent1, PendingIntent.FLAG_MUTABLE);
                    notificationBuilder.setContentIntent(resultPendingIntent);
                }
            }
        } catch (JSONException e) {
            Log.e(TAG, "Json Exception: " + e.getMessage());
        } catch (Exception e) {
            Log.e(TAG, "Exception: " + e.getMessage());
        }
    }
    /**
     * Showing notification with text only
     */
    private void showNotificationMessage(Context context, String title, String message, String timeStamp, Intent intent) {
        notificationUtils = new NotificationUtils(context);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        notificationUtils.showNotificationMessage(title, message, timeStamp, intent,activity);
    }
    /**
     * Showing notification with text and image
     */
    private void showNotificationMessageWithBigImage(Context context, String title, String message, String timeStamp, Intent intent, String imageUrl) {
        notificationUtils = new NotificationUtils(context);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        notificationUtils.showNotificationMessage(title, message, timeStamp, intent, imageUrl);
    }
}