package com.scube.msl.sessions;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * LoginSession manager for managing users session
 */
public class LoginSessionManager {
    public static final String USER_ID = "com.scube.dev6.apl_sales_support.USER_ID";
    public static final String LOGIN_SESSION = "com.scube.dev6.apl_sales_support.LOGIN_SESSION";
    private static final String PREF_NAME = "LoginPref";
    private static final String KEY_LOGIN = "isLoggedIn";
    private static final String KEY_ID = "id";
    private static final String KEY_NAME = "name";
    private static final String KEY_REFERENCE_NO = "ref_no";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASS = "pass";
    private static final String KEY_URL = "image_url";
    private static final String TAG_TOKEN = "tagtoken";
    private static final String KEY_REPORTING_EMAIL = "reporting_email";
    private static final String KEY_EMAIL_SIGNATURE = "email_signature";
    private static final String KEY_USER_DESIGNATION = "user_designation";
    private static final String SENT_TOKEN_TO_SERVER = "token_sent";
    private static final String KEY_VERSION_NAME = "version";
    private static final String KEY_SESSION_KEY = "sesskey";
    private static final String NO_OF_BADGE = "badges";
    private static final String KEY_USERNAME = "username";
    Context context;
    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    public LoginSessionManager(Context context) {
        this.context = context;
        preferences = context.getSharedPreferences(PREF_NAME, 0);
        editor = preferences.edit();
    }

    /**
     * @param context
     * @param userId     of logged in User
     * @param sessionKey key
     */
    public static void saveuserIDAndSessionKey(Context context, String userId, String sessionKey) {
        android.content.SharedPreferences preferences = context.getSharedPreferences(LOGIN_SESSION, Context.MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = preferences.edit();
        editor.putString(USER_ID, userId);
        editor.putString(KEY_SESSION_KEY, sessionKey);
        editor.commit();
    }

    public String getUser_profile() {
        return preferences.getString(KEY_USERNAME, null);
    }

    public void setVersionName(String versionName) {
        editor.putString(KEY_VERSION_NAME, versionName);
        editor.commit();
    }

    public void saveNoOfNotifications(int count) {
        editor.putInt(NO_OF_BADGE, count);
        editor.apply();
    }

    public String getKeyVersionName() {
        return preferences.getString(KEY_VERSION_NAME, null);
    }

    public boolean isSentTokenToServer() {
        return preferences.getBoolean(SENT_TOKEN_TO_SERVER, false);
    }

    public boolean saveDeviceToken(String token) {
        editor.putString(TAG_TOKEN, token);
        editor.apply();
        return true;
    }

    public void setSentTokenToServer(boolean doSend) {
        editor.putBoolean(SENT_TOKEN_TO_SERVER, doSend);
        editor.apply();
    }

    public void clearNotification() {
        editor.remove(NO_OF_BADGE);
        editor.commit();
    }

    /**
     * save user details and mark user as signed in
     *
     * @param id sales person's id
     * @param name sales person's name
     * @param userDesignation sales person's
     * @param email sales person's email
     * @param pass sales person's password
     * @param imageUrl profile picture imageUrl
     * @param reportingEmail reporting person emailId
     * @param emailSignature
     * @param sessionKey used to maintain session
     * @param username  sales person's Username
     */
    public void markUserLoggedIn(String id, String name, String userDesignation,
                                 String email, String pass, String imageUrl,
                                 String reportingEmail, String emailSignature,
                                 String sessionKey, String username) {
        editor.putString(KEY_ID, id);
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_USER_DESIGNATION, userDesignation);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PASS, pass);
        editor.putBoolean(KEY_LOGIN, true);
        editor.putString(KEY_URL, imageUrl);
        editor.putString(KEY_REPORTING_EMAIL, reportingEmail);
        editor.putString(KEY_EMAIL_SIGNATURE, emailSignature);
        editor.putString(KEY_SESSION_KEY, sessionKey);
        editor.putString(KEY_USERNAME, username);
        editor.apply();
    }

    public String getUserID(Context context) {
        android.content.SharedPreferences preferences = context.getSharedPreferences(LOGIN_SESSION, Context.MODE_PRIVATE);
        return preferences.getString(USER_ID, null);
    }

    public String getSeessionKey(Context context) {
        android.content.SharedPreferences preferences = context.getSharedPreferences(LOGIN_SESSION, Context.MODE_PRIVATE);
        return preferences.getString(KEY_SESSION_KEY, null);
    }

    public boolean isUserLoggedIn() {
        return preferences.getBoolean(KEY_LOGIN, false);
    }

    public String getUserId() {
        return preferences.getString(KEY_ID, null);
    }

    public String getUserName() {
        return preferences.getString(KEY_NAME, null);
    }

    public int getReferenceNumber() {
        return preferences.getInt(KEY_REFERENCE_NO, 0);
    }

    public void setReferenceNumber(String referenceNumber) {
        editor.putInt(KEY_REFERENCE_NO, Integer.parseInt(referenceNumber));
        editor.apply();
    }

    public void deleteAll() {
        editor.clear();
        editor.apply();
    }

    public String getImageUrl() {
        return preferences.getString(KEY_URL, null);
    }

    public String getEmail() {
        return preferences.getString(KEY_EMAIL, null);
    }

    public String getPassword() {
        return preferences.getString(KEY_PASS, null);
    }

    public String getFullName() {
        return preferences.getString(KEY_NAME, null);
    }

    public String getReportingEmails() {
        return (preferences.getString(KEY_REPORTING_EMAIL, "")).trim();
    }

    public String getEmailSignature() {
        return preferences.getString(KEY_EMAIL_SIGNATURE, null);
    }

    public String getUserDesignation() {
        return preferences.getString(KEY_USER_DESIGNATION, null);
    }
}
