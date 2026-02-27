package com.scube.msl.adapter;
import android.content.Context;
import android.content.Intent;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.activities.ViewQueryActivity;
import com.scube.msl.pojos.ProductQuery;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

/**
 * Query List Adapter for showing list of queries
 */
public class QueryListAdapter extends RecyclerView.Adapter<QueryListAdapter.MyViewHolder> {
    private final SimpleDateFormat iso8601Format;
    private Context mContext;
    private ArrayList<ProductQuery> queryArrayList;
    public QueryListAdapter(Context mContext, ArrayList<ProductQuery> filteredArrayList) {
        this.mContext = mContext;
        this.queryArrayList = filteredArrayList;
        iso8601Format = new SimpleDateFormat("dd-MMM-yyyy");
    }
    @Override
    public QueryListAdapter.MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.query_list_item, parent, false);
        return new MyViewHolder(view);
    }

    /**
     * fetching data from queryArrayList n set views
     * @param holder store data that makes binding view contents easier
     * @param position of items from queryArrayList
     */
    @Override
    public void onBindViewHolder(QueryListAdapter.MyViewHolder holder, int position) {
        holder.customerName.setText(queryArrayList.get(position).getCustomerName());
        holder.complaintId.setText(queryArrayList.get(position).getQueryId());

        if (queryArrayList.get(position).getQueryStatus() == 1) {
            holder.complaintStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.ic_done_black_24dp));
        } else {
            holder.complaintStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.ic_error_outline_black_24dp));
        }
        holder.complaintDate.setText("Date created : " + iso8601Format.format(queryArrayList.get(position).getDateCreated()));
        holder.bind(queryArrayList.get(position).getQueryId());
    }
    @Override
    public int getItemCount() {
        return queryArrayList.size();
    }
    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView customerName, complaintId, complaintNature, complaintDate;
        ImageView complaintStatus;
        View mView;
        public MyViewHolder(View view) {
            super(view);
            mView = itemView.findViewById(R.id.view);
            customerName = (TextView) itemView.findViewById(R.id.customer_name);
            complaintId = (TextView) itemView.findViewById(R.id.complaint_id);
            complaintNature = (TextView) itemView.findViewById(R.id.complaint_nature);
            complaintDate = (TextView) itemView.findViewById(R.id.complaint_date);
            complaintStatus = (ImageView) itemView.findViewById(R.id.complaint_status);
            complaintNature.setVisibility(View.GONE);
        }
        public void bind(final String queryId) {
            mView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(mContext, ViewQueryActivity.class);
                    intent.putExtra("query_id", queryId);
//                    intent.putExtra("customer_name",)
                    mContext.startActivity(intent);
                }
            });
        }
    }
}
