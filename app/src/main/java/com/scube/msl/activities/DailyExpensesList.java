package com.scube.msl.activities;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;

import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.R;
import com.scube.msl.adapter.DailyExpensesListAdapter;
import com.scube.msl.fragment.ShowInfoDialog;
import com.scube.msl.network.Connector;
import com.scube.msl.pojos.DailyExpense;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.ConnectionDetector;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.DividerItemDecoration;
import com.scube.msl.utils.NetworkHelper;
import com.scube.msl.utils.ProgressDialogManager;
import com.scube.msl.utils.RecyclerViewItemClickListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;

import cz.msebera.android.httpclient.Header;

/**
 * Created by Sc01 on 18-Sep-17.
 */
public class DailyExpensesList extends AppCompatActivity implements SearchView.OnQueryTextListener {
    TextView tvNoEntries;
    RecyclerView recyclerView;
    RecyclerView.ItemDecoration itemDecoration;
    DailyExpensesListAdapter adapter;
    FloatingActionButton fab;
    Button btnSyncEntries;
    ArrayList<DailyExpense> dailyExpensesList = new ArrayList();
    private NetworkHelper networkHelper;
    ProgressDialogManager dialogManager;
    @Override
    protected void onResume() {
        super.onResume();
        //setView();
        syncDailyExpenses();
       // Toast.makeText(this, "resume", Toast.LENGTH_SHORT).show();
    }
    /**
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_expenses_list);
        initializeViews();
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar2);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        networkHelper = new NetworkHelper(DailyExpensesList.this);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (networkHelper.isConnected()) {
                    startActivity(new Intent(DailyExpensesList.this, DailyExpensesActivity.class));
                } else {
                    Toast.makeText(DailyExpensesList.this, R.string.no_network_error, Toast.LENGTH_SHORT).show();
                }
            }
        });
        recyclerView.addOnItemTouchListener(new RecyclerViewItemClickListener(DailyExpensesList.this, new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                DailyExpense dailyExpense = dailyExpensesList.get(position);
                Bundle bundle = new Bundle();
                bundle.putString("sr_no", dailyExpense.getSerailNumber());
                bundle.putString("user_id", dailyExpense.getUserId());
                bundle.putString("user_name", dailyExpense.getUserName());
                bundle.putString("visited_locaion", dailyExpense.getVisitedLocation());
                bundle.putString("date", dailyExpense.getDate());
                bundle.putString("conveyance_amount", dailyExpense.getConveyanceAmount());
                bundle.putString("conveyance2_amount", dailyExpense.getConveyanceAmount2());
                bundle.putBoolean("conveyance_poe", dailyExpense.isConveyancePoeBUS());
                bundle.putString("travelling_amount", dailyExpense.getTravellingAmount());
                bundle.putBoolean("travelling_poe", dailyExpense.isTravellingPoe());
                bundle.putString("petrol_amount", dailyExpense.getPetrolAmount());
                bundle.putBoolean("petrol_poe", dailyExpense.isPetrolPoe());
                bundle.putString("lb_amount", dailyExpense.getLbAmount());
                bundle.putBoolean("lb_poe", dailyExpense.isLbPoe());
                bundle.putString("mobile_amount", dailyExpense.getMobileAmount());
                bundle.putBoolean("mobile_poe", dailyExpense.isMobilePoe());
                bundle.putString("food_amount", dailyExpense.getFoodAmount());
                bundle.putBoolean("food_poe", dailyExpense.isFoodPoe());
                bundle.putString("misc_amount", dailyExpense.getMiscAmount());
                bundle.putBoolean("misc_poe", dailyExpense.isMiscPoe());
                bundle.putString("other_amount", dailyExpense.getOtherAmount());
                bundle.putBoolean("other_poe", dailyExpense.isOtherPoe());
                bundle.putString("other_expense", dailyExpense.getOtherExpenses());
                bundle.putString("advance", dailyExpense.getAdvanced());
                bundle.putString("total", dailyExpense.getTotal());
                bundle.putString("remark", dailyExpense.getRemark());
                bundle.putString("timestamp", dailyExpense.getTimeStamp());
                bundle.putString("petrol", String.valueOf(dailyExpense.getPetrol_Poe_image()));
                Intent intent = new Intent(DailyExpensesList.this,DailyExpensesDetailsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                intent.putExtras(bundle);
                startActivity(intent);
            }
        }));
        btnSyncEntries.setOnClickListener(new View.OnClickListener() {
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
                        ConnectionDetector detector = new ConnectionDetector(DailyExpensesList.this);
                        return detector.startDetection();
                    }
                }.execute();
            }
        });
    }

    /**
     * Check Internet Connection If Its available synchronize and Load Latest Entries
     * @param isInternetAvailable
     */

