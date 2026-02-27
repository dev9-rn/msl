package com.scube.msl.fcm;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import android.text.Html;
import android.text.TextUtils;
import android.util.Patterns;

import com.scube.msl.R;
import com.scube.msl.activities.ComplaintListActivity;
import com.scube.msl.activities.DailyExpensesList;
import com.scube.msl.activities.OrderBookingActivity;
import com.scube.msl.activities.OutdoorEntryList;
import com.scube.msl.activities.QueryListActivity;
import com.scube.msl.activities.SettingsActivity;
import com.scube.msl.sessions.LoginSessionManager;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import static android.app.Notification.GROUP_ALERT_SUMMARY;
/**
 * Utility class for creating hydration notifications
 */
public class NotificationUtils {
    private static String TAG = NotificationUtils.class.getSimpleName();
    public static final int NOTIFICATION_ID = 100;
    public static final int NOTIFICATION_ID_BIG_IMAGE = 101;
    private Context mContext;
    static int i = 0;
    int requestID = (int) System.currentTimeMillis();
    LoginSessionManager loginSessionManager;
    PendingIntent resultPendingIntent1;
    public NotificationUtils(Context mContext) {
        this.mContext = mContext;
    }
    public void showNotificationMessage(String title, String message, String timeStamp, Intent intent,String activity) {
        showNotificationMessage(title, message, timeStamp, intent, null,activity);
    }
    public void showNotificationMessage(final String title, final String message, final String timeStamp, Intent intent, String imageUrl, String activity) {
        // Check for empty push message
        loginSessionManager = new LoginSessionManager(mContext);
        if (TextUtils.isEmpty(message))
            return;
        // notification icon
        final int icon = R.mipmap.ic_launcher;
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        final PendingIntent resultPendingIntent =
                PendingIntent.getActivity(
                        mContext,
                        0,
                        intent,
                        PendingIntent.FLAG_MUTABLE
                );
        final NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                mContext, "notify");
        final Uri alarmSound = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE
                + "://" + mContext.getPackageName() + "/raw/notification");
        if (!TextUtils.isEmpty(imageUrl)) {
            if (imageUrl != null && imageUrl.length() > 4 && Patterns.WEB_URL.matcher(imageUrl).matches()) {
                Bitmap bitmap = getBitmapFromURL(imageUrl);
                if (bitmap != null) {
                    showBigNotification(bitmap, mBuilder, icon, title, message, timeStamp, resultPendingIntent, alarmSound);
                } else {
                    showSmallNotification(mBuilder, icon, title, message, timeStamp, resultPendingIntent, alarmSound,activity);
                }
            }
        } else {
            showSmallNotification(mBuilder, icon, title, message, timeStamp, resultPendingIntent, alarmSound,activity);
            playNotificationSound();
        }
    }
    private void showSmallNotification(NotificationCompat.Builder mBuilder, int icon, String title, String message, String timeStamp, PendingIntent resultPendingIntent, Uri alarmSound,String activity) {
        NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();
        inboxStyle.addLine(message);
        //Creating notification action
        //Notification
        /* Push Notifications for API LEVEL 26*/
        NotificationChannel notificationChannel = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationChannel = new NotificationChannel("1", "notify", NotificationManager.IMPORTANCE_HIGH);
            notificationChannel.setDescription("Hello from Firebase");
            notificationChannel.enableLights(true);
//            notificationChannel.setLightColor(R.color.accent);
            notificationChannel.setShowBadge(true);
            notificationChannel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        }
        if (activity.equalsIgnoreCase("Complaint")){
            Intent resultIntent1 = new Intent(mContext, ComplaintListActivity.class);
            resultIntent1.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            resultPendingIntent1 = PendingIntent.getActivity(mContext, requestID, resultIntent1, PendingIntent.FLAG_MUTABLE);
        }else if (activity.equalsIgnoreCase("DailyExpenses")) {
            Intent resultIntent1 = new Intent(mContext, DailyExpensesList.class);
            resultIntent1.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            resultPendingIntent1 = PendingIntent.getActivity(mContext, requestID, resultIntent1, PendingIntent.FLAG_MUTABLE);
        }else if (activity.equalsIgnoreCase("OB")) {
            Intent resultIntent1 = new Intent(mContext, OrderBookingActivity.class);
            resultIntent1.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            resultPendingIntent1 = PendingIntent.getActivity(mContext, requestID, resultIntent1, PendingIntent.FLAG_MUTABLE);
        }else if (activity.equalsIgnoreCase("OD Entry")) {
            Intent resultIntent1 = new Intent(mContext, OutdoorEntryList.class);
            resultIntent1.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            resultPendingIntent1 = PendingIntent.getActivity(mContext, requestID, resultIntent1, PendingIntent.FLAG_MUTABLE);
        }else if (activity.equalsIgnoreCase("Product Query")) {
            Intent resultIntent1 = new Intent(mContext, QueryListActivity.class);
            resultIntent1.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            resultPendingIntent1 = PendingIntent.getActivity(mContext, requestID, resultIntent1, PendingIntent.FLAG_MUTABLE);
        }else if (activity.equalsIgnoreCase("PlayStore")) {
            final String appPackageName = mContext.getPackageName();
//            Intent resultIntent1 = new Intent(mContext,);
//            resultIntent1.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            resultPendingIntent1 = PendingIntent.getActivity(mContext, requestID, new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)), PendingIntent.FLAG_MUTABLE);
        }else if (activity.equalsIgnoreCase("Settings")) {
            Intent resultIntent1 = new Intent(mContext, SettingsActivity.class);
            resultIntent1.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            resultPendingIntent1 = PendingIntent.getActivity(mContext, requestID, resultIntent1, PendingIntent.FLAG_MUTABLE);
        }

        Notification notification;
        notification = mBuilder.setSmallIcon(icon).setTicker(title).setWhen(0)
                .setAutoCancel(true)
                .setContentTitle(title)
