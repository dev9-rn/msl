package com.scube.msl.adapter;

import android.content.Context;
import android.graphics.Color;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.pojos.Notifications;
import com.scube.msl.utils.DatabaseHandler;

import java.util.ArrayList;
/**
 * Message Listing Adapter For Displaying List of Messages
 */
public class MessageListingAdapter extends RecyclerView.Adapter<MessageListingAdapter.MyViewHolder> {
    ArrayList<Notifications> messages = new ArrayList<>();
    Context context;
    private LayoutInflater inflater;
    View itemView;
    private String isRead;
    private String activity;
    DatabaseHandler handler;
    public MessageListingAdapter(Context mContext, ArrayList<Notifications> messages) {
        inflater = LayoutInflater.from(mContext);
        this.messages = messages;
        this.context = mContext;
    }
    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.message_row_item, parent, false);
        return new MyViewHolder(itemView);
    }
    /**
     * fetching data from messages arraylist n set views
     * @param holder store data that makes binding view contents easier
     * @param position of items from messages ArrayList
     */
    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int position) {
        handler = new DatabaseHandler(context);
        holder.tvMessageNo.setText(messages.get(position).getTitle());
        holder.tvStatus.setText(messages.get(position).getMessage());
        holder.tvCategory.setText(messages.get(position).getTimestamp());
        isRead = messages.get(position).isRead();
        if (isRead.equalsIgnoreCase("Read")) {
            holder.cardView.setCardBackgroundColor(Color.rgb(255, 255, 255));
        } else if (isRead.equalsIgnoreCase("UnRead")) {
            holder.cardView.setCardBackgroundColor(Color.rgb(197, 224, 242));
        }
        holder.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isRead = messages.get(position).isRead();
                try {
                    if (isRead.equalsIgnoreCase("UnRead")) {
                        handler.updateIsRead(messages.get(position).getId(), "Read");
                        holder.cardView.setCardBackgroundColor(Color.rgb(197, 224, 242));
                        Log.e("ReadWriteClick", "Unread block");
                        notifyDataSetChanged();
//                        MessageListingActivity.update();
                    } else {
//                        handler.updateIsRead(messages.get(position).getId(), "Read");
                        holder.cardView.setCardBackgroundColor(Color.rgb(255, 255, 255));
//                        notifyDataSetChanged();
//                        MessageListingActivity.update();
                        Log.e("ReadWriteClick", "Read block");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
    @Override
    public int getItemCount() {
        return messages.size();
    }
    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView tvMessageNo, tvStatus, tvCategory, tvDate;
        public CardView cardView;
        public MyViewHolder(View view) {
            super(view);
            tvMessageNo = (TextView) view.findViewById(R.id.message_no);
            tvStatus = (TextView) view.findViewById(R.id.status);
            tvCategory = (TextView) view.findViewById(R.id.category);
            tvDate = (TextView) view.findViewById(R.id.date);
            cardView = (CardView) view.findViewById(R.id.card_view);
        }
    }
}