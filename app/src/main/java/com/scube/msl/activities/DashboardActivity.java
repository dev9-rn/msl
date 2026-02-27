package com.scube.msl.activities;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.StrictMode;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import com.scube.msl.R;
import com.scube.msl.adapter.DashComplaintAdapter;
import com.scube.msl.adapter.DashDEAdapter;
import com.scube.msl.adapter.DashOBAdapter;
import com.scube.msl.adapter.DashODAdapter;
import com.scube.msl.adapter.DashQueryAdapter;
import com.scube.msl.adapter.DashboardAdapter;
import com.scube.msl.pojos.Complaint;
import com.scube.msl.pojos.DailyExpense;
import com.scube.msl.pojos.OutdoorEntry;
import com.scube.msl.pojos.ProductAttributes;
import com.scube.msl.pojos.ProductQuery;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.RecyclerViewItemClickListener;

import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;



public class DashboardActivity extends AppCompatActivity {
    private RecyclerView progressRecyclerView;
    private RecyclerView orderBookingRecyclerview;
    private RecyclerView outdoorEntryRecyclerview;
    private RecyclerView dailyExpRecyclerview;
    private RecyclerView complaintRecyclerview;
    private RecyclerView productQueryRecyclerview;
    private RecyclerView.LayoutManager mLayoutManager;
    DashOBAdapter DashOBAdapter;
    DashODAdapter dashOdAdapter;
    DashDEAdapter dashDeAdapter;
    DashComplaintAdapter dashComplaintAdapter;
    DashQueryAdapter dashQueryAdapter;
    DashboardAdapter adapter;
    DatabaseHandler handler;
    ArrayList<OutdoorEntry> outdoorEntryList = new ArrayList<>();
    ArrayList<DailyExpense> dailyExpensesList = new ArrayList<>();
    ArrayList<Complaint> complaints = new ArrayList<>();
    ArrayList<ProductQuery> productQueries = new ArrayList<>();
    ArrayList<ProductAttributes> orderbookings = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_dashboard);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setTitle("Dashboard");
        setSupportActionBar(toolbar);
        progressRecyclerView = findViewById(R.id.progressRecyclerView);
        orderBookingRecyclerview = findViewById(R.id.activityRecyclerview);
        outdoorEntryRecyclerview = findViewById(R.id.activityRecyclerview1);
        dailyExpRecyclerview = findViewById(R.id.activityRecyclerview2);
        complaintRecyclerview = findViewById(R.id.activityRecyclerview3);
        productQueryRecyclerview = findViewById(R.id.activityRecyclerview4);
        RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(this, 2);
        progressRecyclerView.setLayoutManager(mLayoutManager);
        progressRecyclerView.addItemDecoration(new MainActivity.GridSpacingItemDecoration(2, dpToPx(10), true));
        progressRecyclerView.setItemAnimator(new DefaultItemAnimator());
        adapter = new DashboardAdapter(getApplicationContext());
        progressRecyclerView.setAdapter(adapter);
        handler = new DatabaseHandler(getApplicationContext());
        outdoorEntryList = handler.getAllOutdoorEntries();
        dailyExpensesList = handler.getAllExpenses();
        complaints = handler.getAllComplaints();
        productQueries = handler.getAllQueries();
        orderbookings = handler.getAllProductAttributes();
        progressRecyclerView.addOnItemTouchListener(new RecyclerViewItemClickListener(getApplicationContext(), new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                if (position == 0) {
                    Intent i = new Intent(getApplicationContext(), OutdoorEntryList.class);
                    startActivity(i);
                } else if (position == 1) {
                    Intent i = new Intent(getApplicationContext(), OrderBookingActivity.class);
                    startActivity(i);
                } else if (position == 2) {
                    Intent i = new Intent(getApplicationContext(), DailyExpensesList.class);
                    startActivity(i);
                } else if (position == 3) {
                    Intent i = new Intent(getApplicationContext(), ComplaintListActivity.class);
                    startActivity(i);
                } else if (position == 4) {
                    Intent i = new Intent(getApplicationContext(), QueryListActivity.class);
                    startActivity(i);
                }
            }
        }));
        orderBookingRecyclerview.setHasFixedSize(true);
        mLayoutManager = new LinearLayoutManager(getApplicationContext());
        orderBookingRecyclerview.setLayoutManager(mLayoutManager);
        DashOBAdapter = new DashOBAdapter(getApplicationContext());
        orderBookingRecyclerview.setAdapter(DashOBAdapter);
        orderBookingRecyclerview.addOnItemTouchListener(new RecyclerViewItemClickListener(getApplicationContext(), new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                if (orderbookings.size() >= 0) {
                    try {
                        if (Build.VERSION.SDK_INT >= 24) {
                            try {
                                Method m = StrictMode.class.getMethod("disableDeathOnFileUriExposure");
                                m.invoke(null);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                        File file = new File(orderbookings.get(position).getFilePath());
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(Uri.fromFile(file), "application/pdf");
                        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                        startActivity(intent);
//                    Uri photoURI = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".my.package.name.provider", createImageFile());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }));
        outdoorEntryRecyclerview.setHasFixedSize(true);
        mLayoutManager = new LinearLayoutManager(getApplicationContext());
        outdoorEntryRecyclerview.setLayoutManager(mLayoutManager);
        dashOdAdapter = new DashODAdapter(getApplicationContext());
        outdoorEntryRecyclerview.setAdapter(dashOdAdapter);
        outdoorEntryRecyclerview.addOnItemTouchListener(new RecyclerViewItemClickListener(getApplicationContext(), new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                if (outdoorEntryList.size() > 0) {
                    OutdoorEntry entry = outdoorEntryList.get(position);
                    Bundle bundle = new Bundle();
                    bundle.putString("entry_id", entry.getEntryId());
                    bundle.putString("company_name", entry.getCustomerCompanyName());
                    bundle.putString("location", entry.getLocation());
                    bundle.putString("contact_person", entry.getContactPerson());
                    bundle.putString("cp_email", entry.getEmailId());
                    bundle.putString("designation", entry.getDesignation());
                    bundle.putString("cp_number", entry.getContactNumber());
                    bundle.putString("product_recommended", entry.getProduct());
                    bundle.putString("expected_volume", entry.getVolume());
                    bundle.putString("potential_volume", entry.getPotentialVolume());
                    bundle.putString("mom", entry.getMom());
                    bundle.putString("date", entry.getDate());
                    bundle.putString("category", entry.getQuantityCategory());
                    bundle.putString("type_of_business", entry.getTypeOfBusiness());
                    bundle.putString("entry_status", entry.getEntryStatus());
                    bundle.putString("payment_category", entry.getPaymentCategory());
                    bundle.putString("file_path", entry.getFilePath());
                    //bundle.putString("file_path","http://devharshinfotech.in:8081/All_SSApp/SSApp4/IMG_COMPRESSED_20170227_124632.jpg");
                    startActivity(new Intent(getApplicationContext(), OutdoorEntryDisplayActivity.class).putExtras(bundle));
                }
            }
        }));
        dailyExpRecyclerview.setHasFixedSize(true);
        mLayoutManager = new LinearLayoutManager(DashboardActivity.this);
        dailyExpRecyclerview.setLayoutManager(mLayoutManager);
        dashDeAdapter = new DashDEAdapter(getApplicationContext());
        dailyExpRecyclerview.setAdapter(dashDeAdapter);
        dailyExpRecyclerview.addOnItemTouchListener(new RecyclerViewItemClickListener(getApplicationContext(), new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                if (dailyExpensesList.size() > 0) {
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
                    startActivity(new Intent(getApplicationContext(), DailyExpensesDetailsActivity.class).putExtras(bundle));
                }
            }
        }));
        complaintRecyclerview.setHasFixedSize(true);
        mLayoutManager = new LinearLayoutManager(getApplicationContext());
        complaintRecyclerview.setLayoutManager(mLayoutManager);
        dashComplaintAdapter = new DashComplaintAdapter(getApplicationContext());
        complaintRecyclerview.setAdapter(dashComplaintAdapter);
        complaintRecyclerview.addOnItemTouchListener(new RecyclerViewItemClickListener(getApplicationContext(), new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                if(complaints.size() > 0) {
                    Intent intent = new Intent(getApplicationContext(), ViewComplaintActivity.class);
                    intent.putExtra("COMPLAINT_ID", complaints.get(position).getComplaintId());
                    startActivity(intent);
                }
            }
        }));
        productQueryRecyclerview.setHasFixedSize(true);
        mLayoutManager = new LinearLayoutManager(getApplicationContext());
        productQueryRecyclerview.setLayoutManager(mLayoutManager);
        dashQueryAdapter = new DashQueryAdapter(getApplicationContext());
        productQueryRecyclerview.setAdapter(dashQueryAdapter);
        productQueryRecyclerview.addOnItemTouchListener(new RecyclerViewItemClickListener(getApplicationContext(), new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                if(productQueries.size() > 0) {
                    Intent intent = new Intent(getApplicationContext(), ViewQueryActivity.class);
                    intent.putExtra("query_id", productQueries.get(position).getQueryId());
                    startActivity(intent);
                }
            }
        }));
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
            case R.id.action_home:
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
        }
        return true;
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.dashboard_menu, menu);
        return true;
    }
    private int dpToPx(int dp) {
        Resources r = getResources();
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, r.getDisplayMetrics()));
    }
}
