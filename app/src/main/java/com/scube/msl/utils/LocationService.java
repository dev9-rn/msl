package com.scube.msl.utils;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.PowerManager;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.sessions.LoginSessionManager;

import org.json.JSONException;
import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;


/**
 * LocationService to Retrieving location
 */
public class LocationService extends Service {
    PowerManager.WakeLock wakeLock;
    int batteryLevel = 0;
    LoginSessionManager loginSessionManager;
    String userName;
    private LocationManager locationManager;
    private BroadcastReceiver mBatInfoReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context arg0, Intent intent) {
            // TODO Auto-generated method stub
            batteryLevel = intent.getIntExtra("level", 0);
        }
    };
    private LocationListener listener = new LocationListener() {
        @Override
        public void onLocationChanged(Location location) {
            // TODO Auto-generated method stub
            //Log.e("Google", "location Changed");
            if (location == null)
                return;
            if (isConnectingToInternet(getApplicationContext())) {
                //JSONArray jsonArray = new JSONArray();
                JSONObject jsonObject = new JSONObject();
                try {
                    //Log.e("latitude", location.getLatitude() + "");
                    //Log.e("longitude", location.getLongitude() + "");
                    jsonObject.put("latitude", location.getLatitude());
                    jsonObject.put("longitude", location.getLongitude());
                    jsonObject.put("model", Build.MODEL);
                    jsonObject.put("manufacturer", Build.MANUFACTURER);
                    jsonObject.put("product", Build.PRODUCT);
                    jsonObject.put("battery", "" + batteryLevel);
                    jsonObject.put("user_name", userName);
                    //jsonArray.put(jsonObject);
                    //Log.e("request", jsonObject.toString());
                    sendLocationToServer(jsonObject);
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        }

        @Override
        public void onProviderDisabled(String provider) {
            // TODO Auto-generated method stub
        }

        @Override
        public void onProviderEnabled(String provider) {
            // TODO Auto-generated method stub
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {
            // TODO Auto-generated method stub
        }
    };

    public LocationService() {
        // TODO Auto-generated constructor stub
    }

    /**
     * Verifying Network Status
     * @param context current state of the application/object.
     * @return
     */
    public static boolean isConnectingToInternet(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        if (activeNetwork != null) { // connected to the internet
            if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI) {
                // connected to wifi
                Toast.makeText(context, activeNetwork.getTypeName(), Toast.LENGTH_SHORT).show();
            } else if (activeNetwork.getType() == ConnectivityManager.TYPE_MOBILE) {
                // connected to the mobile provider's data plan
                Toast.makeText(context, activeNetwork.getTypeName(), Toast.LENGTH_SHORT).show();
            }
        }
        return false;
    }

    @Override
    public IBinder onBind(Intent arg0) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void onCreate() {
        // TODO Auto-generated method stub
        super.onCreate();
        // Toast.makeText(getApplicationContext(), "Service Created",
        // Toast.LENGTH_SHORT).show();
        //Log.e("Google", "Service Created");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        PowerManager pm = (PowerManager) getSystemService(this.POWER_SERVICE);
        this.registerReceiver(this.mBatInfoReceiver,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        loginSessionManager = new LoginSessionManager(this);
        userName = loginSessionManager.getUserName();
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "DoNotSleep");
        ///Log.e("Google", "Service Started");
        locationManager = (LocationManager) getApplicationContext()
                .getSystemService(Context.LOCATION_SERVICE);
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER,
                60000, 10, listener);
        return START_NOT_STICKY;
    }

    /**
     * Web Service to send location to server
     * @param location object of location class contain location info contain lat,long,username
     */
    private void sendLocationToServer(JSONObject location) {
        RequestParams params = new RequestParams();
        params.add("location", location.toString());
//        params.add("latitude", ""+latitude);
//        params.add("longitude", "" + longitude);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setMaxRetriesAndTimeout(1, 2000);
        client.setResponseTimeout(30000);
        client.post(Constants.TRACK_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getString("status").equals("success")) {
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
            }
        });
    }

    @Override
    public void onDestroy() {
        // TODO Auto-generated method stub
        super.onDestroy();
        if (wakeLock.isHeld())
            wakeLock.release();
    }
}
