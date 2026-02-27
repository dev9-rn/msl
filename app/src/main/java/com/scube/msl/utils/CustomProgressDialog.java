package com.scube.msl.utils;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

/**
 * Customize Progress Dialog
 */
public class CustomProgressDialog extends DialogFragment {
    static Activity mActivity;
    static ProgressDialog progressDialog;

    public CustomProgressDialog() {
    }

    public static void setActivityContext(Activity activity) {
        mActivity = activity;
    }

    @NonNull
    @Override
    public ProgressDialog onCreateDialog(Bundle savedInstanceState) {
        progressDialog = new ProgressDialog(mActivity);
        progressDialog.setTitle("Please wait");
        return progressDialog;
    }

    public void showDialog() {
        progressDialog.show();
    }

    public void hideDialog() {
        progressDialog.hide();
    }
}
