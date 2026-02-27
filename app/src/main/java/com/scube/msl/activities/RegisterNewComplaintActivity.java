package com.scube.msl.activities;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import androidx.databinding.DataBindingUtil;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.R;
import com.scube.msl.SelectImageClickListener;
import com.scube.msl.adapter.NothingSelectedSpinnerAdapter;
import com.scube.msl.adapter.UploadImageAdapter;
import com.scube.msl.databinding.ActivityRegisterNewComplaintBinding;
import com.scube.msl.network.Connector;
import com.scube.msl.pojos.BackdateDays;
import com.scube.msl.pojos.Complaint;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.NetworkHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

import cz.msebera.android.httpclient.Header;

/**
 * To register new Complaint
 */

public class RegisterNewComplaintActivity extends AppCompatActivity {
    String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
//    final File root = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + "amfb" + File.separator);
    String imageFileName = "JPEG_" + timeStamp + ".jpg";
    File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
    final File root = new File(storageDir, imageFileName);
    private final int CAMERA_PIC_REQUEST = 1000;
    private final int SELECT_IMAGE_REQUEST = 1001;
    public String my_var;
    static ArrayList<Complaint> technicalArraylist;
    private ActivityRegisterNewComplaintBinding binding;
    private Context mContext;
    private RecyclerView.Adapter uploadImageAdapter;
    private ArrayList<Uri> selectedImages = new ArrayList<>();
    private Connector connector;
    private LoginSessionManager loginSessionManager;
    //    private String complaintId = "APL-COM-";
    private String complaintId;
    private ProgressDialog progressDialog;
    private HashMap<String, Object> complaintHashMap = new HashMap<>();
    private ArrayList<String> companyNameList = new ArrayList<>();
    private NetworkHelper networkHelper;
    private Uri outputFileUri = null;
    private SimpleDateFormat iso8601Format;
    static int outdoor, orderbooking, dailyexpenses, complaint, productquery;
    private ArrayList<HashMap<String, String>> customerNameList;
    private SelectImageClickListener selectImageListener = new SelectImageClickListener() {
        @Override
        public void onSelectNewImageClicked() {
            startImageChooser();
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                if (ContextCompat.checkSelfPermission(RegisterNewComplaintActivity.this,
//                        Manifest.permission.READ_EXTERNAL_STORAGE)
//                        != PackageManager.PERMISSION_GRANTED) {
//                    ActivityCompat.requestPermissions(RegisterNewComplaintActivity.this,
//                            new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 3);
//                } else {
//                    startImageChooser();
//                }
//            } else {
//                startImageChooser();
//            }
        }
        @Override
        public void onDeleteSelectedImageClicked(int position) {
            selectedImages.remove(position);
            uploadImageAdapter.notifyItemRemoved(position);
            uploadImageAdapter.notifyItemRangeChanged(0, selectedImages.size());
            setImageHeader();
        }
        @Override
        public void AlertDialogShow(int position) {
            AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
            builder.setIcon(selectedImages.indexOf(position));
            AlertDialog alert = builder.create();
            alert.show();
        }
    };

    /**
     * @param requestCode request code of the returned intent
     * @param permissions resultCode of the file picker request
     * @param grantResults data returned with the intent
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case 3:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    startImageChooser();
                } else {
                    Toast.makeText(mContext, "Please allow permission in settings!", Toast.LENGTH_SHORT).show();
                }
                break;
        }
    }

    /**
     * Dialog For Choosing Image From Gallery or Capture using Camera
     */

    private void startImageChooser() {
        AlertDialog.Builder getImageFrom = new AlertDialog.Builder(mContext);
        final CharSequence[] opsChars = {getResources().getString(R.string.camera), getResources().getString(R.string.opengallery)};
        getImageFrom.setItems(opsChars, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (ContextCompat.checkSelfPermission(RegisterNewComplaintActivity.this,
                                Manifest.permission.CAMERA)
                                != PackageManager.PERMISSION_GRANTED)   {
                            ActivityCompat.requestPermissions(RegisterNewComplaintActivity.this,
                                    new String[]{Manifest.permission.CAMERA }, 4);
                        }
                        else
                        {
                            final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                            final File sdImageMainDirectory = new File(root, fname);
                            outputFileUri = Uri.fromFile(sdImageMainDirectory);
                            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, outputFileUri);
                            startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST);
                        }
                    } else {
                        final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                        final File sdImageMainDirectory = new File(root, fname);
                        outputFileUri = Uri.fromFile(sdImageMainDirectory);
                        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, outputFileUri);
                        startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST);
                    }

                } else if (which == 1) {

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (ContextCompat.checkSelfPermission(RegisterNewComplaintActivity.this,
                                Manifest.permission.READ_EXTERNAL_STORAGE)
                                != PackageManager.PERMISSION_GRANTED)   {
                            ActivityCompat.requestPermissions(RegisterNewComplaintActivity.this,
                                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE }, 3);
                        }
                        else
                        {
                            Intent intent = new Intent();
                            intent.setType("image/*");
                            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                            intent.setAction(Intent.ACTION_GET_CONTENT);
                            startActivityForResult(Intent.createChooser(intent,
                                    getResources().getString(R.string.pickgallery)), SELECT_IMAGE_REQUEST);
                        }
                    } else {
                        Intent intent = new Intent();
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                        intent.setAction(Intent.ACTION_GET_CONTENT);
                        startActivityForResult(Intent.createChooser(intent,
                                getResources().getString(R.string.pickgallery)), SELECT_IMAGE_REQUEST);
                    }

                }
                dialog.dismiss();
            }
        });
        getImageFrom.show();
    }
    public void setImageHeader() {
        if (selectedImages.size() == 0) {
            binding.includeFormPartOne.uploadImageHeader.setText(R.string.upload_images);
        } else {
            binding.includeFormPartOne.uploadImageHeader.setText(R.string.uploaded_images);
        }
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        complaintId = getResources().getString(R.string.intial_name_comp);
        mContext = this;
        root.mkdir();
        iso8601Format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        customerNameList = new ArrayList<>();
        networkHelper = new NetworkHelper(mContext);
        technicalArraylist = new ArrayList<>();
        connector = new Connector(mContext);
        loginSessionManager = new LoginSessionManager(mContext);
        progressDialog = new ProgressDialog(mContext);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_register_new_complaint);
        binding.includeToolbar.toolbar.setTitle(R.string.new_complaint);
        setSupportActionBar(binding.includeToolbar.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        invokeBackDatedWebService();
        invokeTechnicalWebService();
        StrictMode.VmPolicy.Builder builde = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builde.build());
        if (networkHelper.isConnected()) {
            getComplaintIdFromCloud();
        } else {
            final AlertDialog.Builder alertDialog = new AlertDialog.Builder(mContext);
            alertDialog.setCancelable(false);
            alertDialog.setTitle("No internet connection!");
            alertDialog.setMessage("Turn on the internet and press retry button.");
            alertDialog.setPositiveButton("Retry", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    getComplaintIdFromCloud();
                }
            }).setNegativeButton("Back", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    finish();
                }
            }).show();
        }
        setLayoutAndOnClickListeners();
        getNameSuggestions(loginSessionManager.getUserId());
    }

    /**
     * Fetching Client name as per UserId
     * @param userId
     */
    private void getNameSuggestions(String userId) {
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>
                (mContext, android.R.layout.select_dialog_item, companyNameList);
        binding.includeFormPartOne.clientNameEditText.setAdapter(adapter);
        binding.includeFormPartOne.clientNameEditText.setAdapter(adapter);
        binding.includeFormPartOne.clientNameEditText.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                my_var = adapter.getItem(position).toString();
            }
        });
