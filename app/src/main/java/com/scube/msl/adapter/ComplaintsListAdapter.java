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
import com.scube.msl.activities.ViewComplaintActivity;
import com.scube.msl.pojos.Complaint;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

/**
 * ComplaintListAdapter for complaint list
 */

public class ComplaintsListAdapter extends RecyclerView.Adapter<ComplaintsListAdapter.MyViewHolder> {
    private final SimpleDateFormat iso8601Format;
    private Context mContext;
    private ArrayList<Complaint> complaints;

    public ComplaintsListAdapter(Context context, ArrayList<Complaint> complaints) {
        this.mContext = context;
        this.complaints = complaints;
        iso8601Format = new SimpleDateFormat("dd-MMM-yyyy");
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.complaints_list_item, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        holder.customerName.setText(complaints.get(position).getCustName());
        holder.complaintId.setText(complaints.get(position).getComplaintId());
        if (complaints.get(position).getComplaintNature() != null && !complaints.get(position).getComplaintNature().equals("")) {
            //holder.complaintNature.setText(complaints.get(position).getComplaintNature());
            holder.complaintNature.setText("Complaint nature : " + complaints.get(position).getComplaintNature());
        } else {
            holder.complaintNature.setText("Complaint nature : Not mentioned.");
        }
        if (complaints.get(position).getComplaintStatus() == 1) {
            holder.complaintStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.ic_done_black_24dp));
        } else {
            holder.complaintStatus.setImageDrawable(mContext.getResources().getDrawable(R.drawable.ic_error_outline_black_24dp));
        }
        holder.complaintDate.setText("Date created : " + iso8601Format.format(complaints.get(position).getDateCreated()));
        holder.bind(complaints.get(position).getComplaintId());
    }

    @Override
    public int getItemCount() {
        return complaints.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView customerName, complaintId, complaintNature, complaintDate;
        ImageView complaintStatus;
        View cardView;

        MyViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.view);
            customerName = (TextView) itemView.findViewById(R.id.customer_name);
            complaintId = (TextView) itemView.findViewById(R.id.complaint_id);
            complaintNature = (TextView) itemView.findViewById(R.id.complaint_nature);
            complaintDate = (TextView) itemView.findViewById(R.id.complaint_date);
            complaintStatus = (ImageView) itemView.findViewById(R.id.complaint_status);
        }

        public void bind(final String complaintId) {
            cardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(mContext, ViewComplaintActivity.class);
                    intent.putExtra("COMPLAINT_ID", complaintId);
                    mContext.startActivity(intent);
                }
            });
        }
    }
}
