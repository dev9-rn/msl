package com.scube.msl;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatDelegate;
import android.view.Window;
import android.view.WindowManager;

import com.scube.msl.activities.LoginActivity;
import com.scube.msl.activities.MainActivity;
import com.scube.msl.sessions.LoginSessionManager;

/**
 * SplashScreen is launched when user starts the application
 */
public class SplashScreen extends Activity {
    private final int SPLASH_DISPLAY_LENGTH = 3000;
    LoginSessionManager loginSessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.splash_screen_activity);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                loginSessionManager = new LoginSessionManager(SplashScreen.this);
                if (loginSessionManager.isUserLoggedIn()) {
                    Intent intent = new Intent(SplashScreen.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Intent intent = new Intent(SplashScreen.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        }, SPLASH_DISPLAY_LENGTH);
    }
}
