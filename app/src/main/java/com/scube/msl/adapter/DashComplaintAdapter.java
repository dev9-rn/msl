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
import com.scube.msl.utils.DatabaseHandler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

/**
 * Dashboard complaint adapter for displaying last entered complaint
 */
public class DashComplaintAdapter extends RecyclerView.Adapter<DashComplaintAdapter.MyViewHolder> {
    String[] company_name = {"SCUBE"};
    Context context;
    ArrayList<Complaint> complaints;
    private LayoutInflater inflater;
    private SimpleDateFormat iso8601Format;
    public DashComplaintAdapter(Context mContext) {
        inflater = LayoutInflater.from(mContext);
        this.context = mContext;
    }
    @Override
    public DashComplaintAdapter.MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.dashboard_recent_entries_row, parent, false);
        return new DashComplaintAdapter.MyViewHolder(itemView);
    }
    /**
     * fetching data from getRecentComplaint method n set views
     * @param holder store data that makes binding view contents easier
     * @param position of items from arraylist
     */
    @Override
    public void onBindViewHolder(DashComplaintAdapter.MyViewHolder holder, int position) {
        DatabaseHandler handler = new DatabaseHandler(context);
        complaints = handler.getRecentComplaint();
        iso8601Format = new SimpleDateFormat("yyyy-MM-dd");
        try {
            if (complaints.size() <= 0) {
                holder.moduleTitle.setText("No Complaint");
            } else {
                holder.moduleTitle.setText("Recent Complaint");
                holder.tvLocation.setText(complaints.get(position).getCustName());
                holder.tvAmount.setText(complaints.get(position).getComplaintNature());
                holder.tvDate.setText(iso8601Format.format(complaints.get(position).getDateCreated()));
                holder.tvStatus.setText(complaints.get(position).getComplaintId());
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