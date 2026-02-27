package com.scube.msl;

import android.app.AlarmManager;
import android.app.Application;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.facebook.stetho.Stetho;
//import com.crashlytics.android.Crashlytics;
//import io.fabric.sdk.android.Fabric;
/**
 * Initialization and configuration entry point for the Stetho debugging system
 */
public class MyApplication extends Application {
    // uncaught exception handler variable
    private Thread.UncaughtExceptionHandler defaultUEH;

    // handler listener
    private Thread.UncaughtExceptionHandler _unCaughtExceptionHandler =
            new Thread.UncaughtExceptionHandler() {
                @Override
                public void uncaughtException(Thread thread, Throwable ex) {

                    // here I do logging of exception to a db
                    PendingIntent myActivity;
                    if (Build.VERSION.SDK_INT <=30) {
                         myActivity = PendingIntent.getActivity(getApplicationContext(),
                                192837, new Intent(getApplicationContext(), MyApplication.class),
                                PendingIntent.FLAG_MUTABLE);
                    }
                    else
                    {
                         myActivity = PendingIntent.getActivity(getApplicationContext(),
                                192837, new Intent(getApplicationContext(), MyApplication.class),
                                PendingIntent.FLAG_MUTABLE);
                    }

                    AlarmManager alarmManager;
                    alarmManager = (AlarmManager)getSystemService(Context.ALARM_SERVICE);
                    alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                            15000, myActivity );
                    System.exit(2);

                    // re-throw critical exception further to the os (important)
                    defaultUEH.uncaughtException(thread, ex);
                }
            };

    public MyApplication() {
        defaultUEH = Thread.getDefaultUncaughtExceptionHandler();

        // setup handler for uncaught exception
        Thread.setDefaultUncaughtExceptionHandler(_unCaughtExceptionHandler);
    }
    public void onCreate() {
        super.onCreate();
//        Fabric.with(this, new Crashlytics());
        Stetho.initializeWithDefaults(this);
    }
}