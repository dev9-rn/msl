package com.scube.msl.activities;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;

import androidx.annotation.RequiresApi;
import androidx.core.content.FileProvider;
import androidx.databinding.DataBindingUtil;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.R;
import com.scube.msl.adapter.NothingSelectedSpinnerAdapter;
import com.scube.msl.databinding.ActivityRegisterNewQueryBinding;
import com.scube.msl.network.Connector;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.FileUtils;
import com.scube.msl.utils.NetworkHelper;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import cz.msebera.android.httpclient.Header;

import static com.scube.msl.activities.RegisterNewComplaintActivity.getPathAPI19;
import static com.scube.msl.utils.Constants.NEW_QUERY_URL;

/**
 * Class for Regestering new Product Query
 */
public class RegisterNewQueryActivity extends AppCompatActivity {
//    final File root = new File(Environment.getExternalStorageDirectory() + File.separator + "test" + File.separator);
    String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
     String imageFileName = "JPEG_" + timeStamp + ".jpg";
    File root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
//    final File root = new File(storageDir, imageFileName);
    int currentapiVersion = android.os.Build.VERSION.SDK_INT;

    private final int CAMERA_PIC_REQUEST = 1000;
    private final int SELECT_IMAGE_REQUEST = 1001;
    private ActivityRegisterNewQueryBinding binding;
    private Context mContext;
    private SimpleDateFormat iso8601Format;
    private NetworkHelper networkHelper;
    private Connector connector;
    private LoginSessionManager loginSessionManager;
    private ProgressDialog progressDialog;
    private ArrayList<HashMap<String, String>> customerNameList = new ArrayList<>();
    private ArrayList<String> companyNameList = new ArrayList<>();
    private String queryId = "MSL-PQR-";
    private Uri outputFileUri = null;
    private HashMap<String, Object> queryHashMap = new HashMap<>();
    private ArrayAdapter<String> adapter;
    static int complaint;
    QueryListActivity queryListActivity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = this;
        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());
        root.mkdir();
        iso8601Format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        networkHelper = new NetworkHelper(mContext);
        connector = new Connector(mContext);
        loginSessionManager = new LoginSessionManager(mContext);
        queryListActivity = new QueryListActivity();
        progressDialog = new ProgressDialog(mContext);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_register_new_query);
        binding.includeToolbar.toolbar.setTitle(R.string.title_query);
        setSupportActionBar(binding.includeToolbar.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        if (networkHelper.isConnected()) {
            getQueryIdFromCloud();
        } else {
            final AlertDialog.Builder alertDialog = new AlertDialog.Builder(mContext);
            alertDialog.setCancelable(false);
            alertDialog.setTitle("No internet connection!");
            alertDialog.setMessage("Turn on the internet and press retry button.");
            alertDialog.setPositiveButton("Retry", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    getQueryIdFromCloud();
                }
            }).setNegativeButton("Back", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    finish();
                }
            }).show();
        }
        setLayoutAndOnClickListeners();
        getNameSuggestions();
    }

    private void setLayoutAndOnClickListeners() {
        adapter = new ArrayAdapter<String>(mContext, android.R.layout.select_dialog_item, companyNameList);
        binding.includeFormPartOne.clientNameEditText.setAdapter(adapter);
        binding.includeFormPartOne.clientNameEditText.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                //Toast.makeText(mContext, adapter.getItem(position).toString(), Toast.LENGTH_SHORT).show();
                for (int i = 0; i < customerNameList.size(); i++) {
                    if (binding.includeFormPartOne.clientNameEditText.getText().toString()
                            .equals(customerNameList.get(i).get("customerName"))) {
                       /* binding.includeFormPartOne.customerEmailId.setText(customerNameList.get(i).get("customerEmail")
                                != null || !customerNameList.get(i).get("customerEmail").equals("null")
                                ? customerNameList.get(i).get("customerEmail") : "");*/
                        /*binding.includeFormPartOne.customerPhone.setText(customerNameList.get(i).get("customerPhone")
                                != null || !customerNameList.get(i).get("customerPhone").equals("null")
                                ? customerNameList.get(i).get("customerPhone") : "");*/
                    }
                }
            }
        });
        binding.includeFormPartTwo.getRoot().setVisibility(View.GONE);
        ArrayAdapter<CharSequence> recommendedActionSpinnerAdapter = ArrayAdapter.createFromResource(this, R.array.recommended_action_query,
                android.R.layout.simple_spinner_item);
        recommendedActionSpinnerAdapter.setDropDownViewResource(R.layout.spinner_drop_down_item);
        binding.includeFormPartTwo.recommendedActionSpinner.setAdapter(new NothingSelectedSpinnerAdapter
                (this, recommendedActionSpinnerAdapter, R.layout.spinner_recommended_action));
        binding.includeFormPartOne.goToNextStep.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isFirstFormValid()) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
                    imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0);
                    setLayoutVisibilityWithAnimation(binding.includeFormPartOne.getRoot(),
                            -binding.includeFormPartOne.getRoot().getWidth(), 0.0f, 400, View.GONE);
                    setLayoutVisibilityWithAnimation(binding.includeFormPartTwo.getRoot(),
                            0, 1.0f, 400, View.VISIBLE);
                    binding.includeFormPartTwo.queryRemarks.clearFocus();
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
        binding.includeFormPartTwo.registerQueryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isSecondFormValid()) {
                    createHashMap();
                    establishConnection();
                }
            }
        });
        binding.includeFormPartOne.removeImgButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.includeFormPartOne.selectImage.setImageResource(R.drawable.ic_file_upload_black_24dp);
                binding.includeFormPartOne.selectImage.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startImageChooser();
