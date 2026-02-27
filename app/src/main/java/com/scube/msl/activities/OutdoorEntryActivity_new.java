package com.scube.msl.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.PersistableBundle;
import android.os.StrictMode;
import android.provider.DocumentsContract;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.DialogFragment;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStatusCodes;
//import com.google.android.gms.location.places.Place;
//import com.google.android.gms.location.places.PlaceBuffer;
//import com.google.android.gms.location.places.Places;
//import com.google.android.gms.location.places.ui.PlaceAutocomplete;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;

import com.google.android.gms.maps.model.MarkerOptions;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.BuildConfig;
import com.scube.msl.R;
import com.scube.msl.fragment.EntrySubmittedDialog;
import com.scube.msl.fragment.SelectPicture;
import com.scube.msl.fragment.ShowInfoDialog;
import com.scube.msl.network.Connector;
import com.scube.msl.pojos.OrderBookingEntity;
import com.scube.msl.pojos.OutdoorEntry;
import com.scube.msl.pojos.location;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.FileUtils;
import com.scube.msl.utils.NetworkHelper;
import com.scube.msl.utils.ProgressDialogManager;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Pattern;

import cz.msebera.android.httpclient.Header;

import static com.scube.msl.activities.LoginActivity.REQUEST_CHECK_SETTINGS;

public class OutdoorEntryActivity_new extends AppCompatActivity implements EntrySubmittedDialog.NoticeDialogListener,
        LocationListener, GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, SelectPicture.PictureDialogListener {
    private static final String TAG = "MyTag";
    private static final String PLACES_API_BASE = "https://maps.googleapis.com/maps/api/place";
    private static final String TYPE_AUTOCOMPLETE = "/autocomplete";
    private static final String API_KEY = "AIzaSyA223ZUqOvNbC8lck50wxXASzqb9FlxXLw";
    private static final String OUT_JSON = "/json";
    private static final long INTERVAL = 1000 * 10;
    private static final long FASTEST_INTERVAL = 1000 * 5;
    final int PLACE_AUTOCOMPLETE_REQUEST_CODE = 1001;
    public ArrayList<OutdoorEntry> outdoorEntries = new ArrayList<OutdoorEntry>();
    EditText etDate, etContactPerson, etContactPersonEmail, /*etDesignation,*/
            etContactPersonNumber, /*etProductRecommended,*/
            etExpectedVolume, etPotentialVolume, etMom;
    AutoCompleteTextView etLocation, etCompanyName;
    ArrayAdapter<String> adapter;
    ArrayList<String> arr;
    TextView tvNewEntryId;
    ImageView ivVisitingCard;
    CheckBox cbImage;
    Spinner spinnerEntryStatus, spinnerQuantity, /*spinnerPayment,*/
            spinnerBusinessType;
    EditText[] editTexts;
    Button btnSubmit, btnClear;
    ImageView img_go;
    LoginSessionManager loginSessionManager;
    String gPlaceId = null;
    LatLng queriedLocation;
    Connector connector;
    String initials = "", str, customer_id = "";
    Uri uri = null;
    File imageFile;
    int currentapiVersion = android.os.Build.VERSION.SDK_INT;
    ArrayList<OrderBookingEntity> name_list;
    DatabaseHandler handler;
    //    public BusinessTypeAdapter businessTypeAdapter;
    Pattern regex = Pattern.compile("[$&+,:;=\\\\?@#|/'<>.^*()%!-]");
    Location mCurrentLocation;
    String mLastUpdateTime;
    LocationRequest mLocationRequest;
    GoogleApiClient mGoogleApiClient;
    private Context mContext;
    private GoogleApiClient googleApiClient;
    private int PICK_IMAGE_REQUEST = 1;
    private int REQUEST_IMAGE_CAPTURE = 2;
    private String uploadedImgPath;
    Dialog alertDialog;
    ProgressDialogManager dialogManager;
    private NetworkHelper networkHelper;
    //   private PlacesClient placesClient;
    SelectPicture pictureDialog;
    private String entered_loc_lat = "";
    private String entered_loc_lng = "";
    private final LocationListener locationListener = null;
    LocationManager locationManager;

    protected void createLocationRequest() {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(INTERVAL);
        mLocationRequest.setFastestInterval(FASTEST_INTERVAL);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = this;
        setContentView(R.layout.activity_outdoor_entry);
        initializeViews();
        checkIfLocationEnabled();
        StrictMode.VmPolicy.Builder builder1 = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder1.build());
        getnamesuggestions();
        createLocationRequest();
        mGoogleApiClient = new GoogleApiClient.Builder(this)
                .addApi(LocationServices.API)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .build();
        //Check if activity is started from list, if yes hide the buttons.
        Bundle data = getIntent().getExtras();
        if (data != null) {
            if (data.containsKey("entry_id")) {
                //Hide the buttons
                btnSubmit.setVisibility(View.GONE);
                btnClear.setVisibility(View.GONE);
                //Set the data in the edit texts
                tvNewEntryId.setText(data.getString("entry_id"));
                etCompanyName.setText(data.getString("company_name"));
                etLocation.setText(data.getString("location"));
                etContactPerson.setText(data.getString("contact_person"));
                etContactPersonEmail.setText(data.getString("cp_email"));
//                etDesignation.setText(data.getString("designation"));
                etContactPersonNumber.setText(data.getString("cp_number"));
//                etProductRecommended.setText(data.getString("product_recommended"));
                etExpectedVolume.setText(data.getString("expected_volume"));
                etPotentialVolume.setText(data.getString("potential_volume"));
                etMom.setText(data.getString("mom"));
                etDate.setText(data.getString("date"));
                String entryStatus = data.getString("entry_status");
                ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this, R.array.lead_status, android.R.layout.simple_spinner_item);
                statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerEntryStatus.setAdapter(statusAdapter);
                if (!entryStatus.equals(null)) {
                    int spinnerPosition = statusAdapter.getPosition(entryStatus);
                    spinnerEntryStatus.setSelection(spinnerPosition);
                }
                String typeOfBusiness = data.getString("type_of_business");
                ArrayAdapter<CharSequence> businessTypeAdapter = ArrayAdapter.createFromResource(this, R.array.types_of_business, android.R.layout.simple_spinner_item);
                businessTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerBusinessType.setAdapter(businessTypeAdapter);
                if (!typeOfBusiness.equals(null)) {
                    int spinnerPosition = businessTypeAdapter.getPosition(typeOfBusiness);
                    spinnerBusinessType.setSelection(spinnerPosition);
                }
                String quantity = data.getString("category");
                ArrayAdapter<CharSequence> quantityAdapter = ArrayAdapter.createFromResource(this, R.array.quentity_array, android.R.layout.simple_spinner_item);
                quantityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerQuantity.setAdapter(quantityAdapter);
                if (!quantity.equals(null)) {
                    int spinnerPosition = quantityAdapter.getPosition(quantity);
                    spinnerQuantity.setSelection(spinnerPosition);
                }
                //sagar
                final String imgLink = data.getString("file_path");
                if (!data.getString("file_path").equals("null")) {
                    Picasso.Builder builder = new Picasso.Builder(this);
                    builder.listener(new Picasso.Listener() {
                        @Override
                        public void onImageLoadFailed(Picasso picasso, Uri uri, Exception exception) {
                            ivVisitingCard.setVisibility(View.GONE);
                            exception.printStackTrace();
                        }
                    });
                    cbImage.setChecked(true);
                    ivVisitingCard.setVisibility(View.VISIBLE);
                    builder.build().load(data.getString("file_path").replaceAll(" ", "%20")).into(ivVisitingCard);
                } else {
                    cbImage.setChecked(false);
                    ivVisitingCard.setVisibility(View.GONE);
                }
                ivVisitingCard.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        enlargeImage(imgLink);
                    }
                });
            }
            desabelAll();
        } else {
            connector.getEntryId(loginSessionManager.getUserId(), loginSessionManager.getUserName());
            String fullName = loginSessionManager.getFullName().toUpperCase();
            String[] name = fullName.split(" ");
            for (String aName : name) {
                initials += aName.substring(0, 1);
            }
            connector.setReferenceFetchedListener(new Connector.ReferenceFetchedListener() {
                @Override
                public void onSuccess(String complaintId) {
                    str = "OD-" + initials + "-" + complaintId;
                    tvNewEntryId.setText("Entry ID: " + str);
                }

                @Override
                public void onFailure() {
                    str = "OD-" + initials + "-" + new Random().nextInt(Integer.SIZE - 1);
                    tvNewEntryId.setText("Entry ID: " + str);
                }
            });
            btnClear.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    clearAllEditTexts();
                }
            });
            btnSubmit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
