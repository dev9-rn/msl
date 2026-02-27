package com.scube.msl.adapter;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.scube.msl.R;
/**
 * RecyclerViewAdapter for Displaying Home Page Modules
 */

public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerViewAdapter.MyViewHolder> {
    String[] title = {"Outdoor entry",
            "Order Booking",
            "Daily Expenses",
            "Complaint",
            "Product Query",
            "DigitalLocker",
            "OutBox",
            "Settings",
            "FAQ's",
            "Logout"};
    Integer[] images = {R.drawable.ic_door_open,
            R.drawable.ic_format_list_checks,
            R.drawable.ic_monetization_on_black_24dp,
            R.drawable.ic_support,
            R.drawable.ic_information,
            R.drawable.ic_lock_outline_black_24dp,
            R.drawable.ic_outbox,
            R.drawable.ic_settings,
            R.drawable.ic_comment_question,
            R.drawable.ic_exit_to_app_black_24px};
    Context context;
    private LayoutInflater inflater;

    public RecyclerViewAdapter(Context mContext) {
        inflater = LayoutInflater.from(mContext);
        this.context = mContext;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.album_card, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        try {
            holder.title.setText(title[position]);
            holder.thumbnail.setImageResource(images[position]);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return title.length;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView title, count;
        public ImageView thumbnail;

        public MyViewHolder(View view) {
            super(view);
            title = (TextView) view.findViewById(R.id.home_title);
            thumbnail = (ImageView) view.findViewById(R.id.home_thumbnail);
        }
    }
    /**
     * Click listener for popup menu items
     */
}
