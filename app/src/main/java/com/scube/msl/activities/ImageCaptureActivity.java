package com.scube.msl.activities;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.scube.msl.R;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *  Image Capture For digital Locker
 */
public class ImageCaptureActivity extends AppCompatActivity {
    public static final int MEDIA_TYPE_IMAGE = 1;
    private static final int CAPTURE_IMAGE_ACTIVITY_REQUEST_CODE = 100;
    private static File imageFile;
    ImageView ivCapture, ivEdit;
    EditText etFileName;
    Button btnSave, btnBack;
    boolean imageCaptured = false;
    Toolbar toolbar;

    private static Uri getOutputMediaFileUri(int type) {
        return Uri.fromFile(getOutputMediaFile(type));
    }

    /**
     * Create a File for saving an image or video
     */
    private static File getOutputMediaFile(int type) {
        // To be safe, you should check that the SDCard is mounted
        // using Environment.getExternalStorageState() before doing this.
        File mediaStorageDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath(), "/SalesSupport");
        // This location works best if you want the created images to be shared
        // between applications and persist after your app has been uninstalled.
        // Create the storage directory if it does not exist
        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) {
                //Log.d("MyCamera", "failed to create directory");
                return null;
            }
        }
        /**
         * Create a media file name
         */
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File mediaFile;
        if (type == MEDIA_TYPE_IMAGE) {
            mediaFile = new File(mediaStorageDir.getPath() + File.separator +
                    "IMG_" + timeStamp + ".jpg");
            imageFile = mediaFile;
        } else {
            return null;
        }
        return mediaFile;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_capture);
        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());
        initializeViews();
        isAllPermissionGranted();
        ivEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imageCaptured && imageFile != null) {
                    imageFile.delete();
                }
                if(isAllPermissionGranted()) {
                    startCameraActivity();
                }
            }
        });
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!etFileName.getText().toString().isEmpty()) {
                    if (isFileNameChanged()) {
                        //Rename the file
                        renameFile();
                    }
                    //set result and finish.
                    setResultAndFinish(RESULT_OK, true);
                } else {
                    if (imageCaptured) {
                        Toast.makeText(ImageCaptureActivity.this, "Please enter file name.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(ImageCaptureActivity.this, "Please capture an image first.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
        /**
         * Handle on back key pressed event captured image wont saved cancelled result send n stop activity
         */
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imageCaptured && imageFile != null) {
                    imageFile.delete();
                }
                setResultAndFinish(RESULT_CANCELED, false);
            }
        });
    }

    /**
     * @param result
     * @param imageCaptured image of digital locker which is uploaded
     */
    private void setResultAndFinish(int result, boolean imageCaptured) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("imageCaptured", imageCaptured);
        setResult(result, resultIntent);
        finish();
    }

    /**
     * rename existing file
     */
    private void renameFile() {
        File rootDirectory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath()
                , "/SalesSupport");
        File newFileName = new File(rootDirectory, etFileName.getText().toString() + ".jpg");
        imageFile.renameTo(newFileName);
    }

    /**
     * @return boolean value
     */
    private boolean isFileNameChanged() {
        return !imageFile.getName().equals(etFileName.getText().toString());
    }

    private void initializeViews() {
        ivCapture = (ImageView) findViewById(R.id.ivCapture);
        ivEdit = (ImageView) findViewById(R.id.ivEdit);
        etFileName = (EditText) findViewById(R.id.etFileName);
        btnSave = (Button) findViewById(R.id.btnSave);
        btnBack = (Button) findViewById(R.id.btnBack);
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setTitle("Capture image");
        setSupportActionBar(toolbar);
    }

    /**
     * Open Image Chooser Dialog Box
     */
    private void startCameraActivity() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        Uri fileUri;
        fileUri = getOutputMediaFileUri(MEDIA_TYPE_IMAGE); // create a file to save the image
        intent.putExtra(MediaStore.EXTRA_OUTPUT, fileUri); // set the image file name
        // start the image capture Intent
        startActivityForResult(intent, CAPTURE_IMAGE_ACTIVITY_REQUEST_CODE);
    }
    /**
     * store the result of captured image
     * @param requestCode request code of the returned intent
     * @param resultCode resultCode of the file picker request
     * @param data data returned with the intent
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == CAPTURE_IMAGE_ACTIVITY_REQUEST_CODE)
            if (resultCode == RESULT_OK) {
                ivCapture.setImageURI(Uri.fromFile(imageFile));
                //Set the image to image view.
//                Bitmap bp = (Bitmap) data.getExtras().get("data");
//                ivCapture.setImageBitmap(bp);
                //Set the file name to edit text.
                etFileName.setText(imageFile.getName());
                //Image is captured
                imageCaptured = true;
            } else {
                imageCaptured = false;
            }
    }


    public boolean isAllPermissionGranted() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED && checkSelfPermission(android.Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
//                SelectPicture pictureDialog = new SelectPicture();
//                pictureDialog.show(getSupportFragmentManager(), "od");

                return true;
            } else {

                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.CAMERA}, 1);
                return false;
            }
        } else { //permission is automatically granted on sdk<23 upon installation
            return true;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        for (String permission : permissions) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
                //denied
                Toast.makeText(ImageCaptureActivity.this, "Permission to access storage and camera is required to upload image!!!", Toast.LENGTH_LONG).show();
                Log.e("denied", permission);
            } else {
                if (ActivityCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
                    //allowed
                    Log.e("allowed", permission);
//                    startCameraActivity();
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
    }

}
