package com.scube.msl.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Rect;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.StrictMode;
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import com.google.android.material.snackbar.Snackbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.gcm.GoogleCloudMessaging;
import com.google.android.gms.iid.InstanceID;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.InstallState;
import com.google.android.play.core.install.InstallStateUpdatedListener;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.InstallStatus;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.android.play.core.tasks.OnSuccessListener;
import com.google.android.play.core.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;
import com.google.firebase.messaging.FirebaseMessaging;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.AlarmLocationService;
import com.scube.msl.R;
import com.scube.msl.adapter.RecyclerViewAdapter;
import com.scube.msl.network.Connector;
import com.scube.msl.network.DatabaseSynchronizer;
import com.scube.msl.pojos.Products;
import com.scube.msl.pojos.location;
import com.scube.msl.receiver.NetworkChangeReceiver;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.sessions.ProductsSessionManager;
import com.scube.msl.sessions.SyncSessionManager;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.NetworkHelper;
import com.scube.msl.utils.ProgressDialogManager;
import com.scube.msl.utils.RecyclerViewItemClickListener;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Jsoup;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.util.Date;

import cz.msebera.android.httpclient.Header;
import de.hdodenhof.circleimageview.CircleImageView;

import static com.scube.msl.utils.Constants.IMAGE_INITIAL_URL;
//import com.crashlytics.android.Crashlytics;

/**
 * Main Activity for handling ModuleWise event
 */
public class MainActivity extends AppCompatActivity implements LocationListener,
        GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener {
    private static final long INTERVAL = 1000 * 10;
    private static final long FASTEST_INTERVAL = 1000 * 5;
    ProgressDialogManager dialogManager;
    LocationManager locationManager;
    String provider, currentVersion, id;
    String TAG = String.valueOf(MainActivity.this);
    LoginActivity loginActivity;
    LocationRequest mLocationRequest;
    GoogleApiClient mGoogleApiClient;
    Location mCurrentLocation;
    String mLastUpdateTime;
    String lat, lon;
    Intent intent;
    private BroadcastReceiver mNetworkReceiver;
    static TextView tv_check_connection, count;
    Boolean autostart = false;
    private CircleImageView imageView;
    private TextView tvWelcome;
    private RecyclerView recyclerView;
    private RecyclerView.ItemDecoration itemDecoration;
    private LoginSessionManager loginSessionManager;
    private SyncSessionManager syncSessionManager;
    private ImageView badge;
    private NetworkHelper networkHelper;
    private CardView faqs, cardNotification;
    RelativeLayout dasboard;
    DatabaseHandler handler;
    View rl_dash;
    Context context;
    AppUpdateManager appUpdateManager;
     String token = "";

    /**
     * ATTENTION: This was auto-generated to implement the App Indexing API.
     * See https://g.co/AppIndexing/AndroidStudio for more information.
     */
    @SuppressLint("RestrictedApi")
    protected void createLocationRequest() {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(INTERVAL);
        mLocationRequest.setFastestInterval(FASTEST_INTERVAL);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        try {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_new_main);
            loginActivity = new LoginActivity();
            context = this;
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);
            FirebaseApp.initializeApp(context);
            createLocationRequest();
            id = getIntent().getStringExtra("id");
            rl_dash = findViewById(R.id.rl_dash);
            rl_dash.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    return false;
                }
            });
            mGoogleApiClient = new GoogleApiClient.Builder(this)
                    .addApi(LocationServices.API)
                    .addConnectionCallbacks(this)
                    .addOnConnectionFailedListener(this)
                    .build();
