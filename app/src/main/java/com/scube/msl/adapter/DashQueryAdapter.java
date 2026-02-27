package com.scube.msl.adapter;
import android.content.Context;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.pojos.ProductQuery;
import com.scube.msl.utils.DatabaseHandler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

/**
 * Dashboard Query Adapter for displaying last entered Query
 */
public class DashQueryAdapter extends RecyclerView.Adapter<DashQueryAdapter.MyViewHolder> {
    String[] company_name = {"SCUBE"};
    Context context;
    ArrayList<ProductQuery> productQueries;
    private LayoutInflater inflater;
    private SimpleDateFormat iso8601Format;

    public DashQueryAdapter(Context mContext) {
        inflater = LayoutInflater.from(mContext);
        this.context = mContext;
    }
    @Override
    public DashQueryAdapter.MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.dashboard_recent_entries_row, parent, false);
        return new DashQueryAdapter.MyViewHolder(itemView);
    }
    /**
     * fetching data from getRecentQuery method n set views
     * @param holder store data that makes binding view contents easier
     * @param position of items from productQueries ArrayList
     */
    @Override
    public void onBindViewHolder(DashQueryAdapter.MyViewHolder holder, int position) {
        DatabaseHandler handler = new DatabaseHandler(context);
        productQueries = handler.getRecentQuery();
        iso8601Format = new SimpleDateFormat("yyyy-MM-dd");
        try {
            if (productQueries.size() <= 0) {
                holder.moduleTitle.setText("No Product Query");
            } else {
                holder.moduleTitle.setText("Recent Product Query");
                holder.tvLocation.setText(productQueries.get(position).getCustomerName());
                holder.tvAmount.setText(productQueries.get(position).getQueryId());
                holder.tvDate.setText(iso8601Format.format(productQueries.get(position).getDateCreated()));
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