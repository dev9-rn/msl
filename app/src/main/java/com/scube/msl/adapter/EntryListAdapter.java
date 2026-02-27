package com.scube.msl.adapter;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.pojos.OutdoorEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Entry List Adapter for displaying Outdoor Entry
 */
public class EntryListAdapter extends RecyclerView.Adapter<EntryListAdapter.MyViewHolder> {
    public List<OutdoorEntry> entryList;
    ArrayList<OutdoorEntry> outdoorEntries = new ArrayList<>();
    Context context;
    String searchString = "";
    private LayoutInflater inflater;

    public EntryListAdapter(Context context) {
        this.context = context;
        inflater = LayoutInflater.from(context);
    }

    public void setOutdoorEntries(ArrayList<OutdoorEntry> outdoorEntries) {
        this.outdoorEntries = outdoorEntries;
        notifyItemRangeChanged(0, outdoorEntries.size());
    }

    public void setEntryFilter(ArrayList<OutdoorEntry> outdoorEntries) {
        this.outdoorEntries = new ArrayList<>();
        this.outdoorEntries.addAll(outdoorEntries);
        notifyDataSetChanged();
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.entry_list_item, parent, false);
        MyViewHolder holder = new MyViewHolder(view);
        return holder;
    }
    /**
     * fetching data from outdoorEntries arraylist n set views
     * @param holder store data that makes binding view contents easier
     * @param position of items from outdoorEntries ArrayList
     */
    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        holder.tvEntryId.setText(outdoorEntries.get(position).getEntryId());
        holder.tvCompanyName.setText(outdoorEntries.get(position).getCustomerCompanyName());
        holder.tvDate.setText(outdoorEntries.get(position).getDate());
        holder.salesCallStatus.setText(outdoorEntries.get(position).getEntryStatus());
    }

    @Override
    public int getItemCount() {
        return outdoorEntries.size();
    }

    public void setFilter(List<OutdoorEntry> countryModels) {
        outdoorEntries = new ArrayList<>();
        outdoorEntries.addAll(countryModels);
        notifyDataSetChanged();
    }

    public ArrayList<OutdoorEntry> filter(ArrayList<OutdoorEntry> outdoorEntries, String newText) {
        newText = newText.toLowerCase();
        final ArrayList<OutdoorEntry> filteredEntries = new ArrayList<>();
        for (OutdoorEntry entry : outdoorEntries) {
            final String text = entry.getCustomerCompanyName().toLowerCase();
            final String date = entry.getDate();
            if (text.contains(newText)) {
                filteredEntries.add(entry);
            } else if (date.contains(newText))
                filteredEntries.add(entry);
        }
        return filteredEntries;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvCompanyName, tvDate, tvEntryId, salesCallStatus;

        public MyViewHolder(View itemView) {
            super(itemView);
            tvCompanyName = (TextView) itemView.findViewById(R.id.tvListCompanyName);
            tvDate = (TextView) itemView.findViewById(R.id.tvListDate);
            tvEntryId = (TextView) itemView.findViewById(R.id.tvEntryId);
            salesCallStatus = (TextView) itemView.findViewById(R.id.salesCallStatus);
        }
    }
}
