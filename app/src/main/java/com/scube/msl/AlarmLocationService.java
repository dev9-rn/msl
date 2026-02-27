package com.scube.msl;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.IBinder;
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.activities.MainActivity;
import com.scube.msl.pojos.location;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;

import org.json.JSONObject;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Timer;

import cz.msebera.android.httpclient.Header;

/**
 * Created by Sc01 on 10-Jan-18.
 */
public class AlarmLocationService extends Service implements LocationListener,
        GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener {
    private static final long INTERVAL = 10000 * 60;
    private static final long FASTEST_INTERVAL = 10000 * 60;
    Intent intent;
    boolean firsttime = true;
    PendingIntent pintent;
    AlarmManager alarm;
    Calendar cal;
    LoginSessionManager loginSessionManager;
    LocationRequest mLocationRequest;
    GoogleApiClient mGoogleApiClient;
    Location mCurrentLocation;
    String mLastUpdateTime;
    Timer timer = new Timer();


    DatabaseHandler databaseHandler;
    Integer notif_id = 1338, notif_id_offline = 1339;
    NotificationManager notificationManager;
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals(ConnectivityManager.CONNECTIVITY_ACTION)) {
                /*NetworkInfo networkInfo = intent.getParcelableExtra(ConnectivityManager.EXTRA_NETWORK_INFO);
                if (networkInfo != null && networkInfo.getDetailedState() == NetworkInfo.DetailedState.CONNECTED) {
                    Log.d("Network", "Internet available");
                    sendCachedLocationToServer();
                    cancelOfflineNotification();
                } else if (networkInfo != null && networkInfo.getDetailedState() == NetworkInfo.DetailedState.DISCONNECTED) {
                    Log.d("Network", "No internet");
                    showOfflineNotification();
                }*/
                ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
                NetworkInfo netInfo = cm.getActiveNetworkInfo();
                //should check null because in airplane mode it will be null
                if (netInfo != null && netInfo.isConnected()) {
                    Log.d("Network", "Internet available");
                    sendCachedLocationToServer();
                    cancelOfflineNotification();
                } else {
                    Log.d("Network", "No internet ");
                    showOfflineNotification();
                }
            }
        }
    };

    public static boolean isLocationEnabled(Context context) {
        int locationMode = 0;
        String locationProviders;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            try {
                locationMode = Settings.Secure.getInt(context.getContentResolver(), Settings.Secure.LOCATION_MODE);
            } catch (Settings.SettingNotFoundException e) {
                e.printStackTrace();
                return false;
            }
            return locationMode != Settings.Secure.LOCATION_MODE_OFF;
        } else {
            locationProviders = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.LOCATION_PROVIDERS_ALLOWED);
            return !TextUtils.isEmpty(locationProviders);
        }
    }

    private void cancelOfflineNotification() {
        notificationManager.cancel(notif_id_offline);
    }

    private void showOfflineNotification() {
        Intent i = new Intent();
        i.setComponent(new ComponentName(
                "com.android.settings",
                "com.android.settings.Settings$DataUsageSummaryActivity"));
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                i,
                PendingIntent.FLAG_MUTABLE);
        Notification notification = new NotificationCompat.Builder(this)
                .setContentTitle("Attention")
                .setContentText("Internet not available")
                .setSmallIcon(R.drawable.ic_bulbs)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
        notificationManager.notify(notif_id_offline, notification);
    }

    private void sendCachedLocationToServer() {
        //Toast.makeText(getApplicationContext(), "Called", Toast.LENGTH_SHORT).show();
        ArrayList<location> locations = databaseHandler.getAllOfflineLocations();
        if (locations.size() > 0) {
            for (Integer i = 0; i < locations.size(); i++) {
                Log.e("Receiver", i.toString());
                location location = locations.get(i);
                Double latitude = location.getLatitude();
                Double longitude = location.getLongitude();
                String timeStamp = location.getDatetime();
                //Send above data to server here.
                //send locations to server
                if(!TextUtils.isEmpty(loginSessionManager.getUserId()) || !loginSessionManager.getUserId().equalsIgnoreCase("")) {
                    syncOfflineLocationToServer(latitude, longitude, loginSessionManager.getUserId(), timeStamp);
                }
            }
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @SuppressLint("RestrictedApi")
    protected void createLocationRequest() {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(INTERVAL);
        mLocationRequest.setFastestInterval(FASTEST_INTERVAL);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.e("Service", "\n" + "Created");
//        writeToFile("onCreate", this);
        createLocationRequest();
        mGoogleApiClient = new GoogleApiClient.Builder(this)
                .addApi(LocationServices.API)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .build();
        //loginTestActivity = new LoginTestActivity();
        loginSessionManager = new LoginSessionManager(getApplicationContext());
        alarm = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        databaseHandler = new DatabaseHandler(this);
        // Code to enable hourly alarms from 9 to 5
        setUp9amAlarm();
        if (!checkIfBetweenNineToSix()) {
            setUpHourlyAlarm();
        }
        registerNetworkChangeReceiver();
    }

    private void registerNetworkChangeReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(receiver, filter);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        checkIfLocationEnabled();
        Log.e("Service", "\n" + "OnStartCommand");
//        writeToFile("onStartCommand", this);
        startForeground();
        String startedBy = null;
        try {
            startedBy = intent.getStringExtra("StartedBy");
            Log.e("StartedBy", "\n" + startedBy);
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("StartedBy", "\n" + "Exec");
        }
        if (startedBy != null) {
            if (startedBy.equals("APLBootReceiver")) {
                Toast.makeText(this, "Service started on Boot", Toast.LENGTH_SHORT).show();
                // Runs at device reboot, do not call location/sync here
                Log.e("Service", "Boot receiver");
//                writeToFile("Started by boot receiver", this);
            } else if (startedBy.equals("Alarm9am")) {
                Toast.makeText(this, "Service started", Toast.LENGTH_SHORT).show();
                Log.e("Alarm", " 9 AM");
//                writeToFile("9 AM alarm triggered", this);
                // Triggers at 9 Am
                if (!checkIfPastSixPM()) {
                    try {
                        if (mCurrentLocation != null) {
                            if (checkInternet()) {
                               if(!TextUtils.isEmpty(loginSessionManager.getUserId()) || !loginSessionManager.getUserId().equalsIgnoreCase("")) {
//                                   writeToFile("Sending location to server", this);
                                   sendLocationToServer(mCurrentLocation.getLatitude(), mCurrentLocation.getLongitude(), loginSessionManager.getUserId(), getDate());
                                   Log.e(ContentValues.TAG, String.valueOf((mCurrentLocation.getLatitude())));
                                   Log.e(ContentValues.TAG, String.valueOf((mCurrentLocation.getLongitude())));
                               }
                            } else {
//                                writeToFile("location available, Internet not available", this);
                                cacheInfoOffline("Not null");
                            }
                        } else {
                            Log.e("Service", "location null");
                            if (checkInternet()) {
                                if(!TextUtils.isEmpty(loginSessionManager.getUserId()) || !loginSessionManager.getUserId().equalsIgnoreCase("")) {
                                    sendLocationToServer(0.0, 0.0, loginSessionManager.getUserId(), getDate());
//                                    writeToFile("location Null , Internet available", this);
                                }
                            } else {
//                                writeToFile("location Null , Internet not available", this);
                                cacheInfoOffline("null");
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    // Enable this
                    setUpHourlyAlarm();
                }
            } else if (startedBy.equals("HourlyAlarm")) {
                Toast.makeText(this, "Service started", Toast.LENGTH_SHORT).show();
                Log.e("Alarm", " Hourly");
//                writeToFile("Hourly alarm triggered", this);
                // Triggers at each hour
                try {
                    if (mCurrentLocation != null) {
                        if (checkInternet()) {
                            if(!TextUtils.isEmpty(loginSessionManager.getUserId()) || !loginSessionManager.getUserId().equalsIgnoreCase("")) {
//                                writeToFile("Sending location to server", this);
                                sendLocationToServer(mCurrentLocation.getLatitude(), mCurrentLocation.getLongitude(), loginSessionManager.getUserId(), getDate());
                                Log.e(ContentValues.TAG, String.valueOf((mCurrentLocation.getLatitude())));
                                Log.e(ContentValues.TAG, String.valueOf((mCurrentLocation.getLongitude())));
                            }
                        } else {
//                            writeToFile("location available, Internet not available", this);
                            cacheInfoOffline("Not null");
                        }
                    } else {
                        Log.e("Service", "location null");
                        if (checkInternet()) {
                            if(!TextUtils.isEmpty(loginSessionManager.getUserId()) || !loginSessionManager.getUserId().equalsIgnoreCase("")) {
                                sendLocationToServer(0.0, 0.0, loginSessionManager.getUserId(), getDate());
//                                writeToFile("location Null , Internet available", this);
                            }
                        } else {
//                            writeToFile("location Null , Internet not available", this);
                            cacheInfoOffline("null");
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                // Enable this
            }else if (startedBy.equals("Activity")){
                setUpHourlyAlarm();
                Toast.makeText(this, "Service started", Toast.LENGTH_SHORT).show();
                Log.e("Alarm", " Hourly");
//                writeToFile("Hourly alarm triggered", this);
                // Triggers at each hour
                try {
                    if (mCurrentLocation != null) {
                        if (checkInternet()) {
                            if(!TextUtils.isEmpty(loginSessionManager.getUserId()) || !loginSessionManager.getUserId().equalsIgnoreCase("")) {
//                                writeToFile("Sending location to server", this);
                                sendLocationToServer(mCurrentLocation.getLatitude(), mCurrentLocation.getLongitude(), loginSessionManager.getUserId(), getDate());
                                Log.e(ContentValues.TAG, String.valueOf((mCurrentLocation.getLatitude())));
                                Log.e(ContentValues.TAG, String.valueOf((mCurrentLocation.getLongitude())));
                            }
                        } else {
//                            writeToFile("location available, Internet not available", this);
                            cacheInfoOffline("Not null");
                        }
                    } else {
                        Log.e("Service", "location null");
                        if (checkInternet()) {
                            if(!TextUtils.isEmpty(loginSessionManager.getUserId()) || !loginSessionManager.getUserId().equalsIgnoreCase("")) {
                                sendLocationToServer(0.0, 0.0, loginSessionManager.getUserId(), getDate());
//                                writeToFile("location Null , Internet available", this);
                            }
                        } else {
//                            writeToFile("location Null , Internet not available", this);
                            cacheInfoOffline("null");
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                // Enable this
                setUpHourlyAlarm();
            }
        } else {
            Log.e(ContentValues.TAG, "null Intent");
        }
        return super.onStartCommand(intent, flags, startId);
    }

    private void cacheInfoOffline(String locationStatus) {
        Log.e("Cache", "Caching offline");
        if (locationStatus.equalsIgnoreCase("null")) {
            //write null location info to database
            location location = new location();
            location.setLatitude(0.0);
            location.setLongitude(0.0);
            location.setDatetime(getDate());
            databaseHandler.insertOfflineLocation(location);
        } else {
            //write NOT NULL location info to database
            location location = new location();
            location.setLatitude(mCurrentLocation.getLatitude());
            location.setLongitude(mCurrentLocation.getLongitude());
            location.setDatetime(getDate());
            databaseHandler.insertOfflineLocation(location);
        }
    }

    @SuppressLint("NewApi")
    private boolean checkInternet() {
        ConnectivityManager connectivityManager
                = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        assert connectivityManager != null;
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    private void checkIfLocationEnabled() {
        ContentResolver contentResolver = getContentResolver();
        int mode = 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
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
    }

    private void setUpHourlyAlarm() {
        if (checkIfBetweenNineToSix()) {
            Log.e("Service", "Setting alarm for next hour");
//            writeToFile("Setting alarm for next hour", this);
            Calendar cur_cal = new GregorianCalendar();
            cal = new GregorianCalendar();
            cur_cal.setTimeInMillis(System.currentTimeMillis());//set the current time and date for this calendar
            intent = new Intent(this, AlarmLocationService.class).putExtra("StartedBy", "HourlyAlarm");
            pintent = PendingIntent.getService(this, 0, intent, PendingIntent.FLAG_MUTABLE);
            if (cal.get(Calendar.MINUTE) < 60) {
                cal.set(Calendar.MINUTE, 60);
                cal.set(Calendar.SECOND, 0);
                firsttime = false;
            } else {
                cal.add(Calendar.HOUR_OF_DAY, 1);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
            }
            if (alarm != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pintent);
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    alarm.setExact(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pintent);
                } else {
                    alarm.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pintent);
                }
            } else {
                Log.e("MainActivity", "Alarm null");
            }
        } else {
            setUp9amAlarm();
            Log.e("Service", "Past 9PM");
        }
    }

    private void setUp9amAlarm() {
        Log.e("Service", "Setting up 9 am alarm");
//        writeToFile("Setting up 9 am alarm", this);
        Calendar cur_cal = new GregorianCalendar();
        cal = new GregorianCalendar();
        cur_cal.setTimeInMillis(System.currentTimeMillis());//set the current time and date for this calendar
        //Alarm for 9 AM
        intent = new Intent(this, AlarmLocationService.class).putExtra("StartedBy", "Alarm9am");
        pintent = PendingIntent.getService(this, 0, intent, PendingIntent.FLAG_MUTABLE);
        cal.set(Calendar.HOUR_OF_DAY, 9);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Calendar now = Calendar.getInstance();
        if (cal.before(now)) cal.add(Calendar.DAY_OF_MONTH, 1);
        if (alarm != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pintent);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                alarm.setExact(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pintent);
            } else {
                alarm.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pintent);
            }
        } else {
            Log.e("MainActivity", "Alarm null");
        }
    }

    private void startForeground() {
        Intent i = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                i,
                PendingIntent.FLAG_MUTABLE);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
        {
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel notificationChannel = new NotificationChannel("1", "msl", importance);
            notificationChannel.enableLights(true);
            notificationChannel.setLightColor(Color.RED);
            notificationChannel.enableVibration(true);
            notificationChannel.setVibrationPattern(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});

            notificationManager.createNotificationChannel(notificationChannel);
        }
        Notification notification = new NotificationCompat.Builder(this)
                .setContentTitle(getResources().getString(R.string.app_name))
                .setContentText("Running")
                .setSmallIcon(R.drawable.ic_logo)
                .setContentIntent(pendingIntent)
                .setChannelId("1")
                .setOngoing(true)
                .build();
        startForeground(1337,
                notification);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
//        writeToFile("onDestroy", this);
        Log.e(ContentValues.TAG, "Service destroyed");
        unregisterReceiver(receiver);
    }

    private void showNotification(String status) {
        if (status.equalsIgnoreCase("Off")) {
            Intent i = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    this,
                    0,
                    i,
                    PendingIntent.FLAG_MUTABLE);

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
            {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel notificationChannel = new NotificationChannel("1", "msl", importance);
                notificationChannel.enableLights(true);
                notificationChannel.setLightColor(Color.RED);
                notificationChannel.enableVibration(true);
                notificationChannel.setVibrationPattern(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});

                notificationManager.createNotificationChannel(notificationChannel);
            }
            Notification notification = new NotificationCompat.Builder(this)
                    .setContentTitle("Attention")
                    .setContentText("location disabled!")
                    .setSmallIcon(R.drawable.ic_logo)
                    .setContentIntent(pendingIntent)
                    .setOngoing(true)
                    .setChannelId("1")
                    .build();

            notificationManager.notify(notif_id, notification);
        } else {
            notificationManager.cancel(notif_id);
        }
    }

    public void setUpAlarm() {
        // Settings up repeating alarm
        Calendar cur_cal = new GregorianCalendar();
        cal = new GregorianCalendar();
        cur_cal.setTimeInMillis(System.currentTimeMillis());//set the current time and date for this calendar
        cal.add(Calendar.DAY_OF_YEAR, cur_cal.get(Calendar.DAY_OF_YEAR));
        cal.set(Calendar.HOUR_OF_DAY, 9);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 10);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.DATE, cur_cal.get(Calendar.DATE));
        cal.set(Calendar.MONTH, cur_cal.get(Calendar.MONTH));
        if (alarm != null) {
            alarm.setRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), 1000 * 60 * 60, pintent);
        } else {
            Log.e("MainActivity", "Alarm null");
        }
    }

    public Boolean checkIfBetweenNineToSix() {
        int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY); //Current hour
        return currentHour >= 18 && currentHour <= 9;
    }

    public Boolean checkIfPastSixPM() {
        int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY); //Current hour
        return currentHour >= 18;//True if after 6pm
    }

    public Boolean checkIfWeekend() {
        int currentDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        return currentDay == Calendar.SATURDAY || currentDay == Calendar.SUNDAY;
    }

    private void cancelAllAlarms() {
        Toast.makeText(this, "Cancelling alarms", Toast.LENGTH_SHORT).show();
        alarm.cancel(pintent);
        //setUpAlarm();
        Log.e("Service", "Cancelling alarm");
    }

    @Override
    public void onStart(Intent intent, int startId) {
        super.onStart(intent, startId);
//        writeToFile("onStart", this);
        mGoogleApiClient.connect();
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
        startLocationUpdates();
    }

    @Override
    public void onConnectionSuspended(int i) {
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
    }

    @Override
    public void onLocationChanged(Location location) {
        Log.d(ContentValues.TAG, "Firing onLocationChanged..............................................");
        mCurrentLocation = location;
        mLastUpdateTime = DateFormat.getTimeInstance().format(new Date());
//        Toast.makeText(getApplicationContext(), mCurrentLocation.getLatitude() + "," + mCurrentLocation.getLongitude(), Toast.LENGTH_SHORT).show();
        setUpHourlyAlarm();
        if(!TextUtils.isEmpty(loginSessionManager.getUserId()) || !loginSessionManager.getUserId().equalsIgnoreCase("")) {
            sendLocationToServer(mCurrentLocation.getLatitude(), mCurrentLocation.getLongitude(), loginSessionManager.getUserId(), getDate());
        }
    }

    protected void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        PendingResult<Status> pendingResult = LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient, mLocationRequest, this);
        Log.d(ContentValues.TAG, "location update started ..............: ");
    }

    public void sendLocationToServer(Double lat, Double lon, String userId, final String timestamp) {
        //if (!checkIfWeekend()) {
        RequestParams params = new RequestParams();
        params.put("user_id", userId);
        params.put("lat", lat);
        params.put("long", lon);
        params.put("captured_date_time", timestamp);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setMaxRetriesAndTimeout(1, 2000);
        client.setResponseTimeout(30000);
        client.post(Constants.UPLOAD_LOCATION_TO_SERVER, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getString("status").equalsIgnoreCase("true")) {
//                        Toast.makeText(getApplicationContext(), mCurrentLocation.getLatitude() + "," + mCurrentLocation.getLongitude(), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "Error", Toast.LENGTH_SHORT).show();
//                        writeToFile("ERROR Status false (Online call)" + getDate()
//                                        + " Status = " + response.getString("status")
//                                        + " Tag = " + response.getString("location")
//                                        + " Msg = " + response.getString("msg")
//                                , getApplicationContext());
                        Log.e("Status", "Error online");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                super.onFailure(statusCode, headers, responseString, throwable);
            }
        });
        // }
    }

    public void syncOfflineLocationToServer(final Double lat, final Double lon, final String userId, final String timestamp) {
        // if (!checkIfWeekend())UNCOMMENT THIS TO SKIP WEEKENDS {
        Log.e("Delayed", "Can");
        RequestParams params = new RequestParams();
        params.put("user_id", userId);
        params.put("lat", lat);
        params.put("long", lon);
        params.put("captured_date_time", timestamp);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setMaxRetriesAndTimeout(1, 2000);
        client.setResponseTimeout(30000);
        client.post(Constants.UPLOAD_LOCATION_TO_SERVER, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getString("status").equalsIgnoreCase("true")) {
                        Toast.makeText(getApplicationContext(), mCurrentLocation.getLatitude() + "," + mCurrentLocation.getLongitude(), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "Error", Toast.LENGTH_SHORT).show();
//                        writeToFile("ERROR Status false (Offline call)" + getDate()
//                                        + " Status = " + response.getString("status")
//                                        + " Tag = " + response.getString("location")
//                                        + " Msg = " + response.getString("msg")
//                                , getApplicationContext());
                        Log.e("Status", "Error offline");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                super.onFailure(statusCode, headers, responseString, throwable);
            }
        });
        //  }
    }

    public Date roundToNextWholeHour(Date date) {
        Calendar c = new GregorianCalendar();
        c.setTime(date);
        c.add(Calendar.HOUR, 1);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        return c.getTime();
    }

    private void writeToFile(String s, Context context) {
//        File data = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + File.separator);
        File data = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + File.separator);
        File file = new File(data, "service_logs.txt");
        try {
            FileWriter fw = new FileWriter(file.getAbsoluteFile(), true);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write(getCurrentTime() + " : " + s + " " + getDate() + "\n");
            bw.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String getDate() {
        @SuppressLint("SimpleDateFormat") DateFormat dateFormat = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss");
        Date date = new Date();
        Log.e("Time ", dateFormat.format(date));
        return dateFormat.format(date);
    }

    private String getCurrentTime() {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat sdf = new SimpleDateFormat("HH:mm a");
        return sdf.format(new Date());
    }
}