package com.scube.msl;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import androidx.core.app.NotificationCompat;

import static android.content.Context.NOTIFICATION_SERVICE;
/**
 * Broadcast Receiver to handle notifications
 */
public class GpsLocationReceiver extends BroadcastReceiver {
    Context ctx;
    Integer notif_id = 1338;

    @Override
    /**
     * onReceive method is first called on the registered Broadcast Receivers when any event occurs.
     */
    public void onReceive(Context context, Intent intent) {
        ctx = context;
        //noinspection ConstantConditions
        if (intent.getAction().matches("android.location.PROVIDERS_CHANGED")) {
            ContentResolver contentResolver = context.getContentResolver();
            int mode = 0;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
                mode = Settings.Secure.getInt(
                        contentResolver, Settings.Secure.LOCATION_MODE, Settings.Secure.LOCATION_MODE_OFF);
            }
            String locationMode = "location turned off";
            if (mode != Settings.Secure.LOCATION_MODE_OFF) {
                if (mode == Settings.Secure.LOCATION_MODE_HIGH_ACCURACY) {
                    locationMode = "GPS + Network";
                    showNotification("Both");
                } else if (mode == Settings.Secure.LOCATION_MODE_SENSORS_ONLY) {
                    locationMode = "GPS only";
                    showNotification("GPS");
                } else if (mode == Settings.Secure.LOCATION_MODE_BATTERY_SAVING) {
                    locationMode = "Network only";
                    showNotification("Network");
                }
            } else {
                showNotification("Off");
            }
            //Toast.makeText(context, locationMode, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Display an alertDialog for enabling and disabling GPS
     * @param status in terms of ON and OFF if its off will display alertdialog to ON GPS
     */
    private void showNotification(String status) {
        NotificationManager notificationManager =
                (NotificationManager) ctx.getSystemService(NOTIFICATION_SERVICE);
        if (status.equalsIgnoreCase("Off")) {
            Intent i = new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    ctx,
                    0,
                    i,
                    PendingIntent.FLAG_MUTABLE);
            Notification notification = new NotificationCompat.Builder(ctx)
                    .setContentTitle("Attention")
                    .setContentText("location disabled!")
                    .setSmallIcon(R.drawable.ic_bulbs)
                    .setContentIntent(pendingIntent)
                    .setOngoing(true)
                    .build();
            notificationManager.notify(notif_id, notification);
        } else {
            notificationManager.cancel(notif_id);
        }
    }
}
