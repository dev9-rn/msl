package com.scube.msl.adapter;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.View;

import com.scube.msl.R;
import com.scube.msl.activities.OutdoorEntryDisplayActivity;
import com.scube.msl.layout.HeaderViewHolder;
import com.scube.msl.layout.ItemViewHolder;
import com.scube.msl.pojos.OutdoorEntry;

import java.util.List;

import io.github.luizgrp.sectionedrecyclerviewadapter.StatelessSection;

public class HeaderRecyclerViewSection extends StatelessSection {
    private static final String TAG = HeaderRecyclerViewSection.class.getSimpleName();
    private String title;
    private List<OutdoorEntry> list;
    Context context;

    public HeaderRecyclerViewSection(String title, List<OutdoorEntry> list, Context context) {
        super(R.layout.header_layout, R.layout.item_layout);
        this.title = title;
        this.list = list;
        this.context = context;
    }

    @Override
    public int getContentItemsTotal() {
        return list.size();
    }

    @Override
    public RecyclerView.ViewHolder getItemViewHolder(View view) {
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindItemViewHolder(RecyclerView.ViewHolder holder, final int position) {
        ItemViewHolder iHolder = (ItemViewHolder) holder;
        //iHolder.itemContent.setText(list.get(position).getDesignation());
        String input = list.get(position).getCustomerCompanyName();
        Log.e("Input",input);
        String output = "Null";
        try {
            output =  input.substring(0, 1).toUpperCase() + input.substring(1);
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("Output",output);
        }
        iHolder.tvEntryId.setText(list.get(position).getEntryId());
        iHolder.tvCompanyName.setText(output);
        //iHolder.tvDate.setText(list.get(position).getDate());
        iHolder.salesCallStatus.setText(list.get(position).getEntryStatus());
        iHolder.parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                OutdoorEntry entry = list.get(position);
                Bundle bundle = new Bundle();
                bundle.putString("entry_id", entry.getEntryId());
                bundle.putString("company_name", entry.getCustomerCompanyName());
                bundle.putString("location", entry.getLocation());
                bundle.putString("contact_person", entry.getContactPerson());
                bundle.putString("cp_email", entry.getEmailId());
                bundle.putString("designation", entry.getDesignation());
                bundle.putString("cp_number", entry.getContactNumber());
                bundle.putString("product_recommended", entry.getProduct());
                bundle.putString("expected_volume", entry.getVolume());
                bundle.putString("potential_volume", entry.getPotentialVolume());
                bundle.putString("mom", entry.getMom());
                bundle.putString("date", entry.getDate());
                bundle.putString("category", entry.getQuantityCategory());
                bundle.putString("type_of_business", entry.getTypeOfBusiness());
                bundle.putString("entry_status", entry.getEntryStatus());
                bundle.putString("payment_category", entry.getPaymentCategory());
                bundle.putString("file_path", entry.getFilePath());
                //bundle.putString("file_path","http://devharshinfotech.in:8081/All_SSApp/SSApp4/IMG_COMPRESSED_20170227_124632.jpg");
                context.startActivity(new Intent(context, OutdoorEntryDisplayActivity.class).putExtras(bundle));
            }
        });
       /* iHolder.child.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.e("Click", output);
            }
        });*/
    }

    @Override
    public RecyclerView.ViewHolder getHeaderViewHolder(View view) {
        return new HeaderViewHolder(view);
    }

    @Override
    public void onBindHeaderViewHolder(RecyclerView.ViewHolder holder) {
        HeaderViewHolder hHolder = (HeaderViewHolder) holder;
        hHolder.headerTitle.setText(title);
    }
}