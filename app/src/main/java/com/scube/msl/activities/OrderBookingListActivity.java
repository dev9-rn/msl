package com.scube.msl.activities;

import android.app.Activity;
import android.os.Bundle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.recyclerview.widget.RecyclerView;

import com.scube.msl.R;
import com.scube.msl.pojos.DailyExpense;
import com.scube.msl.utils.NetworkHelper;
import com.scube.msl.utils.ProgressDialogManager;

import java.util.ArrayList;

public class OrderBookingListActivity extends Activity {

    RecyclerView recyclerView;
    RecyclerView.ItemDecoration itemDecoration;
    FloatingActionButton fab;
    ArrayList<DailyExpense> dailyExpensesList = new ArrayList();
    private NetworkHelper networkHelper;
    ProgressDialogManager dialogManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activityorderboking_list);
    }
}
