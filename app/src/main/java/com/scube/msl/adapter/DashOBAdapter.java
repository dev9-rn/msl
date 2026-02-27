package com.scube.msl.adapter;
import android.content.Context;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.pojos.Complaint;
import com.scube.msl.pojos.DailyExpense;
import com.scube.msl.pojos.OutdoorEntry;
import com.scube.msl.pojos.ProductAttributes;
import com.scube.msl.pojos.ProductQuery;
import com.scube.msl.utils.DatabaseHandler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

/**
 * Dashboard order booking adapter for displaying last entered OrderBooking
 */
public class DashOBAdapter extends RecyclerView.Adapter<DashOBAdapter.MyViewHolder> {
    String[] company_name = {"SCUBE"};
    Context context;
    ArrayList<OutdoorEntry> outdoorEntries;
    ArrayList<ProductAttributes> bookingEntities;
    ArrayList<DailyExpense> dailyExpenses;
    ArrayList<Complaint> complaints;
    ArrayList<ProductQuery> productQueries;
    private LayoutInflater inflater;
    private SimpleDateFormat iso8601Format;

    public DashOBAdapter(Context mContext) {
        inflater = LayoutInflater.from(mContext);
        this.context = mContext;
    }
    @Override
    public DashOBAdapter.MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.dashboard_recent_entries_row, parent, false);
        return new DashOBAdapter.MyViewHolder(itemView);
    }
    /**
     * fetching data from getRecentOrders method n set views
     * @param holder store data that makes binding view contents easier
     * @param position of items from orderbooking ArrayList
     */
    @Override
    public void onBindViewHolder(DashOBAdapter.MyViewHolder holder, int position) {
        iso8601Format = new SimpleDateFormat("yyyy-MM-dd");
        DatabaseHandler handler = new DatabaseHandler(context);
        bookingEntities = handler.getRecentOrders();
        try {
            if (bookingEntities.size() <= 0) {
                holder.moduleTitle.setText("No Order Booking");
            } else {
                holder.moduleTitle.setText("Recent Order Booking");
                holder.tvLocation.setText(bookingEntities.get(position).getReferenceNumber());
                holder.tvAmount.setText(bookingEntities.get(position).getToName());
                holder.tvDate.setText(String.valueOf(bookingEntities.get(position).getDate()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @Override
    public int getItemCount() {
        return company_name.length;
    }
    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView tvLocation, tvAmount, tvDate, tvStatus, tvNoEntries, moduleTitle;
        public CardView cardView;
        public View view;
        public MyViewHolder(View view) {
            super(view);
//            view = (View)view.findViewById(R.id.view);
            tvLocation = (TextView) view.findViewById(R.id.customer_comp_name);
            tvAmount = (TextView) view.findViewById(R.id.entry_number);
            tvDate = (TextView) view.findViewById(R.id.date);
            tvStatus = (TextView) view.findViewById(R.id.status);
            tvNoEntries = (TextView) view.findViewById(R.id.noEntries);
            cardView = (CardView) view.findViewById(R.id.card_view);
            moduleTitle = (TextView) view.findViewById(R.id.moduleTitle);
        }
    }
}