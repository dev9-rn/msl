package com.scube.msl.adapter;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.pojos.Email;

import java.util.ArrayList;

/**
 * OutboxAdapter for showing list of messgaes
 */
public class OutboxAdapter extends RecyclerView.Adapter<OutboxAdapter.MyViewHolder> {
    ArrayList<Email> emails = new ArrayList<>();
    Context context;
    private LayoutInflater inflater;

    public OutboxAdapter(Context context) {
        this.context = context;
        inflater = LayoutInflater.from(context);
    }

    public void setOutboxEmails(ArrayList<Email> emails) {
        this.emails = emails;
        notifyItemRangeChanged(0, emails.size());
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.outbox_item, parent, false);
        MyViewHolder holder = new MyViewHolder(view);
        return holder;
    }
    /**
     * fetching data from emails n set views
     * @param holder store data that makes binding view contents easier
     * @param position of items from emails ArrayList
     */
    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        holder.tvOutboxQuotationId.setText("" + emails.get(position).getQuotationId());
        holder.tvOutboxTo.setText(emails.get(position).getTo());
    }

    @Override
    public int getItemCount() {
        return emails.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvOutboxQuotationId, tvOutboxTo;

        public MyViewHolder(View itemView) {
            super(itemView);
            tvOutboxQuotationId = (TextView) itemView.findViewById(R.id.tvOutboxQuotationId);
            tvOutboxTo = (TextView) itemView.findViewById(R.id.tvOutboxTo);
        }
    }
}
