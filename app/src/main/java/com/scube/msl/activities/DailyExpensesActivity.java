package com.scube.msl.activities;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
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
import android.widget.Switch;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.R;
import com.scube.msl.fragment.ShowInfoDialog;
import com.scube.msl.network.Connector;
import com.scube.msl.pojos.BackdateDays;
import com.scube.msl.pojos.DailyExpense;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.MyFileUtils;
import com.scube.msl.utils.NetworkHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;


import cz.msebera.android.httpclient.Header;

import static android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP;
import static android.view.View.VISIBLE;

/**
 * Activity to Track the record Of Daily Expenses
 */
public class DailyExpensesActivity extends AppCompatActivity {
    private static final String PLACES_API_BASE = "https://maps.googleapis.com/maps/api/place";
    private static final String TYPE_AUTOCOMPLETE = "/autocomplete";
    private static final String API_KEY = "AIzaSyB0odmZJOgxEwERO4Zrmd6Z4klVTPCITzc";
    private static final String OUT_JSON = "/json";
    Button btnSave, btnBack;
    private final int CAMERA_PIC_REQUEST = 10;
    private final int CAMERA_PIC_REQUEST1 = 11;
    private final int CAMERA_PIC_REQUEST2 = 12;
    private final int CAMERA_PIC_REQUEST3 = 13;
    private final int CAMERA_PIC_REQUEST4 = 14;
    private final int CAMERA_PIC_REQUEST5 = 15;
    private final int CAMERA_PIC_REQUEST6 = 16;
    private final int CAMERA_PIC_REQUEST7 = 17;
    private final int SELECT_IMAGE_REQUEST = 1001;
    private final int SELECT_IMAGE_REQUEST1 = 1002;
    private final int SELECT_IMAGE_REQUEST2 = 1003;
    private final int SELECT_IMAGE_REQUEST3 = 1004;
    private final int SELECT_IMAGE_REQUEST4 = 1005;
    private final int SELECT_IMAGE_REQUEST5 = 1006;
    private final int SELECT_IMAGE_REQUEST6 = 1007;
    private final int SELECT_IMAGE_REQUEST7 = 1008;
    int currentapiVersion = android.os.Build.VERSION.SDK_INT;
    final File root = new File(Environment.getExternalStorageDirectory() + File.separator + "amfb" + File.separator);
    private Context mContext;
    private Uri camoutputFileUri, outputFileUri, outputFileUri1, outputFileUri2, outputFileUri3, outputFileUri4, outputFileUri5, outputFileUri6, outputFileUri7;
    private Bitmap bitmap;
    File destinationBUS, destinationAUTO, destinationTRAVEL, destinationPETROL, destinationLODGE, destinationMOBILE, destinationFOOD, destinationMISC;
    String path;
    Connector connectors;
    ImageView ivcb, ivcona, ivpetrol, ivtravell, ivlodging, ivmobile, ivfood, ivmisc;
    DatabaseHandler handler;
    LoginSessionManager loginSessionManager;
    EditText etDate, etConveyanceAmount, etConveyanceAmountAuto, etTravellingAmout, etPetrolAmount,
            etLodgingAmount, etMobileAmount, etFoodAmount, etMiscAmount, etOtherAmount, etOtherExpense, etRemarks, etTotal,
            etAdvanced;
    CheckBox cbConveyance, cbConveyanceA, cbTravelling, cbPetrol, cbLodging, cbMobile, cbFood, cbMisc/*, cbOther*/;
    Switch cbPoeConveyance, cbPoeConveyanceA, cbPoePetrol, cbPoeTravelling, cbPoeLodging, cbPoeMobile, cbPoeFood,
            cbPoeMisc;
    AutoCompleteTextView etVisitedLocation;
    String gPlaceId = null;
    ArrayList<EditText> etList;
    ArrayList<CheckBox> cbList;
    ArrayList<Switch> cbPoeList;
    ArrayList<ImageView> images;
    EditText[] etAmounts;
    NetworkHelper networkHelper;
    static int outdoor, orderbooking, dailyexpenses, complaint, productquery;
    private HashMap<String, Object> expensesHashMap = new HashMap<>();
    private Toolbar toolbar;

    public static String parseDateToddMMyyyy(String time) {
        String inputPattern = "yyyy-MM-dd";
        String outputPattern = "dd-MM-yyyy";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);
        Date date = null;
        String str = null;
        try {
            date = inputFormat.parse(time);
            str = outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return str;
    }

    /*   @Override
       public boolean onOptionsItemSelected(MenuItem item) {
           switch (item.getItemId()) {
               case android.R.id.home:
                   onBackPressed();
                   return true;
           }
           return super.onOptionsItemSelected(item);
       }*/
    DailyExpense expense;

