package com.scube.msl.activities;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.R;
import com.scube.msl.fragment.ShowInfoDialog;
import com.scube.msl.network.DatabaseSynchronizer;
import com.scube.msl.pojos.Products;
import com.scube.msl.sessions.ProductsSessionManager;
import com.scube.msl.utils.ConnectionDetector;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

import cz.msebera.android.httpclient.Header;

public class SettingsActivity extends AppCompatActivity {
    private static final String TAG = SettingsActivity.class.getName();
    TextView tvSyncNow, tvVersionName, tvUpdatedVersion, tvAndroidVersion, tvmodelNumber, lastSync, tvupdatedApp;
    boolean isInternetAvailable;
    String currentVersion, modelNumber, androidVersion;
    Button update;
    String formattedDate;
    DatabaseHandler databaseHandler;
    ArrayList<Products> productsArrayList;
    Context context;

    public SettingsActivity() throws PackageManager.NameNotFoundException {
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        initializeViews();
        context = this;
        checkAppVersionWithServer();
        modelNumber = Build.MODEL;
        androidVersion = Build.VERSION_CODES.class.getFields()[android.os.Build.VERSION.SDK_INT].getName();
        Calendar c = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        formattedDate = dateFormat.format(c.getTime());
        tvSyncNow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new CheckInternetTask().execute();
            }
        });
        PackageInfo pInfo = null;
        try {
            pInfo = context.getPackageManager().getPackageInfo(getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        String version = pInfo.versionName;
        tvVersionName.setText("Version Name " + version);
        tvAndroidVersion.setText("Android Version : " + androidVersion);
        tvmodelNumber.setText("Model Number : " + modelNumber);
        try {
            currentVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }

    private void showInfoDialog(String title, String message) {
        ShowInfoDialog infoDialog = new ShowInfoDialog();
        Bundle bundle = new Bundle();
        bundle.putString("title", title);
        bundle.putString("message", message);
        infoDialog.setArguments(bundle);
        infoDialog.show(getSupportFragmentManager(), "complaint");
    }

    private void initializeViews() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setTitle("Settings");
        setSupportActionBar(toolbar);
        tvSyncNow = (TextView) findViewById(R.id.tvSyncNow);
        tvVersionName = (TextView) findViewById(R.id.version_text);
        tvUpdatedVersion = (TextView) findViewById(R.id.updated_version_text);
        update = (Button) findViewById(R.id.updateBtn);
        tvAndroidVersion = (TextView) findViewById(R.id.android_version_text);
        tvmodelNumber = (TextView) findViewById(R.id.model_number_text);
        lastSync = (TextView) findViewById(R.id.last_sync_text);
        tvupdatedApp = (TextView) findViewById(R.id.updated_app_text);
    }

    /**
     * Web Api for checking app version with server version
     */
    private void checkAppVersionWithServer() {
        String version = null;
        RequestParams params = new RequestParams();
        try {
            PackageInfo pInfo = context.getPackageManager().getPackageInfo(getPackageName(), 0);
            version = pInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        params.put("version", version);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.setResponseTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        params.setForceMultipartEntityContentType(true);
        client.post(this, Constants.URL_VERIFY_APP_VERSION, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
//                Products products = new Products();
                if (responseBody != null && responseBody.length > 0) {
                    try {
                        String serverVersion = new String(responseBody);
                        if (serverVersion.equals("false")) {
                            tvUpdatedVersion.setText("New Version of app is Available Please Update");
                            update.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    final String appPackageName = getPackageName(); // getPackageName() from Context or Activity object
                                    try {
                                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
                                    } catch (android.content.ActivityNotFoundException anfe) {
                                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
                                    }
                                }
                            });
                        } else {
                            tvUpdatedVersion.setVisibility(View.GONE);
                            update.setVisibility(View.GONE);
                            tvupdatedApp.setVisibility(View.VISIBLE);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                error.printStackTrace();
            }
        });
    }

    /**
     * Sync Database for getting customers name details
     */
    private class CheckInternetTask extends AsyncTask<Void, Void, Boolean> {
        @Override
        protected void onPostExecute(Boolean aBoolean) {
            super.onPostExecute(aBoolean);
            if (isInternetAvailable) {
                //sagar001  first get sysn hit success responce
                new DatabaseHandler(SettingsActivity.this).deleteProductsDatabase();
                new ProductsSessionManager(SettingsActivity.this).deleteAll();
                new DatabaseSynchronizer(SettingsActivity.this).synchronizeDatabase();
                Toast.makeText(SettingsActivity.this, "Synchronization Completed", Toast.LENGTH_SHORT).show();
            } else {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showInfoDialog("Info", "Network not available.");
                    }
                });
            }
        }

        @Override
        protected Boolean doInBackground(Void... params) {
            ConnectionDetector detector = new ConnectionDetector(SettingsActivity.this);
            isInternetAvailable = detector.startDetection();
            return isInternetAvailable;
        }
    }
}
