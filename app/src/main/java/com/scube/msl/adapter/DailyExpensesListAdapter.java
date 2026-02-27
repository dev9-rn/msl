package com.scube.msl.adapter;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.pojos.DailyExpense;

import java.util.ArrayList;
import java.util.List;

/**
 * Daily Expenses List Adapter for Daily Expenses list
 */
public class DailyExpensesListAdapter extends RecyclerView.Adapter<DailyExpensesListAdapter.MyViewHolder> {
    ArrayList<DailyExpense> dailyExpenseArrayList = new ArrayList<>();
    Context context;
    private LayoutInflater inflater;

    public DailyExpensesListAdapter(Context context) {
        this.context = context;
        inflater = LayoutInflater.from(context);
    }

    public void setDailyExpenses(ArrayList<DailyExpense> dailyExpenseArrayList) {
        this.dailyExpenseArrayList = dailyExpenseArrayList;
        notifyItemRangeChanged(0, dailyExpenseArrayList.size());
    }

    public void setEntryFilter(ArrayList<DailyExpense> entryFilter) {
        this.dailyExpenseArrayList = new ArrayList<>();
        this.dailyExpenseArrayList.addAll(entryFilter);
        notifyDataSetChanged();
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.daily_expenses_list_item, parent, false);
        MyViewHolder holder = new MyViewHolder(view);
        return holder;
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        holder.tvDate.setText(dailyExpenseArrayList.get(position).getDate());
        holder.tvTotal.setText("Total Rs." + dailyExpenseArrayList.get(position).getTotal());
        holder.tvLocation.setText(dailyExpenseArrayList.get(position).getVisitedLocation());
        holder.tvSerialNo.setText(dailyExpenseArrayList.get(position).getSerailNumber());
    }

    @Override
    public int getItemCount() {
        return dailyExpenseArrayList.size();
    }

    public void setFilter(List<DailyExpense> dailyExpenses) {
        dailyExpenseArrayList = new ArrayList<>();
        dailyExpenseArrayList.addAll(dailyExpenses);
        notifyDataSetChanged();
    }

    public ArrayList<DailyExpense> filter(ArrayList<DailyExpense> expenses, String newText) {
        newText = newText.toLowerCase();
        final ArrayList<DailyExpense> filteredEntries = new ArrayList<>();
        for (DailyExpense dailyExpense : expenses) {
            final String text = dailyExpense.getUserName().toLowerCase();
            final String date = dailyExpense.getDate();
            if (text.contains(newText)) {
                filteredEntries.add(dailyExpense);
            } else if (date.contains(newText))
                filteredEntries.add(dailyExpense);
        }
        return filteredEntries;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvSerialNo, tvLocation, tvTotal;

        public MyViewHolder(View itemView) {
            super(itemView);
            tvDate = (TextView) itemView.findViewById(R.id.tvVisitDate);
            tvSerialNo = (TextView) itemView.findViewById(R.id.tvUserId);
            tvLocation = (TextView) itemView.findViewById(R.id.tvVisitedLocation);
            tvTotal = (TextView) itemView.findViewById(R.id.tvTotalExpense);
        }
    }
}
