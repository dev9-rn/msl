package com.scube.msl.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.telephony.TelephonyManager;
import android.util.Log;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;

/**
 * Network helper class for getting network related information
 */
public class NetworkHelper {
    private Context mContext;

    public NetworkHelper(Context mContext) {
        this.mContext = mContext;
    }

    public boolean getNetworkInfo() {
        ConnectivityManager cm = (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = cm.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected() && activeNetworkInfo.isAvailable();
     //   return cm.getActiveNetworkInfo();
    }

    public boolean isConnected() {
//        NetworkInfo info = getNetworkInfo();
//        return (info != null && info.isConnected());
        boolean status = false;
        if (getNetworkInfo()) {
            try {
                int timeOut = 3000;
                Socket socket = new Socket();
                SocketAddress socketAddress = new InetSocketAddress("8.8.8.8",53);
                socket.connect(socketAddress,timeOut);
                socket.close();
               // return true;
                status = true;
            }
            catch (SocketTimeoutException e) {
                Log.e("Socket Timeout", "Socket TimeOut", e);
            }catch (Exception e) {
                Log.e("Network", "Error checking internet connection", e);
            }
        } else {
            Log.d("Network", "No network available!");
            status = false;
        }
    return status;
    }
}
