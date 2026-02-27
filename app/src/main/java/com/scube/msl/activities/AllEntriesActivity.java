package com.scube.msl.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.StrictMode;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.scube.msl.R;
import com.scube.msl.adapter.EntryListAdapter;
import com.scube.msl.adapter.HeaderRecyclerViewSection;
import com.scube.msl.pojos.OutdoorEntry;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.NetworkHelper;

import java.util.ArrayList;

import io.github.luizgrp.sectionedrecyclerviewadapter.SectionedRecyclerViewAdapter;

/**
 * Class Displays All Outdoor entries list
 */
//Updated by Pallavi By 14th of may 10.30
public class AllEntriesActivity extends AppCompatActivity {
    private static final String TAG = MainActivity.class.getSimpleName();
    ArrayList<String> arrayList = new ArrayList<>();
    ArrayList<OutdoorEntry> outdoorEntryList = new ArrayList<>();
    DatabaseHandler handler;
    EntryListAdapter adapter;
    RecyclerView recyclerView;
    private RecyclerView sectionHeader;
    private SectionedRecyclerViewAdapter sectionAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_entries);
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        FloatingActionButton fab = (FloatingActionButton) findViewById(R.id.fab);
        final NetworkHelper networkHelper = new NetworkHelper(this);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (networkHelper.isConnected()) {
                    startActivity(new Intent(AllEntriesActivity.this, OutdoorEntryActivity.class));
                } else {
                    Toast.makeText(AllEntriesActivity.this, R.string.no_network_error, Toast.LENGTH_SHORT).show();
                }
            }
        });
        handler = new DatabaseHandler(AllEntriesActivity.this);
        arrayList = handler.getAllOutdoorEntriesDates();
        Log.e("Size", Integer.toString(arrayList.size()));
        outdoorEntryList = handler.getAllOutdoorEntries();
        sectionAdapter = new SectionedRecyclerViewAdapter();
        sectionHeader = (RecyclerView) findViewById(R.id.add_header);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(AllEntriesActivity.this);
        sectionHeader.setLayoutManager(linearLayoutManager);
        sectionHeader.setHasFixedSize(true);
        for (int i = 0; i < arrayList.size(); i++) {
            String date = arrayList.get(i);
            HeaderRecyclerViewSection headerRecyclerViewSection = new HeaderRecyclerViewSection(date, getEntryData(date, outdoorEntryList), AllEntriesActivity.this);
            sectionAdapter.addSection(headerRecyclerViewSection);
        }
        sectionHeader.setAdapter(sectionAdapter);
    }

    /**
     * shows data as per provided date
     * @param date selected from calendar
     * @param outdoorEntry arraylist which returns selected date entry
     * @return
     */
    private ArrayList<OutdoorEntry> getEntryData(String date, ArrayList<OutdoorEntry> outdoorEntry) {
        ArrayList<OutdoorEntry> list = new ArrayList<>();
        for (int i = 0; i < outdoorEntry.size(); i++) {
            OutdoorEntry outdoorEntry1 = outdoorEntry.get(i);
            if (date.equals(outdoorEntry1.getDate())) {
                list.add(outdoorEntry1);
            }
        }
        return list;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
        }
        return true;
    }
}
