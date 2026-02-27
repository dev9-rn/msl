package com.scube.msl.adapter;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.pojos.ProductAttributes;

import java.util.ArrayList;

public class QuotationListAdapter extends RecyclerView.Adapter<QuotationListAdapter.MyViewHolder> {
    ArrayList<ProductAttributes> attributesArrayList = new ArrayList<>();
    Context context;
    private LayoutInflater inflater;

    public QuotationListAdapter(Context context) {
        this.context = context;
        inflater = LayoutInflater.from(context);
    }

    public void setAttributes(ArrayList<ProductAttributes> attributesArrayList) {
        this.attributesArrayList = attributesArrayList;
        notifyItemRangeChanged(0, attributesArrayList.size());
    }

    public void setAttributesFilter(ArrayList<ProductAttributes> attributesFilter) {
        this.attributesArrayList = new ArrayList<>();
        attributesArrayList.addAll(attributesFilter);
        notifyDataSetChanged();
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.quotation_list_item, parent, false);
        MyViewHolder holder = new MyViewHolder(view);
        return holder;
    }

    /**
     * fetching data from attributesArrayList n set views
     * @param holder  store data that makes binding view contents easier
     * @param position of items from attributesArrayList
     */
    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        holder.tvName.setText(attributesArrayList.get(position).getToName());
        holder.tvRef.setText(attributesArrayList.get(position).getReferenceNumber());
        holder.tvDate.setText(attributesArrayList.get(position).getDate());
    }

    @Override
    public int getItemCount() {
        return attributesArrayList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRef, tvDate;

        public MyViewHolder(View itemView) {
            super(itemView);
            tvName = (TextView) itemView.findViewById(R.id.tvListToName);
            tvRef = (TextView) itemView.findViewById(R.id.tvLisReference);
            tvDate = (TextView) itemView.findViewById(R.id.tvListDate);
        }
    }
}
