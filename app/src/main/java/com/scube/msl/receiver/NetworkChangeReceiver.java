package com.scube.msl.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.scube.msl.utils.NetworkHelper;

/**
 * NetworkChangeReceiver triggered when network updated
 */
public class NetworkChangeReceiver extends BroadcastReceiver {

    private NetworkHelper networkHelper;

    @Override
    public void onReceive(Context context, Intent intent) {
        networkHelper = new NetworkHelper(context);

        try {
            if (networkHelper.isConnected()){
//                dialog(true);
//                mydialog(true);
                Log.e("keshav", "Online Connect Intenet");

            }else {
//                dialog(false);
//                mydialog(true);
                Log.e("keshav", "Conectivity Failure !!!");
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

}