    private void sync(boolean isInternetAvailable) {
        if (isInternetAvailable) {
            Connector connector = new Connector(DailyExpensesList.this);
            connector.syncDailyExpenses();
            connector.setSyncFinishedListener(new Connector.EntrySyncFinishedListener() {
                @Override
                public void onSuccess() {
                    setView();
                }

                @Override
                public void onFailure() {
                    showInfoDialog("Error", "Some error occurred while synchronizing!");
                }
            });
        } else {
            Toast.makeText(this, "Network not available!", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Message alert Dialog
     * @param title
     * @param message
     */

    private void showInfoDialog(String title, String message) {
        ShowInfoDialog infoDialog = new ShowInfoDialog();
        Bundle bundle = new Bundle();
        bundle.putString("title", title);
        bundle.putString("message", message);
        infoDialog.setArguments(bundle);
        infoDialog.show(getSupportFragmentManager(), "complaint");
    }

    private void setView() {
        DatabaseHandler handler = new DatabaseHandler(DailyExpensesList.this);
         dailyExpensesList = handler.getAllExpenses();
        if (dailyExpensesList.size() > 0) {
            recyclerView.setVisibility(View.VISIBLE);
            tvNoEntries.setVisibility(View.GONE);
            btnSyncEntries.setVisibility(View.GONE);
            adapter.setDailyExpenses(dailyExpensesList);
        } else {
            recyclerView.setVisibility(View.GONE);
            tvNoEntries.setVisibility(View.VISIBLE);
            btnSyncEntries.setVisibility(View.VISIBLE);
        }
    }

    private void initializeViews() {
        tvNoEntries = (TextView) findViewById(R.id.tvNoEntries);
        fab = (FloatingActionButton) findViewById(R.id.fab);
        recyclerView = (RecyclerView) findViewById(R.id.recyclerViewOutdoorEntry);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DailyExpensesListAdapter(DailyExpensesList.this);
        itemDecoration = new DividerItemDecoration(DailyExpensesList.this, LinearLayoutManager.VERTICAL);
        btnSyncEntries = (Button) findViewById(R.id.btnSyncEntries);
        recyclerView.setAdapter(adapter);
//        recyclerView.addItemDecoration(itemDecoration);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar2);
        toolbar.setTitle(R.string.daily_expense_toolbar);
        setSupportActionBar(toolbar);
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        final ArrayList<DailyExpense> filteredList = filter(dailyExpensesList, newText);
        adapter.setEntryFilter(filteredList);
        return true;
    }

    /**
     * Search From Menu List
     * @param expenses
     * @param newText
     * @return
     */
    private ArrayList<DailyExpense> filter(ArrayList<DailyExpense> expenses, String newText) {
        newText = newText.toLowerCase();
        final ArrayList<DailyExpense> filteredEntries = new ArrayList<>();
        for (DailyExpense entry : expenses) {
            final String text = entry.getUserName().toLowerCase();
            final String date = entry.getDate();
            if (text.contains(newText)) {
                filteredEntries.add(entry);
            } else if (date.contains(newText))
                filteredEntries.add(entry);
        }
        return filteredEntries;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void syncDailyExpenses() {
        dialogManager = new ProgressDialogManager(DailyExpensesList.this);
        LoginSessionManager loginSessionManager = new LoginSessionManager(DailyExpensesList.this);
        String userId = loginSessionManager.getUserId();
        RequestParams params = new RequestParams();
        final DatabaseHandler handler = new DatabaseHandler(DailyExpensesList.this);
        params.put("user_id", userId);
        AsyncHttpClient httpClient = new AsyncHttpClient();
        httpClient.setTimeout(30000);
        httpClient.setMaxRetriesAndTimeout(3, 2000);
        dailyExpensesList = new ArrayList<>();
        dialogManager.showDialog();
        httpClient.get(DailyExpensesList.this, Constants.GET_ALL_DAILY_EXPENSES, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                try {
                    if (response.length() <= 0) {
                        Toast.makeText(DailyExpensesList.this, "You haven't made any entries yet!", Toast.LENGTH_LONG).show();
                    } else {
                        for (int i = 0; i < response.length(); i++) {
                            DailyExpense dailyExpense = new DailyExpense();
                            dailyExpense.setSerailNumber(response.getJSONObject(i).getString("sr_no"));
                            dailyExpense.setUserId(response.getJSONObject(i).getString("user_id"));
                            dailyExpense.setUserName(response.getJSONObject(i).getString("user_name"));
                            dailyExpense.setVisitedLocation(response.getJSONObject(i).getString("visited_locaion"));
                            dailyExpense.setDate(response.getJSONObject(i).getString("date"));
                            dailyExpense.setConveyanceAmount(response.getJSONObject(i).getString("conveyance_amount"));
                            dailyExpense.setConveyanceAmount2(response.getJSONObject(i).getString("conveyance2_amount"));
                            dailyExpense.setConveyancePoe(Boolean.parseBoolean(response.getJSONObject(i).getString("conveyance_poe")));
                            dailyExpense.setTravellingAmount(response.getJSONObject(i).getString("travelling_amount"));
                            dailyExpense.setTravellingPoe(Boolean.parseBoolean(response.getJSONObject(i).getString("travelling_poe")));
                            dailyExpense.setPetrolAmount(response.getJSONObject(i).getString("petrol_amount"));
                            dailyExpense.setPetrolPoe(Boolean.parseBoolean(response.getJSONObject(i).getString("petrol_poe")));
                            dailyExpense.setLbAmount(response.getJSONObject(i).getString("lb_amount"));
                            dailyExpense.setLbPoe(Boolean.parseBoolean(response.getJSONObject(i).getString("lb_poe")));
                            dailyExpense.setMobileAmount(response.getJSONObject(i).getString("mobile_amount"));
                            dailyExpense.setMobilePoe(Boolean.parseBoolean(response.getJSONObject(i).getString("mobile_poe")));
                            dailyExpense.setFoodAmount(response.getJSONObject(i).getString("food_amount"));
                            dailyExpense.setFoodPoe(Boolean.parseBoolean(response.getJSONObject(i).getString("food_poe")));
                            dailyExpense.setMiscAmount(response.getJSONObject(i).getString("misc_amount"));
                            dailyExpense.setMiscPoe(Boolean.parseBoolean(response.getJSONObject(i).getString("misc_poe")));
                            dailyExpense.setOtherAmount(response.getJSONObject(i).getString("other_amount"));
                            dailyExpense.setOtherPoe(Boolean.parseBoolean(response.getJSONObject(i).getString("other_poe")));
                            dailyExpense.setOtherExpenses(response.getJSONObject(i).getString("other_expense"));
                            dailyExpense.setAdvanced(response.getJSONObject(i).getString("advance"));
                            dailyExpense.setTotal(response.getJSONObject(i).getString("total"));
                            dailyExpense.setRemark(response.getJSONObject(i).getString("remark"));
                            dailyExpense.setTimeStamp(response.getJSONObject(i).getString("timestamp"));

                            dailyExpense.setPetrol_Poe_image(new File(response.getJSONObject(i).getString("petrol_poe_image")));
                            dailyExpense.setConveyance_poe_imageBUS(new File(response.getJSONObject(i).getString("conveyance_poe_image")));
                            dailyExpense.setConveyance_poe_imageAUTO(new File(response.getJSONObject(i).getString("conveyance2_poe_image")));
                            dailyExpense.setTravelling_poe_image(new File(response.getJSONObject(i).getString("travelling_poe_image")));
                            dailyExpense.setLb_poe_image(new File(response.getJSONObject(i).getString("lb_poe_image")));
                            dailyExpense.setMobile_poe_image(new File(response.getJSONObject(i).getString("mobile_poe_image")));
                            dailyExpense.setFood_poe_image(new File(response.getJSONObject(i).getString("food_poe_image")));
                            dailyExpense.setMisc_poe_image(new File(response.getJSONObject(i).getString("misc_poe_image")));
                            dailyExpense.setOther_poe_img(new File(response.getJSONObject(i).getString("other_poe_image")));
                           // handler.insertDailyExpenses(dailyExpense);

                            dailyExpensesList.add(dailyExpense);
//                            Collections.reverse(dailyExpensesList);

                            if (dailyExpensesList.size() > 0) {
                                recyclerView.setVisibility(View.VISIBLE);
                                tvNoEntries.setVisibility(View.GONE);
                                btnSyncEntries.setVisibility(View.GONE);
                                adapter.setDailyExpenses(dailyExpensesList);
                            } else {
                                recyclerView.setVisibility(View.GONE);
                                tvNoEntries.setVisibility(View.VISIBLE);
                                btnSyncEntries.setVisibility(View.VISIBLE);
                            }
                        }
                    }
                    dialogManager.hideDialog();
                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                dialogManager.hideDialog();

            }
        });
    }



}
