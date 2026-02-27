package com.scube.msl.adapter;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.net.Uri;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.scube.msl.R;
import com.scube.msl.SelectImageClickListener;
import com.scube.msl.activities.RegisterNewComplaintActivity;

import java.util.ArrayList;
/**
 * UploadImageAdapter for uploading images in Complaint Activity
 */
public class UploadImageAdapter extends RecyclerView.Adapter {
    private final int TYPE_HEADER = 0;
    private final int TYPE_ITEM = 1;
    RegisterNewComplaintActivity activity;
    private Context mContext;
    private ArrayList<Uri> selectedImages = new ArrayList<>();
    private SelectImageClickListener selectImageListener;

    public UploadImageAdapter(Context mContext, ArrayList<Uri> selectedImages, SelectImageClickListener selectImageListener) {
        this.mContext = mContext;
        this.selectedImages = selectedImages;
        this.selectImageListener = selectImageListener;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        activity = new RegisterNewComplaintActivity();
        if (viewType == TYPE_HEADER) {
            View layoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.upload_image, null);
            return new MyHeaderHolder(layoutView);
        } else if (viewType == TYPE_ITEM) {
            View layoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.uploaded_image_layout, null);
            return new MyItemHolder(layoutView);
        }
        return null;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int position) {
        if (viewHolder instanceof MyItemHolder) {
            MyItemHolder holder = (MyItemHolder) viewHolder;
            Glide.with(mContext)
                    .load(selectedImages.get(position))
                    .centerCrop()
                    .into(holder.selectedImageImageView);
            holder.bind(position);
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (selectedImages.size() <= 4) {
            if (position == selectedImages.size()) {
                return TYPE_HEADER;
            }
            return TYPE_ITEM;
        }
        return TYPE_ITEM;
    }

    @Override
    public int getItemCount() {
        if (selectedImages.size() <= 4) {
            return selectedImages.size() + 1;
        } else {
        }
        return selectedImages.size();
    }

    private class MyHeaderHolder extends RecyclerView.ViewHolder {
        MyHeaderHolder(View layoutView) {
            super(layoutView);
            layoutView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectImageListener.onSelectNewImageClicked();
                }
            });
        }
    }

    private class MyItemHolder extends RecyclerView.ViewHolder {
        private ImageView selectedImageImageView;

        MyItemHolder(View layoutView) {
            super(layoutView);
            selectedImageImageView = (ImageView) layoutView.findViewById(R.id.uploaded_image);
        }

        void bind(final int position) {
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
//                    selectImageListener.onDeleteSelectedImageClicked(position);
                    final Uri s = selectedImages.get(position);
//                    enlargeImage(String.valueOf(s));
                    final Dialog nagDialog = new Dialog(mContext, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
                    nagDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    nagDialog.setCancelable(true);
                    nagDialog.setContentView(R.layout.preview_image);
                    Button btnRemove = (Button) nagDialog.findViewById(R.id.btnremove);
//                    Button btnBack = (Button)nagDialog.findViewById(R.id.btnback);
                    ImageView ivPreview = (ImageView) nagDialog.findViewById(R.id.iv_preview_image);
                    ivPreview.setImageURI(s);
                    btnRemove.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
//                            selectImageListener.onDeleteSelectedImageClicked();
                            AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
                            builder.setMessage("Are you sure to remove this item")
                                    .setCancelable(false)
                                    .setPositiveButton("Back", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            dialog.dismiss();
                                            nagDialog.dismiss();
                                        }
                                    })
                                    .setNegativeButton("Remove", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            selectedImages.remove(position);
                                            notifyItemRemoved(position);
                                            notifyItemRangeChanged(0, selectedImages.size());
//                                            activity.setImageHeader();
                                            dialog.dismiss();
                                            nagDialog.dismiss();
                                        }
                                    });
                            AlertDialog alert = builder.create();
                            alert.show();
                        }
                    });
                    nagDialog.show();
                }
            });
        }
    }
}
