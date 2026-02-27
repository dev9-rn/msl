package com.scube.msl.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.core.view.MenuItemCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.adapter.QuotationListAdapter;
import com.scube.msl.fragment.ShowInfoDialog;
import com.scube.msl.network.Connector;
import com.scube.msl.pojos.ProductAttributes;
import com.scube.msl.utils.ConnectionDetector;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.DividerItemDecoration;
import com.scube.msl.utils.RecyclerViewItemClickListener;

import java.util.ArrayList;

public class QuotationListActivity extends AppCompatActivity implements SearchView.OnQueryTextListener {
    TextView tvNoQuotation;
    RecyclerView recyclerView;
    RecyclerView.ItemDecoration itemDecoration;
    FloatingActionButton fab;
    ArrayList<ProductAttributes> attributesArrayList;
    QuotationListAdapter adapter;
    Button btnSyncQuotations;

    @Override
    protected void onResume() {
        super.onResume();
        setViews();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quotation_list);
        initializeViews();
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(QuotationListActivity.this, QuotationActivity.class));
            }
        });
        recyclerView.addOnItemTouchListener(new RecyclerViewItemClickListener(QuotationListActivity.this,
                new RecyclerViewItemClickListener.OnItemClickListener() {
                    @Override
                    public void onItemClick(View view, int position) {
                        startActivity(new Intent(QuotationListActivity.this, ReadOnlyPdfActivity.class)
                                .putExtra("path", attributesArrayList.get(position).getFilePath()));
                    }
                }));
        btnSyncQuotations.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AsyncTask<Void, Void, Boolean>() {
                    @Override
                    protected void onPostExecute(Boolean aBoolean) {
                        super.onPostExecute(aBoolean);
                        sync(aBoolean);
                    }

                    @Override
                    protected Boolean doInBackground(Void... params) {
                        ConnectionDetector detector = new ConnectionDetector(QuotationListActivity.this);
                        return detector.startDetection();
                    }
                }.execute();
            }
        });
    }

    private void sync(boolean isInternetAvailable) {
        if (isInternetAvailable) {
            Connector connector = new Connector(QuotationListActivity.this);
            connector.syncQuotations();
            connector.setQuotationSyncFinishedListener(new Connector.QuotationSyncFinishedListener() {
                @Override
                public void onSuccess() {
                    setViews();
                }

                @Override
                public void onFailure() {
                    showInfoDialog("Error", "Some error occurred while synchronizing!");
                }
            });
        } else {
            showInfoDialog("Error", "Network not available!");
        }
    }

    private void showInfoDialog(String title, String message) {
        ShowInfoDialog infoDialog = new ShowInfoDialog();
        Bundle bundle = new Bundle();
        bundle.putString("title", title);
        bundle.putString("message", message);
        infoDialog.setArguments(bundle);
        infoDialog.show(getSupportFragmentManager(), "complaint");
    }

    private void setViews() {
        DatabaseHandler handler = new DatabaseHandler(QuotationListActivity.this);
        attributesArrayList = handler.getAllProductAttributes();
        if (attributesArrayList.size() > 0) {
            recyclerView.setVisibility(View.VISIBLE);
            tvNoQuotation.setVisibility(View.GONE);
            btnSyncQuotations.setVisibility(View.GONE);
            adapter.setAttributes(attributesArrayList);
        } else {
            recyclerView.setVisibility(View.GONE);
            tvNoQuotation.setVisibility(View.VISIBLE);
            btnSyncQuotations.setVisibility(View.VISIBLE);
        }
    }

    private void initializeViews() {
        tvNoQuotation = (TextView) findViewById(R.id.tvNoQuotation);
        recyclerView = (RecyclerView) findViewById(R.id.recyclerViewQuotation);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        itemDecoration = new DividerItemDecoration(QuotationListActivity.this, LinearLayoutManager.VERTICAL);
        fab = (FloatingActionButton) findViewById(R.id.fabQuotation);
        btnSyncQuotations = (Button) findViewById(R.id.btnSyncQuotations);
        adapter = new QuotationListAdapter(QuotationListActivity.this);
        recyclerView.setAdapter(adapter);
        recyclerView.addItemDecoration(itemDecoration);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar3);
        toolbar.setTitle(R.string.all_quotation);
        setSupportActionBar(toolbar);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_quotation, menu);
        final MenuItem item = menu.findItem(R.id.action_search);
        final SearchView searchView = (SearchView) MenuItemCompat.getActionView(item);
        searchView.setOnQueryTextListener(this);
        EditText edit = (EditText) searchView.findViewById(R.id.search_src_text);
        edit.setHint(R.string.search_quotation);
        edit.setHintTextColor(Color.parseColor("#FFFFFF"));
        MenuItemCompat.setOnActionExpandListener(item, new MenuItemCompat.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                adapter.setAttributesFilter(attributesArrayList);
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        final ArrayList<ProductAttributes> arrayList = filter(attributesArrayList, newText);
        adapter.setAttributesFilter(arrayList);
        return true;
    }

    private ArrayList<ProductAttributes> filter(ArrayList<ProductAttributes> arrayList, String newText) {
        newText = newText.toLowerCase();
        final ArrayList<ProductAttributes> filteredList = new ArrayList<>();
        for (ProductAttributes attributes : arrayList) {
            final String text = attributes.getReferenceNumber().toLowerCase();
            final String date = attributes.getDate();
            final String name = attributes.getToName().toLowerCase();
            if (text.contains(newText))
                filteredList.add(attributes);
            else if (date.contains(newText))
                filteredList.add(attributes);
            else if (name.contains(newText))
                filteredList.add(attributes);
        }
        return filteredList;
    }
}