//                .setContentIntent(resultPendingIntent)
                .setSound(alarmSound)
                .setStyle(inboxStyle)
                .setWhen(getTimeMilliSec(timeStamp))
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(resultPendingIntent1)
                .setLargeIcon(BitmapFactory.decodeResource(mContext.getResources(), icon))
                .setContentText(message)
                .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_SUMMARY)
//                .addAction(R.mipmap.ic_app_launcher, "Call", pIntent)
//                .addAction(R.mipmap.ic_app_launcher, "More", pIntent)
//                .addAction(R.mipmap.ic_app_launcher, "And more", pIntent)
                .setChannelId("1")
                .build();
        NotificationManager notificationManager = (NotificationManager) mContext.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.createNotificationChannel(notificationChannel);
            //  notificationManager.notify(Config.NOTIFICATION_ID, notification);
        }
        notificationManager.notify(i++, notification);
        loginSessionManager.saveNoOfNotifications(i);
    }
    private void showBigNotification(Bitmap bitmap, NotificationCompat.Builder mBuilder, int icon, String title, String message, String timeStamp, PendingIntent resultPendingIntent, Uri alarmSound) {
        NotificationCompat.BigPictureStyle bigPictureStyle = new NotificationCompat.BigPictureStyle();
        bigPictureStyle.setBigContentTitle(title);
        bigPictureStyle.setSummaryText(Html.fromHtml(message).toString());
        bigPictureStyle.bigPicture(bitmap);
        Notification notification;
        notification = mBuilder.setSmallIcon(icon).setTicker(title).setWhen(0)
                .setAutoCancel(true)
                .setContentTitle(title)
                .setContentIntent(resultPendingIntent)
                .setSound(alarmSound)
                .setStyle(bigPictureStyle)
                .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_SUMMARY)
                .setWhen(getTimeMilliSec(timeStamp))
                .setSmallIcon(R.mipmap.ic_launcher)
                .setLargeIcon(BitmapFactory.decodeResource(mContext.getResources(), icon))
                .setContentText(message)
                .build();
        NotificationManager notificationManager = (NotificationManager) mContext.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(i++, notification);
    }
    /**
     * Downloading push notification image before displaying it in
     * the notification tray
     */
    public Bitmap getBitmapFromURL(String strURL) {
        try {
            URL url = new URL(strURL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();
            InputStream input = connection.getInputStream();
            Bitmap myBitmap = BitmapFactory.decodeStream(input);
            return myBitmap;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    // Playing notification sound
    public void playNotificationSound() {
        try {
            Uri alarmSound = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE
                    + "://" + mContext.getPackageName() + "/raw/notification");
            Ringtone r = RingtoneManager.getRingtone(mContext, alarmSound);
            r.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * Method checks if the app is in background or not
     */
    public static boolean isAppIsInBackground(Context context) {
        boolean isInBackground = true;
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.KITKAT_WATCH) {
            List<ActivityManager.RunningAppProcessInfo> runningProcesses = am.getRunningAppProcesses();
            for (ActivityManager.RunningAppProcessInfo processInfo : runningProcesses) {
                if (processInfo.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND) {
                    for (String activeProcess : processInfo.pkgList) {
                        if (activeProcess.equals(context.getPackageName())) {
                            isInBackground = false;
                        }
                    }
                }
            }
        } else {
            List<ActivityManager.RunningTaskInfo> taskInfo = am.getRunningTasks(1);
            ComponentName componentInfo = taskInfo.get(0).topActivity;
            if (componentInfo.getPackageName().equals(context.getPackageName())) {
                isInBackground = false;
            }
        }
        return isInBackground;
    }
    // Clears notification tray messages
    public static void clearNotifications(Context context) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.cancelAll();
    }
    public static long getTimeMilliSec(String timeStamp) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            Date date = format.parse(timeStamp);
            return date.getTime();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
