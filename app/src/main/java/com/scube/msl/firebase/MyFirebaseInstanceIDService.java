package com.scube.msl.firebase;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.provider.Settings;
import androidx.core.app.ActivityCompat;
import android.telephony.TelephonyManager;
import android.util.Log;

import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.FirebaseInstanceIdService;
import com.scube.msl.network.Connector;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.Constants;

/**
 * Base class to handle firebase instance id token refresh events
 */
public class MyFirebaseInstanceIDService extends FirebaseInstanceIdService {
    String deviceId;
    @Override
    public void onTokenRefresh() {
        super.onTokenRefresh();
        String refreshedToken = FirebaseInstanceId.getInstance().getToken();
        try {
            if (refreshedToken != null && refreshedToken.length() > 0) {
                Log.d("MyFirebaseInstanceID", refreshedToken);
                Connector connector = new Connector(this);
                final LoginSessionManager loginSessionManager = new LoginSessionManager(this);
                connector.setConnectionCompleteListener(new Connector.ConnectionCompleteListener() {
                    @Override
                    public void onSuccess(String str) {
                        loginSessionManager.setSentTokenToServer(true);
                    }
                    @Override
                    public void onFailure() {
                        loginSessionManager.setSentTokenToServer(false);
                    }
                });
                TelephonyManager telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
                if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                if (telephonyManager != null) {
                    deviceId = telephonyManager.getDeviceId();
                } else {
                    deviceId = Settings.Secure.getString(getApplication().getContentResolver(), Settings.Secure.ANDROID_ID);
                }
                deviceId = telephonyManager.getDeviceId();
                connector.sendToken(Constants.TOKEN_UPDATE_URL, refreshedToken, deviceId);
            }
        } catch (Exception e) {
            //Log.v("GCM TOKEN REFRESH", "DO THIS IN BACKGROUND THREAD");
            e.printStackTrace();
        }
    }
}