//        checkAutostart();
            startService(new Intent(MainActivity.this, AlarmLocationService.class).putExtra("StartedBy", "Activity"));
            try {
                currentVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
            }
            locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            Criteria criteria = new Criteria();
            provider = locationManager.getBestProvider(criteria, false);
            checkAppVersionWithServer();
            checkForAppUpdate();
            networkHelper = new NetworkHelper(MainActivity.this);
            String refreshedToken = FirebaseInstanceId.getInstance().getToken();
            if (refreshedToken != null && refreshedToken.length() > 0) {
                Log.d("MyFirebaseInstanceID", refreshedToken);
            }
            initializeViews();
            submitInFailReqInBackground();
            if (!loginSessionManager.isSentTokenToServer()) {
                //Log.e("send 1", "");
                GoogleApiAvailability apiAvailability = GoogleApiAvailability.getInstance();
                int resultCode = apiAvailability.isGooglePlayServicesAvailable(this);
                if (resultCode != ConnectionResult.SUCCESS) {
                    if (apiAvailability.isUserResolvableError(resultCode)) {
                        apiAvailability.getErrorDialog(this, resultCode, 1972).show();
                    }
                } else {
                    //Log.e("sendTokenToServer", " main");
                    sendTokenToServer();
                }
            }
            setRecyclerViewAdapter();
            DatabaseSynchronizer synchronizer = new DatabaseSynchronizer(MainActivity.this, syncSessionManager);
            if (syncSessionManager.isFirstLogin()) synchronizer.synchronizeDatabase();
            faqs.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, ExpandableFAQActivity.class);
                    startActivity(intent);
                }
            });
            cardNotification.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    HideBadge();
                    Intent myIntent = new Intent(MainActivity.this, MessageListingActivity.class);
                    myIntent.putExtra("id", id);
                    startActivityForResult(myIntent, 0);
                }
            });
            dasboard = (RelativeLayout) findViewById(R.id.rl_dash);
            dasboard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, DashboardActivity.class));
                }
            });
        }
        catch(Exception e)
        {
            Toast.makeText(MainActivity.this,"Main :"+e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    /**
     * notification badge will hide after clicking on it it will suggest all notification is read
     */
    public void HideBadge() {
        count.setVisibility(View.GONE);
        badge.setVisibility(View.GONE);
        loginSessionManager.clearNotification();
    }

    /**
     * it will autostart background notification service as per Brand name
     */
 /*   private void checkAutostart() {
        String deviceName = android.os.Build.MODEL;
        String deviceMan = android.os.Build.MANUFACTURER;
        Log.e(deviceMan, deviceName);
        if (Build.BRAND.equalsIgnoreCase("xiaomi")) {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName("com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"));
            startActivity(intent);
        } else if (Build.BRAND.equalsIgnoreCase("Letv")) {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName("com.letv.android.letvsafe",
                    "com.letv.android.letvsafe.AutobootManageActivity"));
            startActivity(intent);
        } else if (Build.BRAND.equalsIgnoreCase("huawei")) {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName("com.huawei.systemmanager",
                    "com.huawei.systemmanager.optimize.process.ProtectActivity"));
            startActivity(intent);
        } else if (Build.BRAND.equalsIgnoreCase("oppo")) {
            try {
                Intent i = new Intent(Intent.ACTION_MAIN);
                i.setComponent(new ComponentName("com.oppo.safe",
                        "com.oppo.safe.permission.floatwindow.FloatWindowListActivity"));
                startActivity(i);
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    Intent intent = new Intent("action.coloros.safecenter.FloatWindowListActivity");
                    intent.setComponent(new ComponentName("com.coloros.safecenter",
                            "com.coloros.safecenter.permission.floatwindow.FloatWindowListActivity"));
                    startActivity(intent);
                } catch (Exception ee) {
                    ee.printStackTrace();
                    try {
                        Intent i = new Intent("com.coloros.safecenter");
                        i.setComponent(new ComponentName("com.coloros.safecenter",
                                "com.coloros.safecenter.sysfloatwindow.FloatWindowListActivity"));
                        startActivity(i);
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                }
            }
        } else if (Build.BRAND.equalsIgnoreCase("vivo")) {
            try {
                Intent intent = new Intent();
                intent.setComponent(new ComponentName("com.iqoo.secure",
                        "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"));
                startActivity(intent);
            } catch (Exception e) {
                try {
                    Intent intent = new Intent();
                    intent.setComponent(new ComponentName("com.vivo.permissionmanager",
                            "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"));
                    startActivity(intent);
                } catch (Exception ex) {
                    try {
                        Intent intent = new Intent();
                        intent.setClassName("com.iqoo.secure",
                                "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager");
                        startActivity(intent);
                    } catch (Exception exx) {
                        ex.printStackTrace();
                    }
                }
            }
        }
    }*/

    /**
     * Generate token for GCM Service
     */
    @SuppressLint("StaticFieldLeak")
    private void sendTokenToServer() {
        //Log.e("sendTokenToServer", "");
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected Void doInBackground(Void... params) {
                try {
                    InstanceID instanceID = InstanceID.getInstance(MainActivity.this);
//                    final String token = instanceID.getToken(getString(R.string.gcm_defaultSenderId),
//                            GoogleCloudMessaging.INSTANCE_ID_SCOPE, null);
//                    final String token =  instanceID.getToken("MSL","GCM");

                  FirebaseMessaging.getInstance().getToken().addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<String>() {
                      @Override
                      public void onSuccess(String s) {
//                          Toast.makeText(MainActivity.this, "s:"+s, Toast.LENGTH_SHORT).show();
                          token = s;
                      }
                  });
                    Log.e("token is", token);
                    // SEND THE TOKEN TO SERVER AND UPDATE SHARED PREFERENCES
                    if (token != null && token.length() > 0) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Connector connector = new Connector(MainActivity.this);
                                connector.setConnectionCompleteListener(new Connector.ConnectionCompleteListener() {
                                    @Override
                                    public void onSuccess(String str) {
                                        loginSessionManager.setSentTokenToServer(true);
                                    }

                                    @Override
                                    public void onFailure() {
                                    }
                                });
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        }.execute();
    }
    /**
     * Web Service for Signing Out Operation
     *
     * @param userId     user id of logged in user
     * @param sessionKey for maintaining user's session
     */
    private void logout(String userId, String sessionKey) {
        loginSessionManager.deleteAll();
        syncSessionManager.delete();
        new ProductsSessionManager(MainActivity.this).deleteAll();
        new DatabaseHandler(MainActivity.this).deleteDatabase();
        final ProgressDialogManager dialogManager = new ProgressDialogManager(MainActivity.this);
        dialogManager.showDialog();
        RequestParams params = new RequestParams();
        params.put("user_id", userId);
        params.put("sesskey", sessionKey);
        params.put("device_type", "android");
        try {
            params.put("lat", mCurrentLocation.getLatitude());
            params.put("long", mCurrentLocation.getLongitude());
        } catch (Exception e) {
            e.printStackTrace();
        }
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.post(Constants.LOGOUT_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                dialogManager.hideDialog();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable,
                                  JSONObject errorResponse) {
                dialogManager.hideDialog();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                dialogManager.hideDialog();
                try {
                    if (response.getString("status").equalsIgnoreCase("true")) {
                        runOnUiThread(new Runnable() {
                                          @Override
                                          public void run() {
                                              dialogManager.hideDialog();
                                          }
                                      }
                        );
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
        Toast.makeText(MainActivity.this, "Successfully logged out", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(MainActivity.this, LoginActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK));
        stopService(new Intent(MainActivity.this, AlarmLocationService.class));
    }
    private void initializeViews() {
        handler = new DatabaseHandler(MainActivity.this);
        badge = (ImageView) findViewById(R.id.icon_badge);
        count = (TextView) findViewById(R.id.count);
        faqs = (CardView) findViewById(R.id.cardFaq);
        cardNotification = (CardView) findViewById(R.id.cardNotification);
        mNetworkReceiver = new NetworkChangeReceiver();
        dialogManager = new ProgressDialogManager(MainActivity.this);
        recyclerView = (RecyclerView) findViewById(R.id.home_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        itemDecoration = new DividerItemDecoration(getApplicationContext(), LinearLayoutManager.VERTICAL);
        setRecyclerViewAdapter();
        imageView = (CircleImageView) findViewById(R.id.ivPhoto);
        tvWelcome = (TextView) findViewById(R.id.tvName);
        loginSessionManager = new LoginSessionManager(MainActivity.this);
        syncSessionManager = new SyncSessionManager(MainActivity.this);
        tvWelcome.setText(loginSessionManager.getUserName().toUpperCase());
        Picasso.Builder builder = new Picasso.Builder(this);
        builder.listener(new Picasso.Listener() {
            @Override
            public void onImageLoadFailed(Picasso picasso, Uri uri, Exception exception) {
                exception.printStackTrace();
            }
        });
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                startActivity(intent);
            }
        });
        if (loginSessionManager.getImageUrl().replaceAll(" ", "%20").startsWith("uploads")) {
            builder.build().load(IMAGE_INITIAL_URL + loginSessionManager.getImageUrl().replaceAll(" ", "%20")).into(imageView);
        } else {
            builder.build().load(loginSessionManager.getImageUrl().replaceAll(" ", "%20")).into(imageView);
        }
    }
    /**
     * Update the UI and handling onClick event and Redirected towards Activity as per position
     */
    public void setRecyclerViewAdapter() {
        final Class[] activities = {OutdoorEntryList.class,
                OrderBookingActivity.class,
                OutboxActivity.class,
                SettingsActivity.class};
        RecyclerViewAdapter adapter = new RecyclerViewAdapter(getApplicationContext());
        RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(this, 2);
        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.addItemDecoration(new GridSpacingItemDecoration(2, dpToPx(10), true));
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.setAdapter(adapter);
        //recyclerView.addItemDecoration(itemDecoration);
        adapter.notifyDataSetChanged();
        recyclerView.addOnItemTouchListener(new RecyclerViewItemClickListener(MainActivity.this, new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                if (networkHelper.isConnected()) {
                    if (position == 0) {
                        if (isAllPermissionGranted()) {
                            Intent myIntent = new Intent(MainActivity.this, OutdoorEntryList.class);
                            startActivityForResult(myIntent, 0);
                        } else {
                            ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_PHONE_STATE);
                        }
                    } else if (position == 1) {
                        if (isAllPermissionGranted_onlystorage()) {
                            Intent myIntent = new Intent(MainActivity.this, OrderBookingActivity.class);
                            startActivityForResult(myIntent, 0);
                        } else {
                            ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_PHONE_STATE);
                        }
                    } else if (position == 2) {
//                        if (isAllPermissionGranted()) {
                            Intent myIntent = new Intent(MainActivity.this, DailyExpensesList.class);
                            startActivityForResult(myIntent, 0);
//                        } else {
//                            ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_PHONE_STATE);
//                        }
                    } else if (position == 3) {
                        Intent myIntent = new Intent(MainActivity.this, ComplaintListActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else if (position == 4) {
                        Intent myIntent = new Intent(MainActivity.this, QueryListActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else if (position == 5) {
                        if (isAllPermissionGranted()) {
                        Intent myIntent = new Intent(MainActivity.this, DemoActivity.class);
                        startActivityForResult(myIntent, 0);
                        } else {
                            ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_PHONE_STATE);
                        }
                    } else if (position == 6) {
                        Intent myIntent = new Intent(MainActivity.this, OutboxActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else if (position == 7) {
                        Intent myIntent = new Intent(MainActivity.this, SettingsActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else if (position == 8) {
                        Intent myIntent = new Intent(MainActivity.this, ExpandableFAQActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else {
                        logout(loginSessionManager.getUserID(MainActivity.this), loginSessionManager.getSeessionKey(MainActivity.this));
                    }
                } else {
                    if (position == 0) {
//                        if (isAllPermissionGranted()) {
                            Intent myIntent = new Intent(MainActivity.this, OutdoorEntryList.class);
                            startActivityForResult(myIntent, 0);
//                        } else {
//                            ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_PHONE_STATE);
//                        }
                    } else if (position == 1) {
                        Toast.makeText(MainActivity.this, R.string.no_network_error, Toast.LENGTH_SHORT).show();
                        Intent myIntent = new Intent(MainActivity.this, OrderBookingActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else if (position == 2) {
//                        if (isAllPermissionGranted()) {
                            Intent myIntent = new Intent(MainActivity.this, DailyExpensesList.class);
                            startActivityForResult(myIntent, 0);
//                        } else {
//                            ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_PHONE_STATE);
//                        }
                    } else if (position == 3) {
                        Intent myIntent = new Intent(MainActivity.this, ComplaintListActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else if (position == 4) {
                        Intent myIntent = new Intent(MainActivity.this, QueryListActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else if (position == 5) {
                        Intent myIntent = new Intent(MainActivity.this, DemoActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else if (position == 6) {
                        Intent myIntent = new Intent(MainActivity.this, OutboxActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else if (position == 7) {
                        Intent myIntent = new Intent(MainActivity.this, SettingsActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else if (position == 8) {
                        Intent myIntent = new Intent(MainActivity.this, ExpandableFAQActivity.class);
                        startActivityForResult(myIntent, 0);
                    } else {
                        logout(loginSessionManager.getUserID(MainActivity.this), loginSessionManager.getSeessionKey(MainActivity.this));
                    }
                }
            }
        }));
    }

    /**
     * In Case Of Network issue reference number of Entries will get increment by 1 as per sequence.
     */
    private void submitInFailReqInBackground() {
        DatabaseHandler databaseHandler = new DatabaseHandler(MainActivity.this);
        Cursor cursor = databaseHandler.selectFailOrderEntries();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                File myFile = new File(cursor.getString(1));
                if (myFile.exists()) {
                    LoginSessionManager loginSessionManager = new LoginSessionManager(MainActivity.this);
                    int refNo = loginSessionManager.getReferenceNumber() + 1;
                    String userId = loginSessionManager.getUserId();
                    Connector connector = new Connector(MainActivity.this);
                    connector.updateReferenceNumberBackground(String.valueOf(refNo),
                            userId, myFile.getAbsolutePath(), cursor.getString(0), cursor.getString(2));
                }
            }
            cursor.close();
        }
    }


    /**
     * return boolean values to check permissions granted or not
     *
     * @return
     */
    public boolean isAllPermissionGranted() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                return true;
            } else {
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION}, 1);
                return false;
            }
        } else { //permission is automatically granted on sdk<23 upon installation
            return true;
        }
    }

    public boolean isAllPermissionGranted_onlystorage() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
//                Intent myIntent = new Intent(MainActivity.this, OrderBookingActivity.class);
//                startActivityForResult(myIntent, 0);
                return true;
            } else {
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.ACCESS_FINE_LOCATION}, 1);
                return false;
            }
        } else { //permission is automatically granted on sdk<23 upon installation
            return true;
        }
    }

    /**
     * Web Service to verify Server version Code with app version code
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
        client.post(MainActivity.this, Constants.URL_VERIFY_APP_VERSION, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                Products products = new Products();
                if (responseBody != null && responseBody.length > 0) {
                    try {
                        String serverVersion = new String(responseBody);
                        if (serverVersion.equals("false")) {
                            showUpdateAppDialog();
                            products.setIsVersionUpdated(serverVersion);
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

    @Override
    protected void onStart() {
        super.onStart();
        mGoogleApiClient.connect();
     //   Toast.makeText(MainActivity.this, "onStart", Toast.LENGTH_SHORT).show();
        checkForAppUpdate();
    }

    @Override
    protected void onStop() {
        super.onStop();
        mGoogleApiClient.disconnect();
        if (appUpdateManager != null && installStateUpdatedListener != null) {
            appUpdateManager.unregisterListener(installStateUpdatedListener);
        }
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
        startLocationUpdates();
    }

    @Override
    public void onConnectionSuspended(int i) {
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
    }

    @Override
    public void onLocationChanged(Location location) {
        Log.d(TAG, "Firing onLocationChanged..............................................");
        mCurrentLocation = location;
        mLastUpdateTime = DateFormat.getTimeInstance().format(new Date());
    }

    public void showUpdateAppDialog() {
        final AlertDialog.Builder alertDialog = new AlertDialog.Builder(this, R.style.MyDialogTheme);
        alertDialog.setTitle("Update App");
        alertDialog.setMessage("Please Update your app");
        alertDialog.setPositiveButton("Update", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                final String appPackageName = getPackageName(); // getPackageName() from Context or Activity object
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
                } catch (android.content.ActivityNotFoundException anfe) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
                }
            }
        });
        alertDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        alertDialog.setCancelable(true); // TODO : testing
        alertDialog.show();
    }

  /*  @Override
    protected void onResume() {
        super.onResume();
//        checkAppVersionWithServer();
    }*/

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        for (String permission : permissions) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
                //denied
                Log.e("denied", permission);
            } else {
                if (ActivityCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
                    //allowed
                    Log.e("allowed", permission);
                } else {
                    //set to never ask again
                    Log.e("set to never ask again", permission);
                    //do something here.
                    AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.AppCompatAlertDialogStyle);
                    builder.setTitle(R.string.info_title);
                    builder.setMessage(R.string.info_description);
                    builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    builder.setNegativeButton(R.string.setting, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:" + getPackageName()));
                            intent.addCategory(Intent.CATEGORY_DEFAULT);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            dialog.dismiss();
                        }
                    });
                    builder.show();
                }
            }
        }
    }

    /**
     * Starting location updates
     * Check whether location settings are satisfied and then
     * location updates will be requested
     */
    protected void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        PendingResult<Status> pendingResult = LocationServices.FusedLocationApi.requestLocationUpdates(
                mGoogleApiClient, mLocationRequest, this);
        Log.d(TAG, "location update started ..............: ");
    }

    /**
     * Converting dp to pixel
     */
    private int dpToPx(int dp) {
        Resources r = getResources();
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, r.getDisplayMetrics()));
    }

    @SuppressLint("StaticFieldLeak")
    private class GetVersionCode extends AsyncTask<Void, String, String> {
        @Override
        protected String doInBackground(Void... voids) {
            String newVersion = null;
            try {
                newVersion = Jsoup.connect("https://play.google.com/store/apps/details?id=" + MainActivity.this.getPackageName() + "&hl=it")
                        .timeout(30000)
                        .userAgent("Mozilla/5.0 (Windows; U; WindowsNT 5.1; en-US; rv1.8.1.6) Gecko/20070725 Firefox/2.0.0.6")
                        .referrer("http://www.google.com")
                        .get()
                        .select("div[itemprop=softwareVersion]")
                        .first()
                        .ownText();
            } catch (NumberFormatException e) {
                return newVersion;
            } catch (IOException e) {
                e.printStackTrace();
            }
            return newVersion;
        }

        @Override
        protected void onPostExecute(String onlineVersion) {
            super.onPostExecute(onlineVersion);
            try {
                if (onlineVersion != null && !onlineVersion.isEmpty()) {
                    if (Float.valueOf(currentVersion) < Float.valueOf(onlineVersion)) {
                        //show dialog
//                        showUpdateAppDialog();
                    }
                }
                Log.d("update", "Current version " + currentVersion + "playstore version " + onlineVersion);
            } catch (NumberFormatException e) {
                return;
            }
        }
    }

    /**
     * Layout item decoration for GridView
     */
    public static class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {
        private int spanCount;
        private int spacing;
        private boolean includeEdge;

        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view); // item position
            int column = position % spanCount; // item column
            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount; // spacing - column * ((1f / spanCount) * spacing)
                outRect.right = (column + 1) * spacing / spanCount; // (column + 1) * ((1f / spanCount) * spacing)
                if (position < spanCount) { // top edge
                    outRect.top = spacing;
                }
                outRect.bottom = spacing; // item bottom
            } else {
                outRect.left = column * spacing / spanCount; // column * ((1f / spanCount) * spacing)
                outRect.right = spacing - (column + 1) * spacing / spanCount; // spacing - (column + 1) * ((1f /    spanCount) * spacing)
                if (position >= spanCount) {
                    outRect.top = spacing; // item top
                }
            }
        }
    }

    private void checkForAppUpdate() {
        try {
            appUpdateManager = AppUpdateManagerFactory.create(MainActivity.this);
            appUpdateManager.registerListener(installStateUpdatedListener);
            // Returns an intent object that you use to check for an update.
            Task<AppUpdateInfo> appUpdateInfoTask = appUpdateManager.getAppUpdateInfo();
            // Checks whether the platform allows the specified type of update,
            // and current version staleness.
            appUpdateInfoTask.addOnSuccessListener(new OnSuccessListener<AppUpdateInfo>() {
                @Override
                public void onSuccess(AppUpdateInfo appUpdateInfo) {
                    if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                            && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                  /*  && appUpdateInfo.clientVersionStalenessDays() != null
                    && appUpdateInfo.clientVersionStalenessDays() >= 25
                    && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {*/
                        try {
                            appUpdateManager.startUpdateFlowForResult(
                                    appUpdateInfo,
                                    AppUpdateType.IMMEDIATE,
                                    MainActivity.this,
                                    1999);
                        } catch (IntentSender.SendIntentException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
        }
        catch(Exception e)
        {
            Toast.makeText(MainActivity.this, "Update error"+ e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1999) {
            if (resultCode != Activity.RESULT_OK) {
                Toast.makeText(this,
                        "App Update failed, please try again on the next app launch.",
                        Toast.LENGTH_SHORT)
                        .show();
            }

        }
    }

    @Override
    protected void onResume() {
        super.onResume();
     //   Toast.makeText(MainActivity.this, "onResume", Toast.LENGTH_SHORT).show();
        checkForAppUpdate();
       /* appUpdateManager
                .getAppUpdateInfo()
                .addOnSuccessListener(new OnSuccessListener<AppUpdateInfo>() {
                    @Override
                    public void onSuccess(AppUpdateInfo appUpdateInfo) {
                        // If the update is downloaded but not installed,
                        // notify the user to complete the update.
                        if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                            MainActivity.this.popupSnackbarForCompleteUpdate();
                        }
                    }
                });*/
    }



    /*@Override
    public void onStateUpdate(InstallState state) {
        if (state.installStatus() == InstallStatus.DOWNLOADED) {
            // After the update is downloaded, show a notification
            // and request user confirmation to restart the app.
            popupSnackbarForCompleteUpdate();
        }
    }*/

    InstallStateUpdatedListener installStateUpdatedListener = new
            InstallStateUpdatedListener() {
                @Override
                public void onStateUpdate(InstallState state) {
                    if (state.installStatus() == InstallStatus.DOWNLOADED){
                        appUpdateManager.completeUpdate();
                       // popupSnackbarForCompleteUpdate();
                    } else if (state.installStatus() == InstallStatus.INSTALLED){
                        if (appUpdateManager != null){
                            appUpdateManager.unregisterListener(installStateUpdatedListener);
                        }

                    } else {
                        Log.i(TAG, "InstallStateUpdatedListener: state: " + state.installStatus());
                    }
                }
            };

    /* Displays the snackbar notification and call to action. */
    private void popupSnackbarForCompleteUpdate() {
        Snackbar snackbar =
                Snackbar.make(
                        findViewById(android.R.id.content),
                        "An update has just been downloaded.",
                        Snackbar.LENGTH_INDEFINITE);
        snackbar.setAction("RESTART", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                appUpdateManager.completeUpdate();
            }
        });
        snackbar.setActionTextColor(
                getResources().getColor(R.color.colorPrimary));
        snackbar.show();
    }
}