//                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                            if (ContextCompat.checkSelfPermission(RegisterNewQueryActivity.this,
//                                    Manifest.permission.READ_EXTERNAL_STORAGE)
//                                    != PackageManager.PERMISSION_GRANTED) {
//                                ActivityCompat.requestPermissions(RegisterNewQueryActivity.this,
//                                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 3);
//                            } else {
//                                startImageChooser();
//                            }
//                        } else {
//                            startImageChooser();
//                        }
                    }
                });
            }
        });
        binding.includeFormPartOne.selectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (ContextCompat.checkSelfPermission(RegisterNewQueryActivity.this,
                            Manifest.permission.READ_EXTERNAL_STORAGE)
                            != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(RegisterNewQueryActivity.this,
                                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 3);
                    } else {
                        startImageChooser();
                    }
                } else {
                    startImageChooser();
                }
            }
        });
    }

    /**
     * Web Service for adding Product Query
     */
    private void establishConnection() {
        connector = new Connector(mContext);
        progressDialog.setMessage(getString(R.string.sending_query));
        progressDialog.show();
        connector.setConnectionCompleteListener(new Connector.ConnectionCompleteListener() {
            @Override
            public void onSuccess(String str) {
                binding.includeFormPartTwo.registerQueryButton.setEnabled(true);
                progressDialog.hide();
                queryHashMap.put("image_url", str);
                Log.e("image_url", str);
//                finish();
                Toast.makeText(mContext, "Product Query Added Successfully", Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure() {
                binding.includeFormPartTwo.registerQueryButton.setEnabled(true);
                progressDialog.hide();
                Toast.makeText(mContext, "Failed to submit.", Toast.LENGTH_LONG).show();
            }
        });
        saveQueryToCloud(queryHashMap);
    }

    /**
     * Web Service to save query on cloud along with captured images
     *
     * @param queryHashMap
     */
    public void saveQueryToCloud(HashMap<String, Object> queryHashMap) {
        RequestParams requestParam = new RequestParams();
        for (String key : queryHashMap.keySet()) {
            if (key.equals("imageUri") && queryHashMap.get("imageUri") != null) {
                try {
                    if (outputFileUri == null) {
                        Toast.makeText(mContext, "Uri null", Toast.LENGTH_SHORT).show();
                    } else {
//                        requestParam.put("file", compressFile(FileUtils.getPath(this, outputFileUri)));
//                        requestParam.put("file", compressFile(getRealPathFromURI(outputFileUri)));
                        if(currentapiVersion < Build.VERSION_CODES.KITKAT) {
                            requestParam.put("file", compressFile(FileUtils.getPath(this, outputFileUri)));
                        }
                        else
                        {
                            requestParam.put("file",new File(getRealPathFromURI(outputFileUri)));
//                            requestParam.put("file",new File(getPathAPI19(RegisterNewQueryActivity.this,outputFileUri)));
                        }
                    }
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                    Log.e("saveQueryToCloud", "File exceptionxxx");
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(mContext, "Uri exec", Toast.LENGTH_SHORT).show();
                }
            } else {
                requestParam.add(key, String.valueOf(queryHashMap.get(key)));
            }
        }
        runRequest(requestParam, NEW_QUERY_URL);
    }

    private String getRealPathFromURI(Uri contentURI) {
        String result;
        Cursor cursor = getContentResolver().query(contentURI, null, null, null, null);
        if (cursor == null) { // Source is Dropbox or other similar local file path
            result = contentURI.getPath();
        } else {
            cursor.moveToFirst();
            int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            result = cursor.getString(idx);
            cursor.close();
        }
        return result;
    }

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
     * @param filePath path of file whihc needs to be compress
     * @return
     */
    private File compressFile(String filePath) {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
//            File directory = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + File.separator + "SalesSupport");
            File directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
            File imageFile = new File(directory, "IMG_COMPRESSED_" + timeStamp + ".jpg");
            Bitmap bitmap = BitmapFactory.decodeFile(filePath);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bos);
            FileOutputStream outputStream = new FileOutputStream(imageFile);
            outputStream.write(bos.toByteArray());
            outputStream.flush();
            outputStream.close();
            return imageFile;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Connector.ConnectionCompleteListener listener;

    /**
     * @param params   data send to the server
     * @param urlToHit according to type of function
     */
    private void runRequest(RequestParams params, String urlToHit) {
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.setResponseTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        params.setForceMultipartEntityContentType(true);
        client.post(getApplicationContext(), urlToHit, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressDialog.hide();
                if (responseBody != null && responseBody.length > 0) {
                    try {
                        JSONObject jsonObj = new JSONObject(new String(responseBody));
                        if (jsonObj.get("status").equals("true")) {
                            String temp = jsonObj.toString();
                            if (jsonObj.has("images")) {
                            } else {
                            }
                            Toast.makeText(getApplicationContext(), "Product Query Added Successfully", Toast.LENGTH_SHORT).show();
                            insertToLocalDatabase();
                            finish();
                        } else {
                            Toast.makeText(getApplicationContext(), "" + jsonObj.get("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                    }
                } else {
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressDialog.hide();
                Toast.makeText(getApplicationContext(), "Some error occurred", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * add data into local database
     */
    private void insertToLocalDatabase() {
        DatabaseHandler handler = new DatabaseHandler(mContext);
        handler.insertQueryToLocalDB(queryHashMap);
    }

    /**
     * @param uri returns uri of the image
     * @return
     */
    public String getPath(Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
        if (cursor == null) return null;
        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        String s = cursor.getString(column_index);
        cursor.close();
        return s;
    }

    /**
     * Creating hashmap
     */
    private void createHashMap() {
        try {
            queryHashMap.clear();
            queryHashMap.put("query_id", queryId);
            queryHashMap.put("customer_name", binding.includeFormPartOne.clientNameEditText.getText().toString());
            queryHashMap.put("customer_email", binding.includeFormPartOne.customerEmailId.getText().toString());
            queryHashMap.put("customer_number", binding.includeFormPartOne.customerPhone.getText().toString());
            queryHashMap.put("query_details", binding.includeFormPartOne.queryDetails.getText().toString());
            queryHashMap.put("sales_person_name", loginSessionManager.getUserName());
            queryHashMap.put("sales_person_id", loginSessionManager.getUserId());
            queryHashMap.put("entry_date", iso8601Format.format(new Date().getTime()));
            queryHashMap.put("product_application", binding.includeFormPartOne.productApplication.getText().toString());
            queryHashMap.put("imageUri", outputFileUri);
            queryHashMap.put("sample_collected", binding.includeFormPartOne.selectSampleYes.isChecked() ? 1 : 0);
            queryHashMap.put("requirement", binding.includeFormPartOne.customerRequirement.getText().toString());
            queryHashMap.put("present_supplier_name", binding.includeFormPartOne.currentSupplier.getText().toString());
            queryHashMap.put("recommended_action", binding.includeFormPartTwo.recommendedActionSpinner.getSelectedItem().toString());
            queryHashMap.put("priority", binding.includeFormPartTwo.selectPriorityHigh.isChecked() ? "High" :
                    binding.includeFormPartTwo.selectPriorityUrgent.isChecked() ? "Urgent" : "Normal");
            queryHashMap.put("remarks", binding.includeFormPartTwo.queryRemarks.getText().toString());
            queryHashMap.put("status", "0");
            queryHashMap.put("action_taken", "");
            queryHashMap.put("attachment", "");
            queryHashMap.put("date_updated", iso8601Format.format(new Date().getTime()));
            queryHashMap.put("date_created", iso8601Format.format(new Date().getTime()));
            for (int i = 0; i < customerNameList.size(); i++) {
                if (binding.includeFormPartOne.clientNameEditText.getText().toString().equals(customerNameList.get(i).get("customerName"))) {
                    queryHashMap.put("customer_id", customerNameList.get(i).get("customerId"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(mContext, "Hashmap exec", Toast.LENGTH_SHORT).show();
        }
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
                        if (ContextCompat.checkSelfPermission(RegisterNewQueryActivity.this,
                                Manifest.permission.CAMERA)
                                != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(RegisterNewQueryActivity.this,
                                    new String[]{Manifest.permission.CAMERA}, 4);
                        } else {
                            final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                            final File sdImageMainDirectory = new File(root, fname);
                            outputFileUri = Uri.fromFile(sdImageMainDirectory);
//                            outputFileUri = FileProvider.getUriForFile(mContext, mContext.getApplicationContext().getPackageName() + ".my.package.name.provider", sdImageMainDirectory);
                            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, outputFileUri);
                            startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST);
                        }
                    } else {
                        final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                        final File sdImageMainDirectory = new File(root, fname);
                        outputFileUri = Uri.fromFile(sdImageMainDirectory);
//                        outputFileUri = FileProvider.getUriForFile(mContext, mContext.getApplicationContext().getPackageName() + ".my.package.name.provider", sdImageMainDirectory);
                        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, outputFileUri);
                        startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST);
                    }

                } else if (which == 1) {

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (ContextCompat.checkSelfPermission(RegisterNewQueryActivity.this,
                                Manifest.permission.READ_EXTERNAL_STORAGE)
                                != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(RegisterNewQueryActivity.this,
                                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 3);
                        } else {
                            Intent intent = new Intent();
                            intent.setType("image/*");
                            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
                            intent.setAction(Intent.ACTION_GET_CONTENT);
                            startActivityForResult(Intent.createChooser(intent,
                                    getResources().getString(R.string.pickgallery)), SELECT_IMAGE_REQUEST);
                        }
                    } else {
                        Intent intent = new Intent();
                        intent.setType("image/*");
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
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


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == SELECT_IMAGE_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                outputFileUri = data.getData();
                String filePath = null;
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
                    Log.i("Uri String..", outputFileUri.toString());
                    filePath = getPathAPI19(getApplicationContext(), outputFileUri);
                }
                Toast.makeText(mContext, filePath, Toast.LENGTH_SHORT).show();
                Log.i("MyImages..", filePath);
                if (filePath != null)
                    // selectedImages.add(Uri.fromFile(new File(filePath)));
                    outputFileUri = Uri.fromFile(new File(filePath));
                loadImage(Uri.fromFile(new File(filePath)));
//                //---
//                loadImage(outputFileUri);
            } else if (resultCode == Activity.RESULT_CANCELED) {
            }
        } else if (requestCode == CAMERA_PIC_REQUEST) {
            loadImage(outputFileUri);
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    void loadImage(final Uri imageUri) {
        Glide.with(mContext)
                .load(imageUri)
                .centerCrop()
                .into(binding.includeFormPartOne.selectImage);
        binding.includeFormPartOne.selectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                enlargeImage(String.valueOf(imageUri));
            }
        });
    }

    /**
     * image will gets zoom after calling this method
     *
     * @param filePath
     */
    public void enlargeImage(final String filePath) {
        // TODO Auto-generated method stub
        AlertDialog.Builder alertadd = new AlertDialog.Builder(
                mContext);
        final LayoutInflater factory = LayoutInflater.from(mContext);
        final View view = factory.inflate(R.layout.custom, null);
        final ImageView image = (ImageView) view.findViewById(R.id.imageView);
        Picasso.Builder builder = new Picasso.Builder(this);
        builder.listener(new Picasso.Listener() {
            @Override
            public void onImageLoadFailed(Picasso picasso, Uri uri, Exception exception) {
                Toast.makeText(mContext, "Image Not Avaliable", Toast.LENGTH_SHORT).show();
                exception.printStackTrace();
            }
        });
        builder.build().load(filePath.replaceAll(" ", "%20")).into(image);
        alertadd.setView(view);
        alertadd.setPositiveButton("Close", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                dialog.dismiss();
            }
        });
        alertadd.show();
    }

    /**
     * @param requestCode  Request code for choosing files
     * @param permissions  Result code of the files returned by the request
     * @param grantResults Intent returned by the request
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case 4:
                if(grantResults[0] == PackageManager.PERMISSION_GRANTED)
                {
                    final String fname = "img_" + System.currentTimeMillis() + ".jpg";
                    final File sdImageMainDirectory = new File(root, fname);
                    outputFileUri = Uri.fromFile(sdImageMainDirectory);
//                            outputFileUri = FileProvider.getUriForFile(mContext, mContext.getApplicationContext().getPackageName() + ".my.package.name.provider", sdImageMainDirectory);
                    Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, outputFileUri);
                    startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST);
                }
                break;

            case 3:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    startImageChooser();
                } else {
                    Toast.makeText(mContext, "Please allow permission in settings!", Toast.LENGTH_SHORT).show();
                }
                break;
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

    public boolean isFirstFormValid() {
        Boolean isFormValid = true;
        View focusedView = null;
        if (binding.includeFormPartOne.clientNameEditText.getText().toString().length() == 0) {
            isFormValid = false;
            focusedView = binding.includeFormPartOne.clientNameEditText;
            binding.includeFormPartOne.clientNameEditText.setError(getResources().getString(R.string.empty_field_error));
        } else {
            binding.includeFormPartOne.clientNameEditText.setError(null);
        }
        if (binding.includeFormPartOne.queryDetails.getText().toString().length() == 0) {
            isFormValid = false;
            if (focusedView == null) {
                focusedView = binding.includeFormPartOne.queryDetails;
            }
            binding.includeFormPartOne.queryDetails.setError(getResources().getString(R.string.empty_field_error));
        } else {
            binding.includeFormPartOne.queryDetails.setError(null);
        }
        if (binding.includeFormPartOne.productApplication.getText().toString().length() == 0) {
            isFormValid = false;
            if (focusedView == null) {
                focusedView = binding.includeFormPartOne.productApplication;
            }
            binding.includeFormPartOne.productApplication.setError(getResources().getString(R.string.empty_field_error));
        } else {
            binding.includeFormPartOne.productApplication.setError(null);
        }
        if (focusedView != null) {
            focusedView.requestFocus();
        }
        return isFormValid;
    }

    /**
     * web Service for getting query id from cloud
     */
    public void getQueryIdFromCloud() {
        progressDialog.setMessage(getString(R.string.fetching_query_id));
        progressDialog.setCancelable(false);
        progressDialog.show();
        connector.getQueryId(loginSessionManager.getUserId(), loginSessionManager.getUserName());
        String fullName = loginSessionManager.getFullName().toUpperCase();
        String[] name = fullName.split(" ");
        for (String aName : name) {
            queryId += aName.substring(0, 1);
        }
        queryId += "-";
        connector.setReferenceFetchedListener(new Connector.ReferenceFetchedListener() {
            @Override
            public void onSuccess(String complaintNumber) {
                queryId += complaintNumber;
                binding.includeFormPartOne.queryNumber.setText("Query ID: " + queryId);
                binding.includeFormPartTwo.queryNumber.setText("Query ID: " + queryId);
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
//                        getQueryIdFromCloud();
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
     * web Api for auto name suggestion of customers
     */
    private void getNameSuggestions() {
        RequestParams params = new RequestParams();
        params.put("sales_person_id", loginSessionManager.getUserId());
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.post(Constants.GET_CUSTOMER_NAME_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONArray errorResponse) {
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
//                            entity.put("customerEmail", jsonObject.getString("customer_emailid"));
//                            entity.put("customerPhone", jsonObject.getString("customer_mobile"));
                            customerNameList.add(entity);
                        }
                    }
                    adapter.notifyDataSetChanged();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
