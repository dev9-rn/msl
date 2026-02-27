package com.scube.msl.layout;

import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.scube.msl.R;

public class ItemViewHolder extends RecyclerView.ViewHolder{
    public TextView itemContent,tvCompanyName, tvDate, tvEntryId, salesCallStatus;
    public RelativeLayout parent,child;
    public ItemViewHolder(View itemView) {
        super(itemView);
        tvCompanyName = (TextView) itemView.findViewById(R.id.tvListCompanyName);
        //tvDate = (TextView) itemView.findViewById(R.id.tvListDate);
        tvEntryId = (TextView) itemView.findViewById(R.id.tvEntryId);
        salesCallStatus = (TextView) itemView.findViewById(R.id.salesCallStatus);
        parent = itemView.findViewById(R.id.parent);
    }
}