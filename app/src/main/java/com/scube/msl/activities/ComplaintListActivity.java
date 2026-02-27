package com.scube.msl.activities;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import androidx.databinding.DataBindingUtil;
import android.graphics.Color;
import android.os.Bundle;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import com.google.android.material.snackbar.Snackbar;
import androidx.core.view.MenuItemCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.widget.SearchView;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;

import com.scube.msl.OnFetchAllComplaintsListener;
import com.scube.msl.R;
import com.scube.msl.adapter.ComplaintsListAdapter;
import com.scube.msl.databinding.ActivityComplaintListBinding;
import com.scube.msl.network.Connector;
import com.scube.msl.pojos.Complaint;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.NetworkHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

/**
 * Complaint List Activity for showing all Complaints
 */

public class ComplaintListActivity extends AppCompatActivity implements SearchView.OnQueryTextListener {
    private ActivityComplaintListBinding binding;
    private SimpleDateFormat iso8601Format;
    private ComplaintsListAdapter adapter;
    private Context mContext;
    private NetworkHelper networkHelper;
    private ArrayList<Complaint> complaints = new ArrayList<>();
    private LoginSessionManager loginSessionManager;
    private ArrayList<Complaint> filteredArrayList = new ArrayList<>();
    private ProgressDialog progressDialog;
    private CoordinatorLayout coordinatorLayout;
    private OnFetchAllComplaintsListener listener = new OnFetchAllComplaintsListener() {
        @Override
        public void onAllComplaintsFetched() {
            progressDialog.hide();
            fetchAllComplaintsFromLocalDB();
            adapter.notifyDataSetChanged();
        }

        @Override
        public void onAllQueriesFetched() {
        }

        @Override
        public void onAllNotificationsFetched() {
        }

        @Override
        public void onFailure() {
            progressDialog.hide();
            fetchAllComplaintsFromLocalDB();
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        fetchAllComplaintsFromCloud();
    }

    /**
     *  Retrieving Complaints From Local Database
     */

    private void fetchAllComplaintsFromLocalDB() {
        DatabaseHandler handler = new DatabaseHandler(mContext);
        complaints.clear();
        complaints.addAll(handler.getAllComplaints());
        filteredArrayList.clear();
        filteredArrayList.addAll(handler.getAllComplaints());
        adapter.notifyDataSetChanged();
        if (filteredArrayList == null || filteredArrayList.size() == 0) {
            binding.syncComplaintsButton.setVisibility(View.VISIBLE);
            binding.noComplaintsText.setVisibility(View.VISIBLE);
        } else {
            binding.syncComplaintsButton.setVisibility(View.GONE);
            binding.noComplaintsText.setVisibility(View.GONE);
        }
    }

    /**
     * Initialize views
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = this;
        binding = DataBindingUtil.setContentView(this, R.layout.activity_complaint_list);
        binding.toolbar.setTitle(R.string.all_complaints);
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        iso8601Format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        networkHelper = new NetworkHelper(mContext);
        loginSessionManager = new LoginSessionManager(mContext);
        progressDialog = new ProgressDialog(mContext);
        initializeViews();
        binding.syncComplaintsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (networkHelper.isConnected()) {
                    fetchAllComplaintsFromCloud();
                } else {
                    Snackbar snackbar = Snackbar
                            .make(coordinatorLayout, "No internet connection!", Snackbar.LENGTH_LONG)
                            .setAction("RETRY", new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                }
                            });
                    snackbar.setActionTextColor(Color.RED);
                    snackbar.show();
                }
            }
        });
    }

    /**
     * Retrieving Complaints From Server
     */
    public void fetchAllComplaintsFromCloud() {
        progressDialog.setMessage(getString(R.string.fetch_complaints_progress));
        progressDialog.show();
        new Connector(mContext).getAllComplaintsFromCloud(loginSessionManager.getUserId(), listener);
    }

    private void initializeViews() {
        coordinatorLayout = (CoordinatorLayout) findViewById(R.id
                .ComplaintsCoordinatorLayout);
        //binding.complaintsRecyclerView.setNestedScrollingEnabled(false);
        binding.complaintsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ComplaintsListAdapter(mContext, filteredArrayList);
        binding.complaintsRecyclerView.setAdapter(adapter);
        binding.toolbar.setTitle(R.string.all_complaints);
//        binding.toolbar.setTitle(R.string.all_collection);
        setSupportActionBar(binding.toolbar);
        binding.fabComplaints.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (networkHelper.isConnected()) {
                    startActivity(new Intent(mContext, RegisterNewComplaintActivity.class));
                } else {
                    Snackbar snackbar = Snackbar
                            .make(coordinatorLayout, "No internet connection!", Snackbar.LENGTH_LONG)
                            .setAction("RETRY", new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                }
                            });
                    snackbar.setActionTextColor(Color.RED);
                    snackbar.show();
                }
            }
        });
        if (filteredArrayList == null || filteredArrayList.size() == 0) {
            binding.syncComplaintsButton.setVisibility(View.VISIBLE);
            binding.noComplaintsText.setVisibility(View.VISIBLE);
            binding.syncComplaintsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    fetchAllComplaintsFromCloud();
                }
            });
        }
    }
    /**
     * For Search Complaints
     * @param menu Interface for managing the items in a menu.
     * @return
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_complaints, menu);
        final MenuItem item = menu.findItem(R.id.action_search_complaints);
        final SearchView searchView = (SearchView) MenuItemCompat.getActionView(item);
        searchView.setOnQueryTextListener(this);
        EditText edit = (EditText) searchView.findViewById(R.id.search_src_text);
        edit.setHint("Search...");
        edit.setHintTextColor(Color.parseColor("#FFFFFF"));
        MenuItemCompat.setOnActionExpandListener(item, new MenuItemCompat.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_refresh_complaints) {
            if (networkHelper.isConnected()) {
                fetchAllComplaintsFromCloud();
            } else {
                Snackbar snackbar = Snackbar
                        .make(coordinatorLayout, "No internet connection!", Snackbar.LENGTH_LONG)
                        .setAction("RETRY", new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                            }
                        });
                snackbar.setActionTextColor(Color.RED);
                snackbar.show();
            }
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        filteredArrayList.clear();
        filteredArrayList.addAll(filter(complaints, newText));
        //complaints.addAll(filteredArrayList);
        adapter.notifyDataSetChanged();
        return true;
    }

    /**
     * Comaring Search Values And Providing Results According to that
     * @param arrayList of complaints
     * @param newText searching text
     * @return
     */
    private ArrayList<Complaint> filter(ArrayList<Complaint> arrayList, String newText) {
        newText = newText.toLowerCase();
        final ArrayList<Complaint> filteredList = new ArrayList<>();
        for (Complaint complaints : arrayList) {
            final String text = complaints.getCustName().toLowerCase();
            final String date = iso8601Format.format(complaints.getDateCreated());
            if (text.contains(newText) || date.contains(newText))
                filteredList.add(complaints);
        }
        return filteredList;
    }
}
