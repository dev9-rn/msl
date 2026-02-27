package com.scube.msl.sessions;

import android.content.Context;
import android.content.SharedPreferences;
/**
 * Maintaining synchronization log
 */
public class ProductsSessionManager {
    private static final String PREF_NAME = "ProductsPref";
    private static final String KEY_SYNC = "isSynchronized";
    Context context;
    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    /**
     * it will add products from api's if user logs in for the first time
     * @param context
     */
    public ProductsSessionManager(Context context) {
        this.context = context;
        preferences = context.getSharedPreferences(PREF_NAME, 0);
        editor = preferences.edit();
    }
    /**
     * update session manager i.e user synchronised for the first time
     */
    public void markFirstTimeSynchronized() {
        editor.putBoolean(KEY_SYNC, true);
        editor.apply();
    }
    public boolean isFirstTImeSynchronized() {
        return preferences.getBoolean(KEY_SYNC, false);
    }
    /**
     * clear shared preferences data
     */
    public void deleteAll() {
        editor.clear();
        editor.apply();
    }
}
