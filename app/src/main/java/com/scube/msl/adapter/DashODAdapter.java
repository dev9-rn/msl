package com.scube.msl.adapter;
import android.content.Context;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.pojos.OutdoorEntry;
import com.scube.msl.utils.DatabaseHandler;

import java.util.ArrayList;

/**
 * Dashboard Outdoor Entry Adapter for displaying last entered OutdoorEntry
 */
public class DashODAdapter extends RecyclerView.Adapter<DashODAdapter.MyViewHolder> {
    String[] company_name = {"SCUBE"};
    Context context;
    ArrayList<OutdoorEntry> outdoorEntries;
    private LayoutInflater inflater;
    public DashODAdapter(Context mContext) {
        inflater = LayoutInflater.from(mContext);
        this.context = mContext;
    }
    @Override
    public DashODAdapter.MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.dashboard_recent_entries_row, parent, false);
        return new DashODAdapter.MyViewHolder(itemView);
    }
    /**
     * fetching data from getRecentEntry method n set views
     * @param holder store data that makes binding view contents easier
     * @param position of items from outdoorEntries ArrayList
     */
    @Override
    public void onBindViewHolder(DashODAdapter.MyViewHolder holder, int position) {
        DatabaseHandler handler = new DatabaseHandler(context);
        outdoorEntries = handler.getRecentEntry();
        try {
            if (outdoorEntries.size() <= 0) {
                holder.moduleTitle.setText("No Outdoor Entry");
            } else {
                holder.moduleTitle.setText("Recent Outdoor Entry");
                holder.tvLocation.setText(outdoorEntries.get(position).getCustomerCompanyName());
                holder.tvAmount.setText(outdoorEntries.get(position).getEntryId());
                holder.tvDate.setText(outdoorEntries.get(position).getDate());
                holder.tvStatus.setText(outdoorEntries.get(position).getEntryStatus());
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
        public MyViewHolder(View view) {
            super(view);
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