//                    btnSubmit.setEnabled(false);
                    if (etDate.getText().toString().trim().length() == 0) {
                        Toast.makeText(mContext, "Please Select Date", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (etLocation.getText().toString().trim().length() == 0) {
                        Toast.makeText(mContext, "Please Select Location", Toast.LENGTH_SHORT).show();
                        return;
                    } else {
                        fetchEnteredLocation(gPlaceId);
                    }
                    if (etCompanyName.getText().toString().trim().length() == 0) {
                        Toast.makeText(mContext, "Please enter Customer Company name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (etContactPerson.getText().toString().trim().length() == 0) {
                        Toast.makeText(mContext, "Please enter Customer Name", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (etContactPersonNumber.getText().length() != 10) {
                        if (etContactPersonNumber.getText().length() != 13) {
                            Toast.makeText(mContext, "Invalid mobile number.(Please enter either 10 or 13 digit number)", Toast.LENGTH_LONG).show();
                            return;
                        }
                    }
                    if (!isValidEmail(etContactPersonEmail.getText().toString())) {
                        Toast.makeText(mContext, "Please enter valid Contact Person email id", Toast.LENGTH_LONG).show();
                        return;
                    }
//                    if(etMom.getText().toString().trim().length() == 0)
//                    {
//                        Toast.makeText(mContext, "Please enter MOM", Toast.LENGTH_SHORT).show();
//                        return;
//                    }
                    if (networkHelper.isConnected()) {
                        dialogManager.showDialog();
                        checkIfLocationEnabled();
                    } else {
                        showInfoDialog("Network Error", "Internet Not Available");
                    }
                }
            });
            img_go.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!(etCompanyName.getText().toString().trim().equals(""))) {
                        customer_id = "";
                        etContactPerson.setText("");
                        etContactPersonNumber.setText("");
                        etContactPersonEmail.setText("");
                        for (int i = 0; i < name_list.size(); i++) {
                            if (etCompanyName.getText().toString().equals(name_list.get(i).getCustomer_name())) {
                                customer_id = name_list.get(i).getCustomer_id();
                            }
                        }
                        if (!customer_id.equalsIgnoreCase("")) {
                            getcompanysuggestions(customer_id);
                        } else {
                            Toast.makeText(mContext, "Customer Not Found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(mContext, "Enter Company name", Toast.LENGTH_SHORT).show();
                    }
                }

            });
            etDate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showDatePickerDialog();
                }
            });
            cbImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                   /* if (isChecked) {
                        SelectPicture pictureDialog = new SelectPicture();
                        pictureDialog.show(getSupportFragmentManager(), "od");
                    } else ivVisitingCard.setVisibility(View.GONE);
                }*/
                    if (isChecked) {
                        if (isAllPermissionGranted()) {
                            pictureDialog = new SelectPicture();
                            pictureDialog.show(getSupportFragmentManager(), "od");


                        }
                    } else ivVisitingCard.setVisibility(View.GONE);
                }
            });

        }
    }

    public boolean isLocationPermissionGranted() {
        if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {

            cbImage.setChecked(true);
            return true;
        } else {
            cbImage.setChecked(false);
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.CAMERA}, 2);
            return false;
        }
    }


    public boolean isAllPermissionGranted() {
        if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {

            cbImage.setChecked(true);
            return true;
        } else {
            cbImage.setChecked(false);
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE,Manifest.permission.CAMERA}, 1);
            return false;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1) {
            for (String permission : permissions) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
                    //denied
                    Toast.makeText(mContext, "Permission to access storage and camera is required to upload image!!!", Toast.LENGTH_LONG).show();
                    Log.e("denied", permission);
                } else {
                    if (ActivityCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
                        //allowed
                        Log.e("allowed", permission);
//                    Toast.makeText(mContext, "allowed", Toast.LENGTH_SHORT).show();
//                    SelectPicture pictureDialog = new SelectPicture();
//                    pictureDialog.show(getSupportFragmentManager(), "od");
                        cbImage.setChecked(true);
                    } else {
                        //set to never ask again
                        Log.e("set to never ask again", permission);
                        //do something here.
                        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this, R.style.AppCompatAlertDialogStyle);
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
        } else if (requestCode == 2) {
            for (String permission : permissions) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
                    //denied
                    Toast.makeText(mContext, "Permission to Location is required to make entry!!!", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(this, MainActivity.class));

                    Log.e("denied", permission);
                } else {
                    if (ActivityCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
                        //allowed
                        Toast.makeText(mContext, "Location Permission granted", Toast.LENGTH_SHORT).show();
                        startLocationUpdates();

                    }
                }
            }
        }
    }

    public void checkIfLocationEnabled() {
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                !locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            // Build the alert dialog
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("location Services Not Active");
            builder.setMessage("Please enable location Services and GPS");
            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialogInterface, int i) {
                    displayLocationSettingsRequest(OutdoorEntryActivity_new.this);
                    // Show location settings when the user acknowledges the alert dialog
                    /*Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    startActivity(intent);*/
                    checkFieldsAndSubmit();
                }
            });
            builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface paramDialogInterface, int paramInt) {
                    finish();
                }
            });
            builder.setCancelable(false);
            alertDialog = builder.create();
            alertDialog.setCanceledOnTouchOutside(false);
            alertDialog.show();
        }
        checkFieldsAndSubmit();
    }

    /**
     * @param context state current Activity
     */
    private void displayLocationSettingsRequest(Context context) {
        GoogleApiClient googleApiClient = new GoogleApiClient.Builder(context)
                .addApi(LocationServices.API).build();
        googleApiClient.connect();
        //  LocationRequest locationRequest = LocationRequest.create();
        LocationRequest locationRequest = new LocationRequest();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(1000);
        locationRequest.setFastestInterval(1000 / 2);
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);
        builder.setAlwaysShow(true);
        PendingResult<LocationSettingsResult> result = LocationServices.SettingsApi.checkLocationSettings(googleApiClient, builder.build());
        result.setResultCallback(new ResultCallback<LocationSettingsResult>() {
            @Override
            public void onResult(LocationSettingsResult result) {
                final Status status = result.getStatus();
                switch (status.getStatusCode()) {
                    case LocationSettingsStatusCodes.SUCCESS:
                        Log.i(TAG, "All location settings are satisfied.");
                        break;
                    case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                        Log.i(TAG, "location settings are not satisfied. Show the user a dialog to upgrade location settings ");
                        try {
                            // Show the dialog by calling startResolutionForResult(), and check the result
                            // in onActivityResult().
                            status.startResolutionForResult(OutdoorEntryActivity_new.this, REQUEST_CHECK_SETTINGS);
                        } catch (IntentSender.SendIntentException e) {
                            Log.i(TAG, "PendingIntent unable to execute request.");
                        }
                        break;
                    case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                        Log.i(TAG, "location settings are inadequate, and cannot be fixed here. Dialog not created.");
                        break;
                }
            }
        });
    }

    public static boolean isValidEmail(CharSequence target) {
        return (!TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches());
    }

    /**
     * image Picker dialog
     */
    private void chooseImage() {
        ivVisitingCard.setVisibility(View.VISIBLE);
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    /**
     * @param requestCode Request code for choosing files
     * @param resultCode  Result code of the files returned by the request
     * @param data        Intent returned by the request
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            uri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                ivVisitingCard.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else if (requestCode == REQUEST_IMAGE_CAPTURE) {
            uri = Uri.fromFile(imageFile);
//            uri = FileProvider.getUriForFile(mContext, BuildConfig.APPLICATION_ID,imageFile);
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                ivVisitingCard.setVisibility(View.VISIBLE);
                ivVisitingCard.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else cbImage.setChecked(false);
        if (requestCode == PLACE_AUTOCOMPLETE_REQUEST_CODE) {
            Toast.makeText(mContext, "places autocomplete set", Toast.LENGTH_SHORT).show();
           /* if (resultCode == RESULT_OK) {
                Place place = PlaceAutocomplete.getPlace(this, data);
                queriedLocation = place.getLatLng();
                Log.i(TAG, "Place: " + place.getName());
            } else if (resultCode == PlaceAutocomplete.RESULT_ERROR) {
                Status status = PlaceAutocomplete.getStatus(this, data);
                Log.i(TAG, status.getStatusMessage());
            } else if (resultCode == RESULT_CANCELED) {
                // The user canceled the operation.
            }*/
        }
    }

    /**
     * after submitting all details editText fields gets cleared
     */
    private void clearAllEditTexts() {
        for (int i = 0; i < editTexts.length; i++) {
            editTexts[i].setText("");
        }
        etContactPersonNumber.setText("");
        editTexts[0].requestFocus();
        getOutdoorEntry().setFilePath(null);
        ivVisitingCard.setVisibility(View.GONE);
        spinnerQuantity.setSelection(0);
        spinnerBusinessType.setSelection(0);
        etContactPersonEmail.setText("");
        cbImage.setChecked(false);
        etMom.setText("");
        etCompanyName.setText("");


    }

    /**
     * validation of emailID
     */
    private void checkFieldsAndSubmit() {
        try {
            int isEmpty = fieldsNotEmpty();
            if (isEmpty == -1) {
                if (isValidEmail(etContactPersonEmail.getText().toString())) {
                    if (etContactPersonNumber.length() == 10 || etContactPersonNumber.length() == 13) {

//                        Toast.makeText(mContext, "success---"+entered_loc_lat+"--"+entered_loc_lng, Toast.LENGTH_LONG).show();
                        dialogManager.hideDialog();
                        insertOutDoorEntry(getOutdoorEntry());
//                        establishConnection();
                    } else {
                        etContactPersonNumber.setError("Please Enter Valid Contact Number");
//                        queriedLocation = null;
                    }
                } else {
                    etContactPersonEmail.setError("Please Enter Valid Email Address");

                }
            } else {
                editTexts[isEmpty].setError("This field is mandatory!");
                editTexts[isEmpty].requestFocus();

            }
        } catch (Exception e) {
            e.printStackTrace();
            new AlertDialog.Builder(mContext)
                    .setTitle("Exception!")
                    .setMessage(e.getMessage())
                    .show();

            Toast.makeText(mContext, "Unable to submit, Please try later.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * inserting entry into local DB
     */
//    private void insertToLocalDatabase() {
//        DatabaseHandler handler = new DatabaseHandler(mContext);
//        OutdoorEntry outEntry = getOutdoorEntry();
//        outEntry.setFilePath(uploadedImgPath);
//        //Log.e("uploadImg",""+outEntry.getFilePath());
//        handler.insertOutdoorEntry(outEntry);
//        //handler.insertOrderEntry(getOutdoorEntry());
//    }

    private int fieldsNotEmpty() {
        String text;
        for (int i = 0; i < editTexts.length; i++) {
            text = editTexts[i].getText().toString();
            if (text.equals("") || text.isEmpty())
                return i;
        }
        return -1;
    }

    /**
     * Implementing API which add new entry on server
     */
    private void establishConnection() {
        // final ProgressDialogManager dialogManager = new ProgressDialogManager(mContext);
        Connector connector = new Connector(mContext);
        // dialogManager.showDialog();
//        connector.setConnectionCompleteListener(new Connector.ConnectionCompleteListener() {
//            @Override
//            public void onSuccess(String str) {
////                btnSubmit.setEnabled(true);
//                dialogManager.hideDialog();
//                try {
//                    JSONObject jobj = new JSONObject(str);
//                    uploadedImgPath = jobj.getString("image_url");
//                    //Log.e("uploadedImgPath",""+uploadedImgPath);
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }
//                insertToLocalDatabase();
//                EntrySubmittedDialog entrySubmittedDialog = new EntrySubmittedDialog();
//                entrySubmittedDialog.show(getSupportFragmentManager(), "entry");
//                Toast.makeText(mContext, "Outdoor Entry Added Successfully", Toast.LENGTH_LONG).show();
//            }
//
//            @Override
//            public void onFailure() {
////                btnSubmit.setEnabled(true);
//                dialogManager.hideDialog();
//
//
////                Toast.makeText(mContext, "Failed to submit.", Toast.LENGTH_LONG).show();
//            }
//        });

//        connector.insertOutDoorEntry(getOutdoorEntry());
        insertOutDoorEntry(getOutdoorEntry());
    }

    public void insertOutDoorEntry(OutdoorEntry entry) {
        RequestParams params = new RequestParams();
        params.put("entryId", entry.getEntryId());
        params.put("userId", new LoginSessionManager(OutdoorEntryActivity_new.this).getUserId());
        params.put("customerName", entry.getCustomerCompanyName());
        params.put("location", entry.getLocation());
        params.put("contact_person", entry.getContactPerson());
        params.put("cp_email", entry.getEmailId());
        params.put("designation", entry.getDesignation() != null ? entry.getDesignation() : "");
        params.put("cp_number", entry.getContactNumber()/* != null ? entry.getContactNumber() : ""*/);
        params.put("product_recommended", entry.getProduct());
        params.put("expected_volume", entry.getVolume());
        params.put("potential_volume", entry.getPotentialVolume());
        params.put("mom", entry.getMom());
        params.put("date", entry.getDate());

        params.put("category", entry.getQuantityCategory());
        params.put("payment_category", entry.getPaymentCategory());
        params.put("type_of_business", entry.getTypeOfBusiness());
        params.put("entry_status", entry.getEntryStatus());
        params.put("version", BuildConfig.VERSION_NAME);
        try {
            params.put("clatitude", entry.getcLatitude());
            params.put("clongitude", entry.getcLongitude());

             params.put("latitude", entry.getLatitude());
//            params.put("latitude", "");
             params.put("longitude", entry.getLongitude());
//            params.put("longitude", "");
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (entry.getFilePath() == null)
            params.put("file", "null");
        else {
            try {
                params.put("file", new File(entry.getFilePath()));
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                params.put("file", "null");
            }
        }
       Log.e("final locations",entry.getLatitude()+"---"+entry.getLongitude());
        runRequest(params, Constants.OUTDOOR_ENTRY_URL);
    }


    private void runRequest(RequestParams params, String urlToHit) {
        btnSubmit.setEnabled(false);
        AsyncHttpClient client = new AsyncHttpClient();
        dialogManager.showDialog();
        client.setTimeout(30000);
        client.setResponseTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        params.setForceMultipartEntityContentType(true);
        client.post(OutdoorEntryActivity_new.this, urlToHit, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                dialogManager.hideDialog();
                if (responseBody != null && responseBody.length > 0) {
                    try {
                        JSONObject jsonObj = new JSONObject(new String(responseBody));
                        if (jsonObj.get("status").equals("true")) {
//                            String temp = jsonObj.toString();
//                            if (jsonObj.has("images")) {
//                                listener.onSuccess(jsonObj.getString("images"));
//                            } else {
//                                listener.onSuccess(temp);
//                            }
                            Toast.makeText(OutdoorEntryActivity_new.this, "Entry Submitted Successfully", Toast.LENGTH_SHORT).show();
                            btnSubmit.setEnabled(true);
                            new AlertDialog.Builder(mContext)
                                    .setTitle("Entry added successfully!")
                                    .setMessage("Do you want to make another entry")

                                    // Specifying a listener allows you to take an action before dismissing the dialog.
                                    // The dialog is automatically dismissed when a dialog button is clicked.
                                    .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int which) {
                                            clearAllEditTexts();
                                        }
                                    })

                                    // A null listener allows the button to dismiss the dialog and take no further action.
                                    .setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            Intent myIntent = new Intent(OutdoorEntryActivity_new.this, OutdoorEntryList.class);
                                            startActivity(myIntent);
                                            finish();
                                        }
                                    })
//                                    .setIcon(android.R.drawable.ic_dialog_alert)
                                    .show();
                        } else {
                            Toast.makeText(OutdoorEntryActivity_new.this, "" + jsonObj.get("msg"), Toast.LENGTH_SHORT).show();
                            btnSubmit.setEnabled(true);
//                            listener.onFailure();
                        }
                    } catch (Exception e) {
                        dialogManager.hideDialog();
//                        listener.onFailure();
                        e.printStackTrace();
                    }

                }
                else {
//                    listener.onFailure();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
//                listener.onFailure();
                Toast.makeText(OutdoorEntryActivity_new.this, "Some error occurred", Toast.LENGTH_SHORT).show();
                btnSubmit.setEnabled(true);
                dialogManager.hideDialog();
            }
        });
    }

    /**
     * @return object contain data of outdoor entry
     */
    private OutdoorEntry getOutdoorEntry() {

        OutdoorEntry entry = new OutdoorEntry();
        entry.setEntryId(str);
        entry.setCustomerCompanyName(etCompanyName.getText().toString());
        entry.setLocation(etLocation.getText().toString());
        try {
            String s = convertDate(etDate.getText().toString());
            Log.e("Entry", etDate.getText().toString());
            entry.setDate(s);
            Log.e("Entry", "Success");
        } catch (ParseException e) {
            e.printStackTrace();
            entry.setDate(etDate.getText().toString());
            Log.e("Entry", "Fail");
        }
        entry.setContactPerson(etContactPerson.getText().toString());
        entry.setContactNumber(etContactPersonNumber.getText().toString());
        entry.setEmailId(etContactPersonEmail.getText().toString());
        entry.setDesignation("");
        entry.setVolume(etExpectedVolume.getText().toString());
        entry.setPotentialVolume(etPotentialVolume.getText().toString());
        entry.setProduct("");
        entry.setMom(etMom.getText().toString());
        entry.setQuantityCategory(spinnerQuantity.getSelectedItem().toString());
        entry.setPaymentCategory("");
        entry.setTypeOfBusiness(spinnerBusinessType.getSelectedItem().toString());
        entry.setEntryStatus(spinnerEntryStatus.getSelectedItem().toString());
        if (cbImage.isChecked()) {
            if (currentapiVersion < Build.VERSION_CODES.KITKAT) {
                String[] projection = {MediaStore.Images.Media.DATA};
                Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
                cursor.moveToFirst();
                int columnIndex = cursor.getColumnIndex(projection[0]);
                entry.setFilePath(compressFile(cursor.getString(columnIndex)).getPath());
                cursor.close();
            } else {
//                entry.setFilePath(compressFile(FileUtils.getPath(this, uri)).getPath());
                String fp = getPathAPI19(getApplicationContext(), uri);
                Log.e("outdoor image", fp);
                entry.setFilePath(compressFile(getPathAPI19(getApplicationContext(), uri)).getPath());
            }
        } else entry.setFilePath(null);
//
        //sailaja
        try {
            entry.setcLatitude(Double.parseDouble(entered_loc_lat));
            entry.setcLongitude(Double.parseDouble(entered_loc_lng));
        } catch (Exception e) {
            e.printStackTrace();
        }


        if (mCurrentLocation != null) {
            Log.e("current location", mCurrentLocation.getLatitude()+"---"+mCurrentLocation.getLongitude());
            entry.setLatitude("" + mCurrentLocation.getLatitude());
            entry.setLongitude("" + mCurrentLocation.getLongitude());
        } else {
            entry.setLatitude("");
            entry.setLongitude("");
        }
        //sagar
        return entry;
    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    public static String getPathAPI19(Context context, Uri uri) {
        String filePath = "";
        try {

            String fileId = DocumentsContract.getDocumentId(uri);
            // Split at colon, use second item in the array
            String id = fileId.split(":")[1];
            String[] column = {MediaStore.Images.Media.DATA};
            String selector = MediaStore.Images.Media._ID + "=?";
            Cursor cursor = context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    column, selector, new String[]{id}, null);
            int columnIndex = cursor.getColumnIndex(column[0]);
            if (cursor.moveToFirst()) {
                filePath = cursor.getString(columnIndex);
            }
            cursor.close();
        } catch (Exception e) {
            return uri.getPath();
        }

        return filePath;
    }

    private String convertDate(String date) throws ParseException {
        DateFormat originalFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);
        @SuppressLint("SimpleDateFormat") DateFormat targetFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date1 = originalFormat.parse(date);
        String formattedDate = targetFormat.format(date1);  // 20120821
        Log.e("Insert", formattedDate);
        return formattedDate;
    }

    private File compressFile(String filePath) {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            File directory = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + File.separator + "Pictures");
            File imageFile = new File(directory, "IMG_COMPRESSED_" + timeStamp + ".jpg");
            Bitmap bitmap = BitmapFactory.decodeFile(filePath);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 40, bos);
            FileOutputStream outputStream = new FileOutputStream(imageFile);
            outputStream.write(bos.toByteArray());
            outputStream.flush();
            outputStream.close();
            Log.e("image file size",  Integer.parseInt(String.valueOf(imageFile.length()/1024))+"");
            return imageFile;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * to receive a callback when the user sets the date.
     */
    private void showDatePickerDialog() {
        Calendar newCalendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(mContext, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar date = Calendar.getInstance();
                date.set(year, monthOfYear, dayOfMonth);
                etDate.setText(new SimpleDateFormat("dd-MM-yyyy").format(date.getTime()));
            }
        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
        DatePicker datePicker = datePickerDialog.getDatePicker();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -6);
        datePicker.setMinDate(cal.getTimeInMillis());
        datePicker.setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void initializeViews() {
        setupToolbar();
        //placesClient = com.google.android.libraries.places.api.Places.createClient(mContext);
        networkHelper = new NetworkHelper(mContext);
        loginSessionManager = new LoginSessionManager(mContext);
        dialogManager = new ProgressDialogManager(mContext);
        arr = new ArrayList<String>();
        name_list = new ArrayList<OrderBookingEntity>();
        etCompanyName = (AutoCompleteTextView) findViewById(R.id.etCompanyName);
        adapter = new ArrayAdapter<String>
                (mContext, android.R.layout.select_dialog_item, arr);
        etLocation = (AutoCompleteTextView) findViewById(R.id.etLocation);
        etLocation.setAdapter(new GooglePlacesAutocompleteAdapter(this, R.layout.address_list_item));

        etDate = (EditText) findViewById(R.id.etDate);
        etContactPerson = (EditText) findViewById(R.id.etContactPerson);
        etContactPersonEmail = (EditText) findViewById(R.id.etContactPersonEmail);
//
        etContactPersonNumber = (EditText) findViewById(R.id.etContactPersonNumber);
//
        etExpectedVolume = (EditText) findViewById(R.id.etExpectedVolume);
        etPotentialVolume = (EditText) findViewById(R.id.etPotentialVolume);
        etMom = (EditText) findViewById(R.id.etMom);
        spinnerQuantity = (Spinner) findViewById(R.id.spinnerQuantity);
        spinnerBusinessType = (Spinner) findViewById(R.id.spinnerBusinessTypes);
        btnSubmit = (Button) findViewById(R.id.btn_outdoor_submit);
//
        cbImage = (CheckBox) findViewById(R.id.checkBoxImage);
        img_go = (ImageView) findViewById(R.id.img_go);
        ivVisitingCard = (ImageView) findViewById(R.id.ivVisitingCard);
        tvNewEntryId = (TextView) findViewById(R.id.tvNewEntryId);
        btnClear = (Button) findViewById(R.id.btn_outdoor_clear);
        connector = new Connector(mContext);
        spinnerEntryStatus = (Spinner) findViewById(R.id.spinnerEntryStatus);

        editTexts = new EditText[]{etLocation, etDate, etContactPerson};
//


    }

    private void setupToolbar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setTitle("Outdoor Entries");
        setSupportActionBar(toolbar);
    }

    @Override
    public void onDialogPositiveClick(DialogFragment dialog) {
        dialog.getDialog().cancel();
        clearAllEditTexts();
    }

    @Override
    public void onDialogNegativeClick(DialogFragment dialog) {
        dialog.getDialog().cancel();
        finish();
    }

    /*private ArrayList<LocalPlaces> getPredictions(CharSequence constraint) {

        final ArrayList<LocalPlaces> resultList = new ArrayList<>();
        ArrayList<LocalPlaces> places = null;
        LocalPlaces place;
        // Create a new token for the autocomplete session. Pass this to FindAutocompletePredictionsRequest,
        // and once again when the user makes a selection (for example when calling fetchPlace()).
        AutocompleteSessionToken token = AutocompleteSessionToken.newInstance();

        //https://gist.github.com/graydon/11198540
        // Use the builder to create a FindAutocompletePredictionsRequest.
        FindAutocompletePredictionsRequest request = FindAutocompletePredictionsRequest.builder()
                // Call either setLocationBias() OR setLocationRestriction().
                //.setLocationBias(bounds)
                //.setCountry("BD")
                //.setTypeFilter(TypeFilter.ADDRESS)
                .setSessionToken(token)
                .setQuery(constraint.toString())
                .build();

        Task<FindAutocompletePredictionsResponse> autocompletePredictions = placesClient.findAutocompletePredictions(request);

        // This method should have been called off the main UI thread. Block and wait for at most
        // 60s for a result from the API.
        try {
            Tasks.await(autocompletePredictions, 60, TimeUnit.SECONDS);
        } catch (ExecutionException | InterruptedException | TimeoutException e) {
            e.printStackTrace();
        }

        if (autocompletePredictions.isSuccessful()) {
            FindAutocompletePredictionsResponse findAutocompletePredictionsResponse = autocompletePredictions.getResult();
            if (findAutocompletePredictionsResponse != null)
                for (AutocompletePrediction prediction : findAutocompletePredictionsResponse.getAutocompletePredictions()) {
                    Log.i(TAG, prediction.getPlaceId());
                    place = new LocalPlaces();
                    place.setDescription(prediction.getPrimaryText(new StyleSpan(Typeface.BOLD)).toString());
                    place.setPlaceID(prediction.getPlaceId());
                *//*JSONObject result = jsonObj.getJSONObject("result").getJSONObject("geometry").getJSONObject("location");
                Double longitude  = result.getDouble("lng");
                Double latitude =  result.getDouble("lat");
                LatLng latLng = place.getLatLng();*//*
                    resultList.add(place);
                  //  resultList.add(new LocalPlaces(prediction.getPlaceId(), prediction.getPrimaryText(new StyleSpan(Typeface.NORMAL)).toString(), prediction.getFullText(new StyleSpan(Typeface.BOLD)).toString()));
                }

            return resultList;
        } else {
            return resultList;
        }

    }
*/

    public ArrayList<LocalPlaces> autocomplete(String input) {
        //ArrayList<String> resultList = null;
        ArrayList<LocalPlaces> places = null;
        LocalPlaces place;
        HttpURLConnection conn = null;
        StringBuilder jsonResults = new StringBuilder();
        try {
            StringBuilder sb = new StringBuilder(PLACES_API_BASE + TYPE_AUTOCOMPLETE + OUT_JSON);
            sb.append("?key=" + API_KEY);
            //sb.append("&components=country:in");
            sb.append("&input=").append(URLEncoder.encode(input, "utf8"));
            URL url = new URL(sb.toString());
            conn = (HttpURLConnection) url.openConnection();
            InputStreamReader in = new InputStreamReader(conn.getInputStream());
            // Load the results into a StringBuilder
            int read;
            char[] buff = new char[1024];
            while ((read = in.read(buff)) != -1) {
                jsonResults.append(buff, 0, read);
            }
        } catch (IOException e) {
            //showInfoDialog("Error","Some error occurred!");
            // return resultList;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        try {
            // Create a JSON object hierarchy from the results
            JSONObject jsonObj = new JSONObject(jsonResults.toString());
            JSONArray predsJsonArray = jsonObj.getJSONArray("predictions");
            // Extract the Place descriptions from the results
            //resultList = new ArrayList<String>(predsJsonArray.length());
            places = new ArrayList<>(predsJsonArray.length());
            Log.e("places", jsonObj.toString());
            for (int i = 0; i < predsJsonArray.length(); i++) {
                place = new LocalPlaces();
                place.setDescription(predsJsonArray.getJSONObject(i).getString("description"));
                place.setPlaceID(predsJsonArray.getJSONObject(i).getString("place_id"));
//                place.setLatLng(predsJsonArray.);
                /*JSONObject result = jsonObj.getJSONObject("result").getJSONObject("geometry").getJSONObject("location");
                Double longitude  = result.getDouble("lng");
                Double latitude =  result.getDouble("lat");
                LatLng latLng = place.getLatLng();*/
                places.add(place);
                //resultList.add(predsJsonArray.getJSONObject(i).getString("description"));
            }
        } catch (JSONException e) {
            showInfoDialog("Error", "Some error occurred!");
            e.printStackTrace();
        }
        return places;
        //return resultList;
    }

    public void fetchEnteredLocation(String place_id) {
        HttpURLConnection conn = null;
        StringBuilder jsonResults = new StringBuilder();
        try {
//            https://maps.googleapis.com/maps/api/place/details/json?input=bar&placeid=PLACE_ID&key=API_KEY
            StringBuilder sb = new StringBuilder("https://maps.googleapis.com/maps/api/place/details/json");

            //sb.append("&components=country:in");
            sb.append("?input=bar");
            sb.append("&placeid="+ place_id).append("&key=" + API_KEY);
            Log.e("",sb.toString());
            URL url = new URL(sb.toString());
            conn = (HttpURLConnection) url.openConnection();
            InputStreamReader in = new InputStreamReader(conn.getInputStream());
            // Load the results into a StringBuilder
            int read;
            char[] buff = new char[1024];
            while ((read = in.read(buff)) != -1) {
                jsonResults.append(buff, 0, read);
            }
            JSONObject jsonObj = new JSONObject(jsonResults.toString());
            entered_loc_lat = jsonObj.getJSONObject("result").getJSONObject("geometry").getJSONObject("location").getString("lat");
            entered_loc_lng = jsonObj.getJSONObject("result").getJSONObject("geometry").getJSONObject("location").getString("lng");
            Log.e("selected place_id", jsonObj.getJSONObject("result").getJSONObject("geometry").getJSONObject("location").getString("lat"));
            Log.e("selected place_id", jsonObj.getJSONObject("result").getJSONObject("geometry").getJSONObject("location").getString("lng"));
        } catch (IOException | JSONException e) {
            //showInfoDialog("Error","Some error occurred!");
            // return resultList;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    @Override
    public void onConnectionFailed(ConnectionResult connectionResult) {
    }

    @Override
    public void onDialogListItemClick(int position) {
        if (position == 0)
            chooseImage();
        if (position == 1)
            startCamera();
    }

    /**
     * Camera started
     */
    private void startCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(createImageFile()));
//        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
        startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//        }
    }

    /**
     * function of your application is taking pictures
     *
     * @return
     */
    private File createImageFile() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + ".jpg";
        File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
        imageFile = new File(storageDir, imageFileName);
        return imageFile;
    }

    private void showInfoDialog(String title, String message) {
        ShowInfoDialog infoDialog = new ShowInfoDialog();
        Bundle bundle = new Bundle();
        bundle.putString("title", title);
        bundle.putString("message", message);
        infoDialog.setArguments(bundle);
        infoDialog.show(getSupportFragmentManager(), "complaint");
    }

    /**
     * web Api for auto name suggestion of customers
     */
    private void getnamesuggestions() {
        final ProgressDialogManager dialogManager = new ProgressDialogManager(mContext);
        dialogManager.showDialog();
        LoginSessionManager loginSessionManager = new LoginSessionManager(mContext);
        RequestParams params = new RequestParams();
        //  params.put("name", name);
        params.put("sales_person_id", loginSessionManager.getUserId());
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.post(Constants.GET_CUSTOMER_NAME_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                dialogManager.hideDialog();
                // showInfoDialog("Error", "Some error occurred.");
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable,
                                  JSONObject errorResponse) {
                dialogManager.hideDialog();
                //   showInfoDialog("Error","Some error occurred.");
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                dialogManager.hideDialog();
                try {
                    if (response.getString("return_code").equals("2")) {
                        JSONArray jsonArray = response.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            OrderBookingEntity entity = new OrderBookingEntity();
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            arr.add(jsonObject.getString("company_name"));
                            entity.setCustomer_id(jsonObject.getString("customer_id"));
                            entity.setCustomer_name(jsonObject.getString("company_name"));
                            name_list.add(entity);
                        }
                        etCompanyName.setAdapter(adapter);
                    } else {
                        // showInfoDialog("Error",response.getString("error_msg"));
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * web api for getting customer details
     *
     * @param customer_id used to get data as per customer id
     */
    private void getcompanysuggestions(String customer_id) {
        final ProgressDialogManager dialogManager = new ProgressDialogManager(mContext);
        dialogManager.showDialog();
        LoginSessionManager loginSessionManager = new LoginSessionManager(mContext);
        RequestParams params = new RequestParams();
        params.put("customer_id", customer_id);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.post(Constants.GET_CUSTOMER_DETAILS_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                dialogManager.hideDialog();
                // showInfoDialog("Error", "Some error occurred.");
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable,
                                  JSONObject errorResponse) {
                dialogManager.hideDialog();
                //   showInfoDialog("Error","Some error occurred.");
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                dialogManager.hideDialog();
                try {
                    if (response.getString("return_code").equals("2")) {
                        JSONObject jsonObject = response.getJSONObject("data");
                        etContactPerson.setText(jsonObject.getString("customer_name"));
                        etContactPersonNumber.setText(jsonObject.getString("customer_mobile"));
                        etContactPersonEmail.setText(jsonObject.getString("customer_emailid"));
                    } else {
                        Toast.makeText(OutdoorEntryActivity_new.this, "Customer Not Found", Toast.LENGTH_SHORT).show();
                        // showInfoDialog("Error",response.getString("error_msg"));
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                super.onSuccess(statusCode, headers, response);
            }
        });
    }

    /**
     * onclick of imagview it will resize into larger view
     *
     * @param filePath location of file
     */
    public void enlargeImage(String filePath) {
        // TODO Auto-generated method stub
        AlertDialog.Builder alertadd = new AlertDialog.Builder(
                mContext);
        LayoutInflater factory = LayoutInflater.from(mContext);
        final View view = factory.inflate(R.layout.custom, null);
        ImageView image = (ImageView) view.findViewById(R.id.imageView);
        //
        Picasso.Builder builder = new Picasso.Builder(this);
        builder.listener(new Picasso.Listener() {
            @Override
            public void onImageLoadFailed(Picasso picasso, Uri uri, Exception exception) {
                Toast.makeText(mContext, "Image Not Avaliable", Toast.LENGTH_SHORT).show();
                exception.printStackTrace();
            }
        });
        builder.build().load(filePath.replaceAll(" ", "%20")).into(image);
        ///
        alertadd.setView(view);
        alertadd.setNeutralButton("ok", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dlg, int sumthin) {
            }
        });
        alertadd.show();
    }

    public void desabelAll() {
//        btnSubmit.setEnabled(false);
        btnClear.setEnabled(false);
        //Set the data in the edit texts
        tvNewEntryId.setEnabled(false);
        etCompanyName.setEnabled(false);
        etLocation.setEnabled(false);
        etContactPerson.setEnabled(false);
        etContactPersonEmail.setEnabled(false);
//        etDesignation.setEnabled(false);
        etContactPersonNumber.setEnabled(false);
//        etProductRecommended.setEnabled(false);
        etExpectedVolume.setEnabled(false);
        etPotentialVolume.setEnabled(false);
        etMom.setEnabled(false);
        etDate.setEnabled(false);
        spinnerBusinessType.setEnabled(false);
        spinnerQuantity.setEnabled(false);
//        spinnerPayment.setEnabled(false);
        spinnerEntryStatus.setEnabled(false);
        cbImage.setEnabled(false);
    }

    @Override
    public void onSaveInstanceState(Bundle outState, PersistableBundle outPersistentState) {
        super.onSaveInstanceState(outState, outPersistentState);
    }

    @Override
    protected void onStart() {
        super.onStart();
        mGoogleApiClient.connect();
    }

    @Override
    protected void onStop() {
        super.onStop();
        mGoogleApiClient.disconnect();
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
        startLocationUpdates();
    }

    @Override
    public void onConnectionSuspended(int i) {
    }

    @Override
    public void onLocationChanged(Location location) {
        Log.d(TAG, "Firing onLocationChanged.............................................."+ location.getLatitude()+" "+location.getLongitude());
        mCurrentLocation = location;
        mLastUpdateTime = DateFormat.getTimeInstance().format(new Date());
    }

    /**
     * Starting location updates
     * Check whether location settings are satisfied and then
     * location updates will be requested
     */
    protected void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        // Change : Removed unnecessary assignment to prendingResult
        LocationServices.FusedLocationApi.requestLocationUpdates(
                mGoogleApiClient, mLocationRequest, this);
//        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 1.0f, (android.location.LocationListener) locationListener);
//        locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 1.0f, (android.location.LocationListener) locationListener);
//        mCurrentLocation =  locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);

        Log.d(TAG, "location update started ..............: ");
    }

    /**
     * web service that returns place predictions in response to an HTTP request
     */
    private class GooglePlacesAutocompleteAdapter extends ArrayAdapter implements Filterable {
        private ArrayList<LocalPlaces> resultList;

        public GooglePlacesAutocompleteAdapter(Context context, int textViewResourceId) {
            super(context, textViewResourceId);
        }

        @Override
        public int getCount() {
            return resultList.size();
        }

        @Override
        public String getItem(int index) {
            gPlaceId = resultList.get(index).getPlaceID();
            Log.e("placeid - location", resultList.get(index).getLatLng()+"");

            return resultList.get(index).getDescription();
        }

        @Override
        public Filter getFilter() {
            Filter filter = new Filter() {
                @Override
                protected FilterResults performFiltering(CharSequence constraint) {
                    FilterResults filterResults = new FilterResults();
                    if (constraint != null) {
                        // Retrieve the autocomplete results.
                        resultList = autocomplete(constraint.toString());
                        //    resultList = getPredictions(constraint.toString());
                        // Assign the data to the FilterResults
                        ArrayList<String> descriptionList = new ArrayList<>();
                        if (resultList != null) {
                            for (int i = 0; i < resultList.size(); i++) {
                                descriptionList.add(resultList.get(i).getDescription());
                            }
                            filterResults.values = descriptionList;
                            filterResults.count = resultList.size();
                        }
                    }
                    return filterResults;
                }

                @Override
                protected void publishResults(CharSequence constraint, Filter.FilterResults results) {
                    if (results != null && results.count > 0) {
                        notifyDataSetChanged();
                    } else {
                        notifyDataSetInvalidated();
                    }
                }
            };
            return filter;
        }
    }

    class LocalPlaces {
        String description, placeID,fullText;
        LatLng latLng;


        public String getFullText() {
            return fullText;
        }

        public void setFullText(String fullText) {
            this.fullText = fullText;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getPlaceID() {
            return placeID;
        }

        public void setPlaceID(String placeID) {
            this.placeID = placeID;
        }

        public LatLng getLatLng() {
            return latLng;
        }

        public void setLatLng(LatLng latLng) {
            this.latLng = latLng;
        }
    }


}
