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
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;

import com.scube.msl.OnFetchAllComplaintsListener;
import com.scube.msl.R;
import com.scube.msl.adapter.QueryListAdapter;
import com.scube.msl.databinding.ActivityMyQueryListBinding;
import com.scube.msl.network.Connector;
import com.scube.msl.pojos.ProductQuery;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.NetworkHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class QueryListActivity extends AppCompatActivity implements SearchView.OnQueryTextListener {
    private ActivityMyQueryListBinding binding;
    private Context mContext;
    private NetworkHelper networkHelper;
    private ArrayList<ProductQuery> productQueryArrayList = new ArrayList<>();
    private LoginSessionManager loginSessionManager;
    private ArrayList<ProductQuery> filteredArrayList = new ArrayList<>();
    private ProgressDialog progressDialog;
    private SimpleDateFormat iso8601Format;
    private RecyclerView.Adapter queryAdapter;
    private CoordinatorLayout coordinatorLayout;
    private OnFetchAllComplaintsListener listener = new OnFetchAllComplaintsListener() {
        @Override
        public void onAllComplaintsFetched() {
        }
        @Override
        public void onAllQueriesFetched() {
            progressDialog.hide();
            fetchAllQueriesFromLocalDB();
            queryAdapter.notifyDataSetChanged();
        }
        @Override
        public void onAllNotificationsFetched() {
        }
        @Override
        public void onFailure() {
            progressDialog.hide();
            fetchAllQueriesFromLocalDB();
        }
    };

    /**
     * getting product query details from local DB
     */
    @Override
    protected void onResume() {
        super.onResume();
        fetchAllQueriesFromCloud();
    }

    /**
     * database method for retriving all queries details
     */
    private void fetchAllQueriesFromLocalDB() {
        DatabaseHandler handler = new DatabaseHandler(mContext);
        productQueryArrayList.clear();
        productQueryArrayList.addAll(handler.getAllQueries());
        filteredArrayList.clear();
        filteredArrayList.addAll(handler.getAllQueries());
        queryAdapter.notifyDataSetChanged();
        if (filteredArrayList == null || filteredArrayList.size() == 0) {
            binding.syncQueriesButton.setVisibility(View.VISIBLE);
            binding.noQueriesText.setVisibility(View.VISIBLE);
        } else {
            binding.syncQueriesButton.setVisibility(View.GONE);
            binding.noQueriesText.setVisibility(View.GONE);
        }
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = this;
        binding = DataBindingUtil.setContentView(this, R.layout.activity_my_query_list);
        binding.toolbar.setTitle(R.string.all_queries);
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        iso8601Format = new SimpleDateFormat("yyyy-MM-dd");
        networkHelper = new NetworkHelper(mContext);
        loginSessionManager = new LoginSessionManager(mContext);
        progressDialog = new ProgressDialog(mContext);
        initializeViews();
        binding.syncQueriesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (networkHelper.isConnected()) {
                    fetchAllQueriesFromCloud();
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

    private void initializeViews() {
        coordinatorLayout = (CoordinatorLayout) findViewById(R.id
                .query_main_layout);
        binding.queryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        queryAdapter = new QueryListAdapter(mContext, filteredArrayList);
        binding.queryRecyclerView.setAdapter(queryAdapter);
        binding.fabQueries.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (networkHelper.isConnected()) {
                    Intent intent = new Intent(mContext, RegisterNewQueryActivity.class);
                    startActivity(intent);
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
            binding.syncQueriesButton.setVisibility(View.VISIBLE);
            binding.noQueriesText.setVisibility(View.VISIBLE);
            binding.syncQueriesButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (networkHelper.isConnected()) {
                        fetchAllQueriesFromCloud();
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
    }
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
                fetchAllQueriesFromCloud();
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
            switch (item.getItemId()) {
                case android.R.id.home:
                    onBackPressed();
                    return true;
            }
        }
        return super.onOptionsItemSelected(item);
    }
    /**
     * Updating query List
     */
    private void fetchAllQueriesFromCloud() {
        progressDialog.setMessage(getString(R.string.fetch_queries_progress));
        progressDialog.show();
        new Connector(mContext).getAllQueriesFromCloud(loginSessionManager.getUserId(), listener);
    }
    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }
    @Override
    public boolean onQueryTextChange(String newText) {
        filteredArrayList.clear();
        filteredArrayList.addAll(filter(productQueryArrayList, newText));
        //complaints.addAll(filteredArrayList);
        queryAdapter.notifyDataSetChanged();
        return true;
    }
    private ArrayList<ProductQuery> filter(ArrayList<ProductQuery> arrayList, String newText) {
        newText = newText.toLowerCase();
        final ArrayList<ProductQuery> filteredList = new ArrayList<>();
        for (ProductQuery productQuery : arrayList) {
            final String text = productQuery.getCustomerName().toLowerCase();
            final String date = iso8601Format.format(productQuery.getDateCreated());
            if (text.contains(newText) || date.contains(newText))
                filteredList.add(productQuery);
        }
        return filteredList;
    }
}