    /**
     * Initialize views
     *
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());
        setContentView(R.layout.activity_daily_expenses);
        mContext = this;
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar2);
      /*  setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }*/
        toolbar.setTitle(R.string.toolbar_title_expense);
        invokeBackDatedWebService();
        networkHelper = new NetworkHelper(DailyExpensesActivity.this);
        if (networkHelper.isConnected()) {
            initializeViews();
            //Check if activity is started from list, if yes hide the buttons.
            Bundle data = getIntent().getExtras();
            if (data != null) {
                if (data.containsKey("user_id")) {
                    //Hide the buttons
                    btnSave.setVisibility(View.GONE);
                    btnBack.setVisibility(View.GONE);
                    //Set the data in the edit texts
                    etVisitedLocation.setText(data.getString("visited_locaion"));
                    etDate.setText(data.getString("date"));
                    if (!data.getString("conveyance_amount").equalsIgnoreCase("0")) {
                        cbConveyance.setChecked(true);
                        etConveyanceAmount.setText(data.getString("conveyance_amount"));
                    }
                    if (!data.getString("conveyance2_amount").equalsIgnoreCase("0")) {
                        cbConveyanceA.setChecked(true);
                        etConveyanceAmountAuto.setText(data.getString("conveyance2_amount"));
                    }
                    if (!data.getString("travelling_amount").equalsIgnoreCase("0")) {
                        cbTravelling.setChecked(true);
                        etTravellingAmout.setText(data.getString("travelling_amount"));
                    }
                    if (!data.getString("petrol_amount").equalsIgnoreCase("0")) {
                        cbPetrol.setChecked(true);
                        etPetrolAmount.setText(data.getString("petrol_amount"));
                    }
                    if (!data.getString("lb_amount").equalsIgnoreCase("0")) {
                        cbLodging.setChecked(true);
                        etLodgingAmount.setText(data.getString("lb_amount"));
                    }
                    if (!data.getString("mobile_amount").equalsIgnoreCase("0")) {
                        cbMobile.setChecked(true);
                        etMobileAmount.setText(data.getString("mobile_amount"));
                    }
                    if (!data.getString("food_amount").equalsIgnoreCase("0")) {
                        cbFood.setChecked(true);
                        etFoodAmount.setText(data.getString("food_amount"));
                    }
                    if (!data.getString("misc_amount").equalsIgnoreCase("0")) {
                        cbMisc.setChecked(true);
                        etMiscAmount.setText(data.getString("misc_amount"));
                    }
                    if (!data.getString("total").equalsIgnoreCase("0")) {
                        etTotal.setText(data.getString("total"));
                    }
                    if (!data.getString("remark").equalsIgnoreCase("null")) {
                        etRemarks.setText(data.getString("remark"));
                    } else {
                        etRemarks.setText("");
                    }
                }
                disableAll();
            }
        } else {
            Toast.makeText(this, R.string.no_network_error, Toast.LENGTH_SHORT).show();
        }
        for (int i = 0; i < cbList.size(); i++) {
            final int j = i;
            cbList.get(i).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (buttonView.getId() == R.id.cbOther) {
                        if (isChecked) {
                            etOtherAmount.setVisibility(VISIBLE);
//                            cbPoeOther.setVisibility(VISIBLE);
                            etOtherExpense.setVisibility(VISIBLE);
                        } else {
                            etOtherAmount.setVisibility(View.GONE);
//                            cbPoeOther.setVisibility(View.GONE);
                            etOtherExpense.setVisibility(View.GONE);
                        }
                    } else {
                        if (isChecked) {
                            etList.get(j).setVisibility(VISIBLE);
                            cbPoeList.get(j).setVisibility(VISIBLE);
//                            images.get(j).setVisibility(View.VISIBLE);
                        } else {
                            etList.get(j).setVisibility(View.GONE);
                            cbPoeList.get(j).setVisibility(View.GONE);
                            images.get(j).setVisibility(View.GONE);
                        }
                    }
                }
            });
        }
        for (int i = 0; i < cbPoeList.size(); i++) {
            final int j = i;
            cbPoeList.get(i).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) {
                        images.get(j).setVisibility(VISIBLE);
                        images.get(j).setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                    if (ContextCompat.checkSelfPermission(DailyExpensesActivity.this,
                                            Manifest.permission.READ_EXTERNAL_STORAGE)
                                            != PackageManager.PERMISSION_GRANTED) {
                                        ActivityCompat.requestPermissions(DailyExpensesActivity.this,
                                                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 3);
                                    } else {
                                        startImageChooser(j);
                                    }
                                } else {
                                    startImageChooser(j);
                                }
                            }
                        });
                    } else {
                        images.get(j).setVisibility(View.GONE);
                    }
                }
            });
        }
        etDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                invokeBackDatedWebService();
                showDatePicker();
            }
        });
        for (EditText editText : etAmounts) {
            editText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    calculateTotal();
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }
        expense = new DailyExpense();
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (networkHelper.isConnected()){
                    if (validation()) {
                        Log.e("btnSave", "1");
                        for (int i = 0; i < cbList.size(); i++) {
                            CheckBox checkBox = cbList.get(i);
                            if (checkBox.isChecked()) {
                                if (etList.get(i).getText().toString().isEmpty()) {
                                    etList.get(i).setError("Please enter amount");
                                    return;
                                }
                            }
                        }
                        for (int i = 0; i < etAmounts.length; i++) {
                            if (etAmounts[i].getText().toString().isEmpty()) {
                                etAmounts[i].setText("0");
                            }
                        }
                        expense.setUserId(loginSessionManager.getUserId());
                        expense.setUserName(loginSessionManager.getUserName());
                        expense.setVisitedLocation(etVisitedLocation.getText().toString());
                        expense.setRemark(etRemarks.getText().toString());
                        expense.setTotal(etTotal.getText().toString());
                        expense.setAdvanced("0");
                        expense.setDate(etDate.getText().toString());
                        expense.setConveyanceAmount(etConveyanceAmount.getText().toString());
                        expense.setConveyanceAmount2(etConveyanceAmountAuto.getText().toString());
                        expense.setTravellingAmount(etTravellingAmout.getText().toString());
                        expense.setPetrolAmount(etPetrolAmount.getText().toString());
                        expense.setLbAmount(etLodgingAmount.getText().toString());
                        expense.setMobileAmount(etMobileAmount.getText().toString());
                        expense.setFoodAmount(etFoodAmount.getText().toString());
                        expense.setMiscAmount(etMiscAmount.getText().toString());
                        expense.setOtherAmount(etOtherAmount.getText().toString());
                        expense.setConveyancePoe(cbPoeConveyance.isChecked());
                        expense.setConveyancePoeAUTO(cbPoeConveyanceA.isChecked());
                        expense.setTravellingPoe(cbPoeTravelling.isChecked());
                        expense.setPetrolPoe(cbPoePetrol.isChecked());
                        expense.setLbPoe(cbPoeLodging.isChecked());
                        expense.setMobilePoe(cbPoeMobile.isChecked());
                        expense.setFoodPoe(cbPoeFood.isChecked());
                        expense.setMiscPoe(cbPoeMisc.isChecked());
                        expense.setOtherExpenses(etOtherExpense.getText().toString());
                        Log.e("btnSave", "2");
                        if (currentapiVersion < Build.VERSION_CODES.KITKAT) {
                            Log.e("btnSave", "3");
                            String[] projection = {MediaStore.Images.Media.DATA};
                            Cursor cursor = getContentResolver().query(outputFileUri, projection, null, null, null);
                            cursor.moveToFirst();
                            cursor.close();
                        } else {
                            Log.e("btnSave", "4");
                            try {
                                expense.setConveyance_poe_imageBUS(destinationBUS);
                                expense.setConveyance_poe_imageAUTO(destinationAUTO);
                                expense.setTravelling_poe_image(destinationTRAVEL);
                                expense.setPetrol_Poe_image(destinationPETROL);
                                expense.setLb_poe_image(destinationLODGE);
                                expense.setMobile_poe_image(destinationMOBILE);
                                expense.setFood_poe_image(destinationFOOD);
                                expense.setMisc_poe_image(destinationMISC);
                                if (expense.isConveyancePoeBUS() && expense.getConveyance_poe_imageBUS() == null) {
                                    Toast.makeText(mContext, "Bus", Toast.LENGTH_SHORT).show();
                                } else if (expense.isConveyancePoeAUTO() && expense.getConveyance_poe_imageAUTO() == null) {
                                    Toast.makeText(mContext, "AUTO", Toast.LENGTH_SHORT).show();
                                } else if (expense.isTravellingPoe() && expense.getTravelling_poe_image() == null) {
                                    Toast.makeText(mContext, "TRAVEL", Toast.LENGTH_SHORT).show();
                                } else if (expense.isPetrolPoe() && expense.getPetrol_Poe_image() == null) {
                                    Toast.makeText(mContext, "PETROL", Toast.LENGTH_SHORT).show();
                                } else if (expense.isLbPoe() && expense.getLb_poe_image() == null) {
                                    Toast.makeText(mContext, "LB", Toast.LENGTH_SHORT).show();
                                } else if (expense.isMobilePoe() && expense.getMobile_poe_image() == null) {
                                    Toast.makeText(mContext, "MOBILE", Toast.LENGTH_SHORT).show();
                                } else if (expense.isFoodPoe() && expense.getFood_poe_image() == null) {
                                    Toast.makeText(mContext, "FOOD", Toast.LENGTH_SHORT).show();
                                } else if (expense.isMiscPoe() && expense.getMisc_poe_image() == null) {
                                    Toast.makeText(mContext, "MISC", Toast.LENGTH_SHORT).show();
                                } else {
//                                Toast.makeText(mContext, "SUBMITTING", Toast.LENGTH_SHORT).show();
                                    submitOnServer(expense);
                                }
                                Log.e("btnSave", "5");
                            } catch (Exception e) {
                                e.printStackTrace();
                                Log.e("btnSave", "6");
                            }
                        }
                    }
                }else {
                    Toast.makeText(DailyExpensesActivity.this, R.string.no_network_error, Toast.LENGTH_SHORT).show();
                }

            }
        });
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                Toast.makeText(mContext, "Daily Expenses Added Successfully ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Dialog For Choosing Image From Gallery or Capture using Camera
     * @param position
     */
    private void startImageChooser(final int position) {
        AlertDialog.Builder getImageFrom = new AlertDialog.Builder(mContext);
        final CharSequence[] opsChars = {getResources().getString(R.string.camera), getResources().getString(R.string.opengallery)};
        getImageFrom.setItems(opsChars, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    if (position == 0) {
                        final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                        final File sdImageMainDirectory = new File(root, fname);
                        camoutputFileUri = Uri.fromFile(sdImageMainDirectory);
                        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraIntent.putExtra(MediaStore.ACTION_IMAGE_CAPTURE, camoutputFileUri);
                        startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST);
                        loadImage(camoutputFileUri, "conveyance_poe_image");
                    } else if (position == 1) {
                        final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                        final File sdImageMainDirectory = new File(root, fname);
                        outputFileUri = Uri.fromFile(sdImageMainDirectory);
                        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraIntent.putExtra(MediaStore.ACTION_IMAGE_CAPTURE, outputFileUri);
                        startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST1);
                    } else if (position == 2) {
                        final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                        final File sdImageMainDirectory = new File(root, fname);
                        outputFileUri = Uri.fromFile(sdImageMainDirectory);
                        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraIntent.putExtra(MediaStore.ACTION_IMAGE_CAPTURE, outputFileUri);
                        startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST2);
                    } else if (position == 3) {
                        final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                        final File sdImageMainDirectory = new File(root, fname);
                        outputFileUri = Uri.fromFile(sdImageMainDirectory);
                        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraIntent.putExtra(MediaStore.ACTION_IMAGE_CAPTURE, outputFileUri);
                        startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST3);
                    } else if (position == 4) {
                        final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                        final File sdImageMainDirectory = new File(root, fname);
                        outputFileUri = Uri.fromFile(sdImageMainDirectory);
                        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraIntent.putExtra(MediaStore.ACTION_IMAGE_CAPTURE, outputFileUri);
                        startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST4);
                    } else if (position == 5) {
                        final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                        final File sdImageMainDirectory = new File(root, fname);
                        outputFileUri = Uri.fromFile(sdImageMainDirectory);
                        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraIntent.putExtra(MediaStore.ACTION_IMAGE_CAPTURE, outputFileUri);
                        startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST5);
                    } else if (position == 6) {
                        final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                        final File sdImageMainDirectory = new File(root, fname);
                        outputFileUri = Uri.fromFile(sdImageMainDirectory);
                        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraIntent.putExtra(MediaStore.ACTION_IMAGE_CAPTURE, outputFileUri);
                        startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST6);
                    } else if (position == 7) {
                        final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                        final File sdImageMainDirectory = new File(root, fname);
                        outputFileUri = Uri.fromFile(sdImageMainDirectory);
                        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraIntent.putExtra(MediaStore.ACTION_IMAGE_CAPTURE, outputFileUri);
                        startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST7);
                    }
                } else if (which == 1) {
                    if (position == 0) {
                        Intent intent = new Intent();
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        startActivityForResult(Intent.createChooser(intent,
                                getResources().getString(R.string.pickgallery)), SELECT_IMAGE_REQUEST);
                    } else if (position == 1) {
                        Intent intent = new Intent();
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        startActivityForResult(Intent.createChooser(intent,
                                getResources().getString(R.string.pickgallery)), SELECT_IMAGE_REQUEST1);
                    } else if (position == 2) {
                        Intent intent = new Intent();
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        startActivityForResult(Intent.createChooser(intent,
                                getResources().getString(R.string.pickgallery)), SELECT_IMAGE_REQUEST2);
                    } else if (position == 3) {
                        Intent intent = new Intent();
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        startActivityForResult(Intent.createChooser(intent,
                                getResources().getString(R.string.pickgallery)), SELECT_IMAGE_REQUEST3);
                    } else if (position == 4) {
                        Intent intent = new Intent();
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        startActivityForResult(Intent.createChooser(intent,
                                getResources().getString(R.string.pickgallery)), SELECT_IMAGE_REQUEST4);
                    } else if (position == 5) {
                        Intent intent = new Intent();
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        startActivityForResult(Intent.createChooser(intent,
                                getResources().getString(R.string.pickgallery)), SELECT_IMAGE_REQUEST5);
                    } else if (position == 6) {
                        Intent intent = new Intent();
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        startActivityForResult(Intent.createChooser(intent,
                                getResources().getString(R.string.pickgallery)), SELECT_IMAGE_REQUEST6);
                    } else if (position == 7) {
                        Intent intent = new Intent();
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        startActivityForResult(Intent.createChooser(intent,
                                getResources().getString(R.string.pickgallery)), SELECT_IMAGE_REQUEST7);
                    }
                }
                dialog.dismiss();
            }
        });
        getImageFrom.show();
    }
    /**
     * CalculateTotal will Calculate Total Amount OF Every Expenses
     */
    private void calculateTotal() {
        int total = 0;
        for (EditText etAmount : etAmounts) {
            if (!etAmount.getText().toString().isEmpty()) {
                total += Integer.parseInt(etAmount.getText().toString());
            }
        }
        etTotal.setText("" + total);
    }
    /**
     * Disable Gadgets
     */
    public void disableAll() {
        btnSave.setEnabled(false);
        btnBack.setEnabled(false);
        etVisitedLocation.setEnabled(false);
        etDate.setEnabled(false);
        etAdvanced.setEnabled(false);
        etTravellingAmout.setEnabled(false);
        etConveyanceAmount.setEnabled(false);
        etConveyanceAmountAuto.setEnabled(false);
        etFoodAmount.setEnabled(false);
        etLodgingAmount.setEnabled(false);
        etMiscAmount.setEnabled(false);
        etMobileAmount.setEnabled(false);
        etOtherAmount.setEnabled(false);
        etOtherExpense.setEnabled(false);
        etOtherAmount.setEnabled(false);
        etPetrolAmount.setEnabled(false);
        etRemarks.setEnabled(false);
        etTotal.setEnabled(false);
        cbConveyance.setEnabled(false);
        cbConveyanceA.setEnabled(false);
        cbPetrol.setEnabled(false);
        cbTravelling.setEnabled(false);
        cbLodging.setEnabled(false);
        cbMobile.setEnabled(false);
        cbFood.setEnabled(false);
        cbMisc.setEnabled(false);
        cbPoeConveyance.setEnabled(false);
        cbPoeConveyanceA.setEnabled(false);
        cbPoePetrol.setEnabled(false);
        cbPoeTravelling.setEnabled(false);
        cbPoeLodging.setEnabled(false);
        cbPoeMobile.setEnabled(false);
        cbPoeFood.setEnabled(false);
        cbPoeMisc.setEnabled(false);
    }
    /**
     * Check If not null
     * @return
     */
    public Boolean validation() {
        if (etVisitedLocation.getText().toString().trim().equals("")) {
            Toast.makeText(DailyExpensesActivity.this, "Please enter a location", Toast.LENGTH_LONG).show();
            return false;
        } else if (etDate.getText().toString().trim().equals("")) {
            Toast.makeText(DailyExpensesActivity.this, "Please enter date", Toast.LENGTH_LONG).show();
            return false;
        } else if (etTotal.getText().toString().trim().equals("")) {
            Toast.makeText(DailyExpensesActivity.this, "Please Select an option and enter amount", Toast.LENGTH_LONG).show();
            return false;
        } else if (cbPoeConveyance.isChecked() && ivcb == null) {
            Toast.makeText(DailyExpensesActivity.this, "Please Attach Proof OF Expense", Toast.LENGTH_LONG).show();
        } else if (cbPoeConveyanceA.isChecked() && ivcona == null) {
            Toast.makeText(DailyExpensesActivity.this, "Please Attach Proof OF Expense", Toast.LENGTH_LONG).show();
        }
        return true;
    }
    /**
     * Date Picker
     */
    private void showDatePicker() {
        Calendar newCalendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                etDate.setText(new SimpleDateFormat("dd-MM-yyyy").format(newDate.getTime()));
            }
        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH),
                newCalendar.get(Calendar.DAY_OF_MONTH));
        DatePicker datePicker = datePickerDialog.getDatePicker();
        Calendar cal = Calendar.getInstance();
