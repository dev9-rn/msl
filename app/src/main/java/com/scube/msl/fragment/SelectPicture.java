package com.scube.msl.fragment;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import androidx.fragment.app.DialogFragment;
import androidx.appcompat.app.AlertDialog;

import com.scube.msl.R;
/**
 * Chooser Dialog for uploading picture
 */
public class SelectPicture extends DialogFragment {
    PictureDialogListener pictureDialogListener;

    public SelectPicture() {
        // Required empty public constructor
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        String[] actions = getResources().getStringArray(R.array.camera_action);
        builder.setTitle("Upload via...")
                .setItems(actions, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        pictureDialogListener.onDialogListItemClick(which);
                    }
                });
        return builder.create();
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        // Verify that the host activity implements the callback interface
        try {
            // Instantiate the NoticeDialogListener so we can send events to the host
            pictureDialogListener = (PictureDialogListener) activity;
        } catch (ClassCastException e) {
            // The activity doesn't implement the interface, throw exception
            throw new ClassCastException(activity.toString()
                    + " must implement PictureDialogListener");
        }
    }

    public interface PictureDialogListener {
        void onDialogListItemClick(int position);
    }
}
