package com.scube.msl.activities;

import android.app.ProgressDialog;
import android.content.Context;
import androidx.databinding.DataBindingUtil;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;


import com.scube.msl.R;
import com.scube.msl.adapter.MessageListingAdapter;
import com.scube.msl.databinding.ActivityMessageListBinding;
import com.scube.msl.pojos.Notifications;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.DatabaseHandler;

import java.util.ArrayList;


/**
 * Message Listing Activity for viewing Notifications
 */

public class MessageListingActivity extends AppCompatActivity {
    private ActivityMessageListBinding binding;
    private static RecyclerView recyclerView;
    private ProgressDialog progressDialog;
    private static MessageListingAdapter adapter;
    private static Context mContext;
    static ArrayList<Notifications> notificationsArrayList = new ArrayList<>();
    static DatabaseHandler handler;
    LoginSessionManager loginSessionManager;
    private static String id;
    @Override
    protected void onResume() {
        super.onResume();
//        update();
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = this;
        binding = DataBindingUtil.setContentView(this, R.layout.activity_message_list);
        handler = new DatabaseHandler(MessageListingActivity.this);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("All Notifications");
        progressDialog = new ProgressDialog(mContext);
        id = getIntent().getStringExtra("id");
        initializeViews();
    }
    private void initializeViews() {
        loginSessionManager = new LoginSessionManager(mContext);
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        recyclerView.setAdapter(adapter);
    }

    /**
     * Updating UI views
     */
    public static void update() {
        handler = new DatabaseHandler(mContext);
        recyclerView.setLayoutManager(new LinearLayoutManager(mContext));
        adapter = new MessageListingAdapter(mContext, notificationsArrayList);
        recyclerView.setAdapter(adapter);
    }
}
