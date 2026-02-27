package com.scube.msl.adapter;

import android.content.Context;
import android.graphics.Color;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.utils.DatabaseHandler;

/**
 * Dashboard Adapter for displaying modules
 */
public class DashboardAdapter extends RecyclerView.Adapter<DashboardAdapter.MyViewHolder> {
    String[] title = {"Outdoor Entries",
            "Orders Booked",
            "Daily Expenses",
            "Complaints",
            "Product Queries"};
    Integer[] images = {R.drawable.ic_door_open,
            R.drawable.ic_format_list_checks,
            R.drawable.ic_monetization_on_black_24dp,
            R.drawable.ic_if_online_support_2639877,
            R.drawable.ic_help_outline_black_24dp};
    Context context;
    int outdoorEntries, orderBookings, complaints,dailyExpenses, productQuery;
    private LayoutInflater inflater;
    public DashboardAdapter(Context mContext) {
        inflater = LayoutInflater.from(mContext);
        this.context = mContext;
    }
    @Override
    public DashboardAdapter.MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.dashboard_row_item, parent, false);
        return new DashboardAdapter.MyViewHolder(itemView);
    }
    /**
     * fetching data from db method and bind into textviews
     * @param holder store data that makes binding view contents easier.
     * @param position position of modules declared in array
     */
    @Override
    public void onBindViewHolder(DashboardAdapter.MyViewHolder holder, int position) {
        DatabaseHandler handler = new DatabaseHandler(context);
        outdoorEntries = handler.getSizeOfOutdoorEntry();
        complaints = handler.getSizeOfComplaints();
        dailyExpenses = handler.getSizeOfDailyExpenses();
        productQuery = handler.getSizeOfQuery();
        orderBookings = handler.getSizeOrderBooking();
        holder.titletv.setText(title[position]);
        holder.thumbnail.setImageResource(images[position]);
        if (position == 0) {
            holder.thumbnail.setColorFilter(Color.parseColor("#fc5623"));
            holder.count.setTextColor(Color.parseColor("#000000"));
            holder.count.setText(String.valueOf(outdoorEntries));
            holder.titletv.setTextColor(Color.parseColor("#828284"));
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
        } else if (position == 1) {
            holder.thumbnail.setColorFilter(Color.parseColor("#63c6e3"));
            holder.count.setTextColor(Color.parseColor("#000000"));
            holder.count.setText(String.valueOf(orderBookings));
            holder.titletv.setTextColor(Color.parseColor("#828284"));
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
        } else if (position == 2) {
            holder.thumbnail.setColorFilter(Color.parseColor("#fcbd32"));
            holder.count.setTextColor(Color.parseColor("#000000"));
            holder.count.setText(String.valueOf(dailyExpenses));
            holder.titletv.setTextColor(Color.parseColor("#828284"));
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
        } else if (position == 3){
            holder.thumbnail.setColorFilter(Color.parseColor("#a3769e"));
            holder.count.setTextColor(Color.parseColor("#000000"));
            holder.count.setText(String.valueOf(complaints));
            holder.titletv.setTextColor(Color.parseColor("#828284"));
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
        }else {
            holder.thumbnail.setColorFilter(Color.parseColor("#99ce6e"));
            holder.count.setTextColor(Color.parseColor("#000000"));
            holder.count.setText(String.valueOf(productQuery));
            holder.titletv.setTextColor(Color.parseColor("#828284"));
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
        }
    }
    @Override
    public int getItemCount() {
        return title.length;
    }
    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView titletv, count;
        public ImageView thumbnail;
        public CardView cardView;
        public MyViewHolder(View view) {
            super(view);
            count = (TextView) view.findViewById(R.id.category_count);
            titletv = (TextView) view.findViewById(R.id.category_title);
            thumbnail = (ImageView) view.findViewById(R.id.category_thumbnail);
            cardView = (CardView) view.findViewById(R.id.cardview);
        }
    }
}
