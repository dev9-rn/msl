package com.scube.msl.sessions;

import android.content.Context;
import android.content.SharedPreferences;
/**
 * SyncSessionManager class sync information about shared preference
 */
public class SyncSessionManager {
    private static final String isFirstLogin = "isFirstLogin";
    private static final String PREF_NAME = "DBSync";
    Context context;
    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    public SyncSessionManager(Context context) {
        this.context = context;
        preferences = context.getSharedPreferences(PREF_NAME, 0);
        editor = preferences.edit();
    }
    /**
     * Mark user is logged in for first time
     */
    public void markFirstLogin() {
        editor.putBoolean(isFirstLogin, false);
        editor.apply();
    }

    public boolean isFirstLogin() {
        return preferences.getBoolean(isFirstLogin, true);
    }

    /**
     * clear shared preferences data
     */
    public void delete() {
        editor.clear();
        editor.apply();
    }
}
