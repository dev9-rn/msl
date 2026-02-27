package com.scube.msl.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.pojos.DigitalLocker;

import java.io.InputStream;
import java.util.ArrayList;

/**
 * Document adapter for displaying last entered complaint
 */
public class DocumentAdapter extends ArrayAdapter<DigitalLocker> {
    ArrayList<DigitalLocker> digitalLockerArrayList;
    LayoutInflater vi;
    int Resource;
    ViewHolder holder;

    public DocumentAdapter(Context context, int resource, ArrayList<DigitalLocker> objects) {
        super(context, resource, objects);
        vi = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        Resource = resource;
        digitalLockerArrayList = objects;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // convert view = design
        View v = convertView;
        if (v == null) {
            holder = new ViewHolder();
            v = vi.inflate(Resource, null);
            holder.imageview = (ImageView) v.findViewById(R.id.ivImage);
            holder.textView = (TextView) v.findViewById(R.id.textview77);
            v.setTag(holder);
        } else {
            holder = (ViewHolder) v.getTag();
        }
        String s = digitalLockerArrayList.get(position).getImgUrl();
        holder.textView.setText(s.substring(s.lastIndexOf('/') + 1));
        if (s.endsWith(".png")) {
            holder.imageview.setImageResource(R.drawable.ic_photography111);
        } else if (s.endsWith(".pdf")) {
            holder.imageview.setImageResource(R.drawable.ic_file_pdf);
        } else if (s.endsWith(".mp4")) {
            holder.imageview.setImageResource(R.drawable.ic_mp42);
        } else if (s.endsWith(".doc")) {
            holder.imageview.setImageResource(R.drawable.ic_doc);
        } else if (s.endsWith(".MP4")) {
            holder.imageview.setImageResource(R.drawable.ic_mp42);
        } else if (s.endsWith(".jpg")) {
            holder.imageview.setImageResource(R.drawable.ic_photography111);
        }
        new DownloadImageTask(holder.imageview).execute(digitalLockerArrayList.get(position).getImgUrl());
        return v;
    }

    static class ViewHolder {
        public ImageView imageview;
        public TextView textView;
    }

    /**
     * Async Background task for loading images
     */

    private class DownloadImageTask extends AsyncTask<String, Void, Bitmap> {
        ImageView bmImage;

        public DownloadImageTask(ImageView bmImage) {
            this.bmImage = bmImage;
        }

        protected Bitmap doInBackground(String... urls) {
            String urldisplay = urls[0];
            Bitmap mIcon11 = null;
            try {
                InputStream in = new java.net.URL(urldisplay).openStream();
                mIcon11 = BitmapFactory.decodeStream(in);
            } catch (Exception e) {
                Log.e("Error", e.getMessage());
                e.printStackTrace();
            }
            return mIcon11;
        }

        protected void onPostExecute(Bitmap result) {
        }
    }
}