//        cal.add(Calendar.DATE, -90);
        cal.add(Calendar.DATE, 0 - dailyexpenses);
        datePicker.setMinDate(cal.getTimeInMillis());
        datePicker.setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }
    /**
     * Web Service For Submitting Data On Server
     * @param expense
     */
    private void submitOnServer(final DailyExpense expense) {
        Log.e("expense", "submitOnServer");
        final Connector connector = new Connector(DailyExpensesActivity.this);
        connector.setConnectionCompleteListener(new Connector.ConnectionCompleteListener() {
            @Override
            public void onSuccess(String str) {
                Toast.makeText(DailyExpensesActivity.this, "SUCCESS", Toast.LENGTH_SHORT).show();
                handler.insertDailyExpenses(expense);
                finish();
            }
            @Override
            public void onFailure() {
                Toast.makeText(DailyExpensesActivity.this, "FAILED", Toast.LENGTH_SHORT).show();
            }
        });
        handler.insertDailyExpenses(expense);
        connector.newDailyExpenseBus(expense, "conveyance_poe_image");
        Toast.makeText(DailyExpensesActivity.this, "Daily Expenses Added Successfully", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(mContext, DailyExpensesList.class);
        intent.setFlags(FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
    /**
     * @param title dialog title
     * @param message dialog message
     */
    private void showInfoDialog(String title, String message) {
        ShowInfoDialog infoDialog = new ShowInfoDialog();
        Bundle bundle = new Bundle();
        bundle.putString("title", title);
        bundle.putString("message", message);
        infoDialog.setArguments(bundle);
        infoDialog.show(getSupportFragmentManager(), "complaint");
    }

    private void initializeViews() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbarComplaints);
//        toolbar.setTitle(R.string.add_complaint);
        setSupportActionBar(toolbar);
        handler = new DatabaseHandler(DailyExpensesActivity.this);
        ivcb = (ImageView) findViewById(R.id.ivconbus);
        ivcona = (ImageView) findViewById(R.id.ivconauto);
        ivpetrol = (ImageView) findViewById(R.id.ivpetrol);
        ivtravell = (ImageView) findViewById(R.id.ivcontravel);
        ivlodging = (ImageView) findViewById(R.id.ivlb);
        ivmobile = (ImageView) findViewById(R.id.ivmobile);
        ivfood = (ImageView) findViewById(R.id.ivsnacks);
        ivmisc = (ImageView) findViewById(R.id.ivmisc);
        images = new ArrayList<>();
        images.add(ivcb);
        images.add(ivcona);
        images.add(ivtravell);
        images.add(ivpetrol);
        images.add(ivlodging);
        images.add(ivmobile);
        images.add(ivfood);
        images.add(ivmisc);
        btnSave = (Button) findViewById(R.id.btnComplaintSave);
        btnBack = (Button) findViewById(R.id.btnComplaintBack);
        connectors = new Connector(DailyExpensesActivity.this);
        loginSessionManager = new LoginSessionManager(DailyExpensesActivity.this);
        etVisitedLocation = (AutoCompleteTextView) findViewById(R.id.etVisitedLocation);
        etVisitedLocation.setAdapter(new GooglePlacesAutocompleteAdapter(this, R.layout.address_list_item));
        etDate = (EditText) findViewById(R.id.etDE_Date);
        etConveyanceAmount = (EditText) findViewById(R.id.etConveyanceAmount);
        etConveyanceAmountAuto = (EditText) findViewById(R.id.etConveyanceAmountAuto);
        etTravellingAmout = (EditText) findViewById(R.id.etTravelingAmount);
        etPetrolAmount = (EditText) findViewById(R.id.etPetrolAmount);
        etLodgingAmount = (EditText) findViewById(R.id.etLBAmount);
        etMobileAmount = (EditText) findViewById(R.id.etMobileAmount);
        etFoodAmount = (EditText) findViewById(R.id.etFoodAmount);
        etMiscAmount = (EditText) findViewById(R.id.etMiscAmount);
        etOtherAmount = (EditText) findViewById(R.id.etOtherAmount);
        etOtherExpense = (EditText) findViewById(R.id.etOtherExpense);
        etRemarks = (EditText) findViewById(R.id.etRemarks);
        etTotal = (EditText) findViewById(R.id.etTotal);
        etAdvanced = (EditText) findViewById(R.id.etAdvance);
        //  etAdvanced.setText("0");
        SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
        Date date = new Date();
        etDate.setText(format.format(date));
        etAmounts = new EditText[]{etConveyanceAmount, etConveyanceAmountAuto, etTravellingAmout, etPetrolAmount, etLodgingAmount, etMobileAmount, etFoodAmount, etMiscAmount, etOtherAmount};
        etList = new ArrayList<>();
        etList.add(etConveyanceAmount);
        etList.add(etConveyanceAmountAuto);
        etList.add(etTravellingAmout);
        etList.add(etPetrolAmount);
        etList.add(etLodgingAmount);
        etList.add(etMobileAmount);
        etList.add(etFoodAmount);
        etList.add(etMiscAmount);
        etList.add(etOtherAmount);
        cbConveyance = (CheckBox) findViewById(R.id.cbConveyance);
        cbConveyanceA = (CheckBox) findViewById(R.id.cbConveyanceAuto);
        cbPetrol = (CheckBox) findViewById(R.id.cbPetrol);
        cbTravelling = (CheckBox) findViewById(R.id.cbTraveling);
        cbLodging = (CheckBox) findViewById(R.id.cbLB);
        cbMobile = (CheckBox) findViewById(R.id.cbMobile);
        cbFood = (CheckBox) findViewById(R.id.cbFood);
        cbMisc = (CheckBox) findViewById(R.id.cbMisc);
        cbList = new ArrayList<>();
        cbList.add(cbConveyance);
        cbList.add(cbConveyanceA);
        cbList.add(cbTravelling);
        cbList.add(cbPetrol);
        cbList.add(cbLodging);
        cbList.add(cbMobile);
        cbList.add(cbFood);
        cbList.add(cbMisc);
        cbPoeConveyance = (Switch) findViewById(R.id.cbPoeConveyance);
        cbPoeConveyanceA = (Switch) findViewById(R.id.cbPoeConveyanceAuto);
        cbPoePetrol = (Switch) findViewById(R.id.cbPoePetrol);
        cbPoeTravelling = (Switch) findViewById(R.id.cbPoeTravelling);
        cbPoeLodging = (Switch) findViewById(R.id.cbPoeLB);
        cbPoeMobile = (Switch) findViewById(R.id.cbPoeMobile);
        cbPoeFood = (Switch) findViewById(R.id.cbPoeSnacks);
        cbPoeMisc = (Switch) findViewById(R.id.cbPoeMisc);
        cbPoeList = new ArrayList<>();
        cbPoeList.add(cbPoeConveyance);
        cbPoeList.add(cbPoeConveyanceA);
        cbPoeList.add(cbPoeTravelling);
        cbPoeList.add(cbPoePetrol);
        cbPoeList.add(cbPoeLodging);
        cbPoeList.add(cbPoeMobile);
        cbPoeList.add(cbPoeFood);
        cbPoeList.add(cbPoeMisc);
    }

    /**
     * location Api which give AutoSuggestion
     * @param input
     * @return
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
            for (int i = 0; i < predsJsonArray.length(); i++) {
                place = new LocalPlaces();
                place.setDescription(predsJsonArray.getJSONObject(i).getString("description"));
                place.setPlaceID(predsJsonArray.getJSONObject(i).getString("place_id"));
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

    class GooglePlacesAutocompleteAdapter extends ArrayAdapter implements Filterable {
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
                protected void publishResults(CharSequence constraint, FilterResults results) {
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

    /**
     * POJO class for places
     */
    class LocalPlaces {
        String description, placeID;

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
    }

    /**
     * Web Service which allows you to select past 7 days on those user can Add entry
     */
    public static void invokeBackDatedWebService() {
//        dialogManager.showDialog();
        RequestParams params = new RequestParams();
        params.put("", "");
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.get(Constants.API_ALLOWED_BACKDATED, params, new JsonHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
//                dialogManager.hideDialog();
//                showInfoDialog("Error", "Some error occurred.");
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable,
                                  JSONObject errorResponse) {
//                dialogManager.hideDialog();
//                showInfoDialog("Error", "Some error occurred.");
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
//                dialogManager.hideDialog();
                try {
                    BackdateDays days = new BackdateDays();
                    days.setCompliant(response.getString("complaint"));
                    days.setDailyExpenses(response.getString("dailyexpenses"));
                    days.setOutdoor(response.getString("outdoor"));
                    days.setOrderBooking(response.getString("orderbooking"));
                    days.setProductQuery(response.getString("productquery"));
                    days.setBackdateDays(days);
                    outdoor = Integer.parseInt(days.getOutdoor());
                    orderbooking = Integer.parseInt(days.getOrderBooking());
                    dailyexpenses = Integer.parseInt(days.getDailyExpenses());
                    productquery = Integer.parseInt(days.getProductQuery());
                    complaint = Integer.parseInt(days.getCompliant());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Handle chosen file
     * @param requestCode Request code for choosing files
     * @param resultCode  Result code of the files returned by the request
     * @param data Intent returned by the request
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.e("ImagePicker", "Hit " + requestCode);
        if (requestCode == SELECT_IMAGE_REQUEST) {
            outputFileUri = data.getData();
            Log.e("ImagePicker", "1");
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), outputFileUri);
                ivcb.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
            loadImage(outputFileUri, "conveyance_poe");
            destinationBUS = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri)));
        } else if (requestCode == SELECT_IMAGE_REQUEST1) {
            Log.e("ImagePicker", "2");
            if (resultCode == Activity.RESULT_OK) {
                outputFileUri1 = data.getData();
                loadImage(outputFileUri1, "conveyance2_poe");
                destinationAUTO = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri1)));
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == SELECT_IMAGE_REQUEST2) {
            Log.e("ImagePicker", "3");
            if (resultCode == Activity.RESULT_OK) {
                outputFileUri2 = data.getData();
                loadImage(outputFileUri2, "travelling_poe");
                destinationTRAVEL = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri2)));
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == SELECT_IMAGE_REQUEST3) {
            Log.e("ImagePicker", "4");
            if (resultCode == Activity.RESULT_OK) {
                outputFileUri3 = data.getData();
                loadImage(outputFileUri3, "petrol_poe");
                destinationPETROL = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri3)));
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == SELECT_IMAGE_REQUEST4) {
            Log.e("ImagePicker", "5");
            if (resultCode == Activity.RESULT_OK) {
                outputFileUri4 = data.getData();
                loadImage(outputFileUri4, "lb_poe");
                destinationLODGE = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri4)));
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == SELECT_IMAGE_REQUEST5) {
            Log.e("ImagePicker", "6");
            if (resultCode == Activity.RESULT_OK) {
                outputFileUri5 = data.getData();
                loadImage(outputFileUri5, "mobile_poe");
                destinationMOBILE = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri5)));
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == SELECT_IMAGE_REQUEST6) {
            Log.e("ImagePicker", "7");
            if (resultCode == Activity.RESULT_OK) {
                outputFileUri6 = data.getData();
                loadImage(outputFileUri6, "food_poe");
                destinationFOOD = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri6)));
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == SELECT_IMAGE_REQUEST7) {
            Log.e("ImagePicker", "8");
            if (resultCode == Activity.RESULT_OK) {
                outputFileUri7 = data.getData();
                loadImage(outputFileUri7, "misc_poe");
                destinationMISC = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri7)));
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        }
        if (requestCode == CAMERA_PIC_REQUEST) {
            try {
                outputFileUri = data.getData();
                Log.e("ImagePicker", "9");
                /*try {
                    Bitmap bitmap = (Bitmap) data.getExtras().get("data");
                    ivcb.setImageBitmap(bitmap);
                } catch (Exception e) {
                    e.printStackTrace();
                }*/
                try {
                    Bundle extras = data.getExtras();
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
//                        ivcb.setImageBitmap(imageBitmap);
                    // CALL THIS METHOD TO GET THE URI FROM THE BITMAP
                    outputFileUri = getImageUri(getApplicationContext(), imageBitmap);
                    // CALL THIS METHOD TO GET THE ACTUAL PATH
//                    Toast.makeText(getApplicationContext(), "Here " + getRealPathFromURI(outputFileUri), Toast.LENGTH_LONG).show();
                    loadImage(outputFileUri, "conveyance_poe");
                } catch (Exception e) {
                    e.printStackTrace();
                }
                destinationBUS = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri)));
            } catch (Exception e) {
                e.printStackTrace();
                Log.e("ImagePicker", "Exec 9");
            }
        } else if (requestCode == CAMERA_PIC_REQUEST1) {
            Log.e("ImagePicker", "10");
            if (resultCode == Activity.RESULT_OK) {
                try {
                    Bundle extras = data.getExtras();
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
//                        ivcb.setImageBitmap(imageBitmap);
                    // CALL THIS METHOD TO GET THE URI FROM THE BITMAP
                    outputFileUri1 = getImageUri(getApplicationContext(), imageBitmap);
                    // CALL THIS METHOD TO GET THE ACTUAL PATH
//                    Toast.makeText(getApplicationContext(), "Here " + getRealPathFromURI(outputFileUri), Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                loadImage(outputFileUri1, "conveyance2_poe");
                destinationAUTO = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri1)));
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == CAMERA_PIC_REQUEST2) {
            Log.e("ImagePicker", "11");
            if (resultCode == Activity.RESULT_OK) {
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
//                    ivcb.setImageBitmap(imageBitmap);
                // CALL THIS METHOD TO GET THE URI FROM THE BITMAP
                outputFileUri2 = getImageUri(getApplicationContext(), imageBitmap);
                loadImage(outputFileUri2, "travelling_poe");
                destinationTRAVEL = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri2)));
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == CAMERA_PIC_REQUEST3) {
            Log.e("ImagePicker", "12");
            if (resultCode == Activity.RESULT_OK) {
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
//                    ivcb.setImageBitmap(imageBitmap);
                // CALL THIS METHOD TO GET THE URI FROM THE BITMAP
                outputFileUri3 = getImageUri(getApplicationContext(), imageBitmap);
                loadImage(outputFileUri3, "petrol_poe");
                destinationPETROL = new File(String.valueOf(MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri3)));
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == CAMERA_PIC_REQUEST4) {
            Log.e("ImagePicker", "13");
            if (resultCode == Activity.RESULT_OK) {
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
//                    ivcb.setImageBitmap(imageBitmap);
                // CALL THIS METHOD TO GET THE URI FROM THE BITMAP
                outputFileUri4 = getImageUri(getApplicationContext(), imageBitmap);
                loadImage(outputFileUri4, "lb_poe");
                destinationLODGE = MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri4);
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == CAMERA_PIC_REQUEST5) {
            Log.e("ImagePicker", "14");
            if (resultCode == Activity.RESULT_OK) {
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
//                    ivcb.setImageBitmap(imageBitmap);
                // CALL THIS METHOD TO GET THE URI FROM THE BITMAP
                outputFileUri5 = getImageUri(getApplicationContext(), imageBitmap);
                loadImage(outputFileUri5, "mobile_poe");
                destinationMOBILE = MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri5);
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == CAMERA_PIC_REQUEST6) {
            Log.e("ImagePicker", "15");
            if (resultCode == Activity.RESULT_OK) {
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
//                    ivcb.setImageBitmap(imageBitmap);
                // CALL THIS METHOD TO GET THE URI FROM THE BITMAP
                outputFileUri6 = getImageUri(getApplicationContext(), imageBitmap);
                loadImage(outputFileUri6, "food_poe");
                destinationFOOD = MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri6);
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == CAMERA_PIC_REQUEST7) {
            Log.e("ImagePicker", "16");
            if (resultCode == Activity.RESULT_OK) {
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
//                    ivcb.setImageBitmap(imageBitmap);
                // CALL THIS METHOD TO GET THE URI FROM THE BITMAP
                outputFileUri7 = getImageUri(getApplicationContext(), imageBitmap);
                loadImage(outputFileUri7, "misc_poe");
                destinationMISC = MyFileUtils.getFile(DailyExpensesActivity.this, outputFileUri7);
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        }
    }
    /**
     * get file URI
     * @param inContext context
     * @param inImage Bitmap
     * @return
     */
    public Uri getImageUri(Context inContext, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
    }

    /**
     * Set Image in ImageView
     * @param imageUri
     * @param pos
     */
    void loadImage(final Uri imageUri, String pos) {
        Log.e("loadImage", pos);
        if (pos.equals("conveyance_poe")) {
            Glide.with(mContext)
                    .load(imageUri)
                    .centerCrop()
                    .into(ivcb);
        } else if (pos == "conveyance2_poe") {
            Glide.with(mContext)
                    .load(imageUri)
                    .centerCrop()
                    .into(ivcona);
        } else if (pos == "travelling_poe") {
            Glide.with(mContext)
                    .load(imageUri)
                    .centerCrop()
                    .into(ivtravell);
        } else if (pos == "petrol_poe") {
            Glide.with(mContext)
                    .load(imageUri)
                    .centerCrop()
                    .into(ivpetrol);
        } else if (pos == "lb_poe") {
            Glide.with(mContext)
                    .load(imageUri)
                    .centerCrop()
                    .into(ivlodging);
        } else if (pos == "mobile_poe") {
            Glide.with(mContext)
                    .load(imageUri)
                    .centerCrop()
                    .into(ivmobile);
        } else if (pos == "food_poe") {
            Glide.with(mContext)
                    .load(imageUri)
                    .centerCrop()
                    .into(ivfood);
        } else if (pos == "misc_poe") {
            Glide.with(mContext)
                    .load(imageUri)
                    .centerCrop()
                    .into(ivmisc);
        }
    }
}