/**
 * Unset the var whenever the user types. Validation will
 * then fail. This is how we enforce selecting from the list.
 */
        binding.includeFormPartOne.clientNameEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        RequestParams params = new RequestParams();
        if (userId.equalsIgnoreCase("49")) {
            params.put("sales_person_id", "ALL");
            params.put("module ", "complaint");
        }else {
            params.put("sales_person_id", userId);
        }
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.post(Constants.GET_CUSTOMER_NAME_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                Log.e("Error 1", String.valueOf(statusCode));
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
                Log.e("Error 1", String.valueOf(statusCode));
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getString("return_code").equals("2")) {
                        JSONArray jsonArray = response.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            HashMap<String, String> entity = new HashMap<>();
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            companyNameList.add(jsonObject.getString("company_name"));
                            entity.put("customerId", jsonObject.getString("customer_id"));
                            entity.put("customerName", jsonObject.getString("company_name"));
                            customerNameList.add(entity);
                        }
                        adapter.notifyDataSetChanged();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }
    private void setLayoutAndOnClickListeners() {
        ArrayAdapter<CharSequence> complaintSpinnerAdapter = ArrayAdapter.createFromResource(this, R.array.complaint_nature,
                R.layout.spinner_item_title);
        complaintSpinnerAdapter.setDropDownViewResource(R.layout.spinner_drop_down_item);
        binding.includeFormPartOne.complaintNatureSpinner.setAdapter(new NothingSelectedSpinnerAdapter
                (this, complaintSpinnerAdapter, R.layout.spinner_complaint_details));
        ArrayAdapter<CharSequence> recommendedActionSpinnerAdapter = ArrayAdapter.createFromResource(this, R.array.recommended_action,
                android.R.layout.simple_spinner_item);
        recommendedActionSpinnerAdapter.setDropDownViewResource(R.layout.spinner_drop_down_item);
        binding.includeFormPartTwo.recommendedActionSpinner.setAdapter(new NothingSelectedSpinnerAdapter
                (this, recommendedActionSpinnerAdapter, R.layout.spinner_recommended_action));
        binding.includeFormPartOne.uploadedImagesRecyclerView.setNestedScrollingEnabled(true);
        binding.includeFormPartOne.uploadedImagesRecyclerView.setHasFixedSize(false);
        binding.includeFormPartOne.uploadedImagesRecyclerView.setLayoutManager(new GridLayoutManager(mContext, 5));
        uploadImageAdapter = new UploadImageAdapter(mContext, selectedImages, selectImageListener);
        binding.includeFormPartOne.uploadedImagesRecyclerView.setAdapter(uploadImageAdapter);
        binding.includeFormPartTwo.getRoot().setVisibility(View.GONE);
        binding.includeFormPartOne.goToNextStep.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /*if (customerNameList.contains(s)) {
                    Toast.makeText(mContext, ""+s, Toast.LENGTH_SHORT).show();
                }else {
                    Toast.makeText(mContext, ""+s, Toast.LENGTH_SHORT).show();
                }*/
                if (isFirstFormValid()) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
                    imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0);
                    setLayoutVisibilityWithAnimation(binding.includeFormPartOne.getRoot(),
                            -binding.includeFormPartOne.getRoot().getWidth(), 0.0f, 400, View.GONE);
                    setLayoutVisibilityWithAnimation(binding.includeFormPartTwo.getRoot(),
                            0, 1.0f, 400, View.VISIBLE);
                    binding.includeFormPartTwo.complaintRemarks.clearFocus();
                    imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0);
                }
            }
        });
        binding.includeFormPartTwo.goToPreviousStep.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setLayoutVisibilityWithAnimation(binding.includeFormPartOne.getRoot(),
                        0, 1.0f, 400, View.VISIBLE);
                setLayoutVisibilityWithAnimation(binding.includeFormPartTwo.getRoot(),
                        binding.includeFormPartTwo.getRoot().getWidth(), 0.0f, 400, View.GONE);
            }
        });
        binding.includeFormPartTwo.registerComplaintButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isSecondFormValid()) {
                    createHashMap();
                    //createPDFAndSendEmail();
                    establishConnection();
                }
            }
        });
        binding.includeFormPartTwo.recommendedActionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                binding.includeFormPartTwo.spinnerErrorTextView.setError(null);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        binding.includeFormPartOne.batchDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });
    }

    private void showDatePickerDialog() {
        Calendar newCalendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(mContext, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar date = Calendar.getInstance();
                date.set(year, monthOfYear, dayOfMonth);
                binding.includeFormPartOne.batchDate.setText(new SimpleDateFormat("dd-MM-yyyy").format(date.getTime()));
            }
        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
        DatePicker datePicker = datePickerDialog.getDatePicker();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, 0 - complaint);
        datePicker.setMinDate(cal.getTimeInMillis());
        datePicker.setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    /**
     * created hashmap for storing and sending data over server
     */
    private void createHashMap() {
        complaintHashMap.clear();
        complaintHashMap.put("complaint_id", complaintId);
        complaintHashMap.put("sales_person_name", loginSessionManager.getUserName());
        complaintHashMap.put("sales_person_id", loginSessionManager.getUserId());
        complaintHashMap.put("customer_name", binding.includeFormPartOne.clientNameEditText.getText().toString());
        complaintHashMap.put("product_name", binding.includeFormPartOne.productName.getText().toString());
        complaintHashMap.put("product_batch_no", binding.includeFormPartOne.batchNumber.getText().toString());
        complaintHashMap.put("product_batch_date", binding.includeFormPartOne.batchDate.getText().toString());
        complaintHashMap.put("complaint_nature", binding.includeFormPartOne.complaintNatureSpinner.getSelectedItem());
        complaintHashMap.put("complaint_details", binding.includeFormPartOne.complaintDetails.getText().toString());
        complaintHashMap.put("sample_collected", binding.includeFormPartOne.selectSampleYes.isChecked() ? 1 : 0);
        complaintHashMap.put("recommended_action", binding.includeFormPartTwo.recommendedActionSpinner.getSelectedItem().toString());
        complaintHashMap.put("priority", binding.includeFormPartTwo.selectPriorityHigh.isChecked() ? "High" :
                binding.includeFormPartTwo.selectPriorityUrgent.isChecked() ? "Urgent" : "Normal");
        complaintHashMap.put("remarks", binding.includeFormPartTwo.complaintRemarks.getText().toString());
        complaintHashMap.put("imageUri", selectedImages);
        complaintHashMap.put("status", "0");
        complaintHashMap.put("action_taken", "");
        complaintHashMap.put("attachment", "");
        complaintHashMap.put("date_created", iso8601Format.format(new Date().getTime()));
        complaintHashMap.put("date_updated", iso8601Format.format(new Date().getTime()));
        for (int i = 0; i < customerNameList.size(); i++) {
            if (binding.includeFormPartOne.clientNameEditText.getText().toString().equals(customerNameList.get(i).get("customerName"))) {
                complaintHashMap.put("customer_id", customerNameList.get(i).get("customerId"));
            }
        }
    }
    private void setLayoutVisibilityWithAnimation(final View view, float xValue, float alpha, int duration, final int visibility) {
        view.animate()
                .translationX(xValue)
                .alpha(alpha)
                .setDuration(duration)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        view.setVisibility(visibility);
                    }
                });
    }

    /**
     * web Service to register complaint
     */
    private void establishConnection() {
        Connector connector = new Connector(mContext);
        progressDialog.setMessage("Registering complaint...");
        progressDialog.show();
        connector.setConnectionCompleteListener(new Connector.ConnectionCompleteListener() {
            @Override
            public void onSuccess(String str) {
                binding.includeFormPartTwo.registerComplaintButton.setEnabled(true);
                progressDialog.hide();
                complaintHashMap.put("image_url", str);
//                Toast.makeText(mContext, str, Toast.LENGTH_SHORT).show();
                insertToLocalDatabase();
                //createPDFAndSendEmail();
                //sendEmail();
                finish();
//                Toast.makeText(mContext, "Success", Toast.LENGTH_LONG).show();
            }
            @Override
            public void onFailure() {
                binding.includeFormPartTwo.registerComplaintButton.setEnabled(true);
                progressDialog.hide();
//                Toast.makeText(mContext, "Failed to submit.", Toast.LENGTH_LONG).show();
            }
        });
        connector.saveComplaintToCloud(complaintHashMap);
    }
    private void insertToLocalDatabase() {
        DatabaseHandler handler = new DatabaseHandler(mContext);
        // complaintHashMap.put("image_url", uploadedImgPath);
        handler.insertComplaintToLocalDB(complaintHashMap);
    }
    /**
     * get path for storing image if API level is above 19
     * @param context state of current activity
     * @param uri intent data
     * @return
     */
    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    public static String getPathAPI19(Context context, Uri uri) {
        String filePath = "";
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
        return filePath;
    }

    /**
     *
     * @param requestCode Request code for choosing files
     * @param resultCode Result code of the files returned by the request
     * @param data Intent returned by the request
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == SELECT_IMAGE_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                if (data.getData() != null) {
                    Uri uri = data.getData();
                    //-----sailaja
                    String filePath = null;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                        filePath = getPathAPI19(getApplicationContext(), uri);
                    }
                    Toast.makeText(mContext, filePath, Toast.LENGTH_SHORT).show();
                    Log.i("MyImages..", filePath);
                    if (filePath != null)
                        selectedImages.add(Uri.fromFile(new File(filePath)));
                    //-----
                    // selectedImages.add(uri);
                    uploadImageAdapter.notifyItemInserted(selectedImages.size());
                } else {
                    int count = data.getClipData().getItemCount();
                    for (int i = 0; i < count && selectedImages.size() <= 4; i++) {
                        Uri selectedImage = data.getClipData().getItemAt(i).getUri();
                        selectedImages.add(selectedImage);
                        uploadImageAdapter.notifyItemInserted(selectedImages.size());
                    }
                }
                uploadImageAdapter.notifyDataSetChanged();
                setImageHeader();
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(mContext, R.string.generic_error_message, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == CAMERA_PIC_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                selectedImages.add(outputFileUri);
                uploadImageAdapter.notifyItemInserted(selectedImages.size());
                setImageHeader();
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    public boolean isFirstFormValid() {
        Boolean isFormValid = true;
        View focusedView = null;
        String s = binding.includeFormPartOne.clientNameEditText.getText().toString();
        Log.v("Register", String.valueOf(companyNameList.contains(s)));
        boolean b = Boolean.parseBoolean(String.valueOf(companyNameList.contains(s)));
        if (binding.includeFormPartOne.clientNameEditText.getText().toString().length() == 0 && b == false) {
        } else {
            binding.includeFormPartOne.clientNameEditText.setError(null);
        }
        if (binding.includeFormPartOne.complaintDetails.getText().toString().length() == 0) {
            isFormValid = false;
            if (focusedView == null) {
                focusedView = binding.includeFormPartOne.complaintDetails;
            }
            binding.includeFormPartOne.complaintDetails.setError(getResources().getString(R.string.empty_field_error));
        } else {
            binding.includeFormPartOne.complaintDetails.setError(null);
        }
        if (!customerNameList.contains(binding.includeFormPartOne.clientNameEditText)) {
        } else {
            binding.includeFormPartOne.clientNameEditText.setError(null);
        }
        if (focusedView != null) {
            focusedView.requestFocus();
        }
        return isFormValid;
    }
    public boolean isSecondFormValid() {
        Boolean isFormValid = true;
        View focusedView = null;
        if (binding.includeFormPartTwo.recommendedActionSpinner.getSelectedItem() == null) {
            isFormValid = false;
            focusedView = binding.includeFormPartTwo.spinnerErrorTextView;
            binding.includeFormPartTwo.spinnerErrorTextView.setError(getResources().getString(R.string.empty_field_error));
        } else {
            binding.includeFormPartTwo.spinnerErrorTextView.setError(null);
        }
        if (focusedView != null) {
            focusedView.requestFocus();
        }
        return isFormValid;
    }

    /**
     * Web Service to get ComplaintId from Server
     */
    public void getComplaintIdFromCloud() {
        progressDialog.setMessage(getString(R.string.fetching_complaint_id));
        progressDialog.setCancelable(false);
        progressDialog.show();
        connector.getComplaintId(loginSessionManager.getUserId(), loginSessionManager.getUserName());
        String fullName = loginSessionManager.getFullName().toUpperCase();
        String[] name = fullName.split(" ");
        for (String aName : name) {
            complaintId += aName.substring(0, 1);
        }
        complaintId += "-";
        connector.setReferenceFetchedListener(new Connector.ReferenceFetchedListener() {
            @Override
            public void onSuccess(String complaintNumber) {
                complaintId += complaintNumber;
                binding.includeFormPartOne.complaintNumber.setText(complaintId);
                binding.includeFormPartTwo.complaintNumber.setText(complaintId);
                progressDialog.hide();
            }
            @Override
            public void onFailure() {
                progressDialog.hide();
                final AlertDialog.Builder alertDialog = new AlertDialog.Builder(mContext);
                alertDialog.setCancelable(false);
                alertDialog.setTitle("Some error occurred!");
                alertDialog.setMessage("Press press retry button to try again.");
                alertDialog.setPositiveButton("Retry", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        getComplaintIdFromCloud();
                    }
                }).setNegativeButton("Back", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                }).show();
            }
        });
    }
    @Override
    public void onBackPressed() {
        if (binding.includeFormPartTwo.getRoot().getVisibility() == View.VISIBLE) {
            setLayoutVisibilityWithAnimation(binding.includeFormPartOne.getRoot(),
                    0, 1.0f, 400, View.VISIBLE);
            setLayoutVisibilityWithAnimation(binding.includeFormPartTwo.getRoot(),
                    binding.includeFormPartTwo.getRoot().getWidth(), 0.0f, 400, View.GONE);
        } else {
            super.onBackPressed();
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
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable,
                                  JSONObject errorResponse) {
            }
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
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
                    dailyexpenses = Integer.parseInt(days.getCompliant());
                    productquery = Integer.parseInt(days.getProductQuery());
                    complaint = Integer.parseInt(days.getCompliant());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }
    /**
     * Web Service for getting technical user details
     */
    public static void invokeTechnicalWebService() {
        RequestParams params = new RequestParams();
        params.put("", "");
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.get(Constants.TECHNICAL_USERS, params, new JsonHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable,
                                  JSONObject errorResponse) {
            }
            @RequiresApi(api = Build.VERSION_CODES.KITKAT)
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    JSONArray jsonArray = response.getJSONArray("users");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        Complaint complaint = new Complaint();
                        complaint.setTechnocalPerson(jsonArray.getString(i));
                        technicalArraylist.add(complaint);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}

