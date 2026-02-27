package com.scube.msl.activities;

import android.app.ActionBar;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import androidx.annotation.NonNull;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.core.view.MenuItemCompat;
import androidx.core.widget.NestedScrollView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;
import com.prolificinteractive.materialcalendarview.OnDateSelectedListener;
import com.scube.msl.R;
import com.scube.msl.adapter.EntryListAdapter;
import com.scube.msl.fragment.ShowInfoDialog;
import com.scube.msl.network.Connector;
import com.scube.msl.pojos.OutdoorEntry;
import com.scube.msl.utils.ConnectionDetector;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.DividerItemDecoration;
import com.scube.msl.utils.NetworkHelper;
import com.scube.msl.utils.RecyclerViewItemClickListener;

import java.util.ArrayList;
import java.util.Date;

/**
 *
 * List of Outdoor Entry
 */
public class OutdoorEntryList extends AppCompatActivity implements SearchView.OnQueryTextListener, OnDateSelectedListener {
    TextView tvNoEntries;
    RecyclerView recyclerView;
    RecyclerView.ItemDecoration itemDecoration;
    EntryListAdapter adapter;
    FloatingActionButton fab;
    Button btnSyncEntries;
    ArrayList<OutdoorEntry> outdoorEntries = new ArrayList<>();
    TextView status, tv_date, tv_all_entries;
    String mDate;
    Boolean updated = false;
    Boolean internet = false;
    MaterialCalendarView materialCalendarView;
    ArrayList<OutdoorEntry> arrayList = new ArrayList<>();
    DatabaseHandler handler;
    NestedScrollView nestedScrollView, nestedScrollView2;
    AppBarLayout appBarLayout;
    ArrayList<Date> DateList = new ArrayList<>();
    ArrayList<CalendarDay> dayCollection = new ArrayList<>();
    private NetworkHelper networkHelper;
    /**
     *  it's called when the activity that was hidden comes back to view on the screen.
     */
    @Override
    protected void onResume() {
        super.onResume();
        autoSync();
        Log.e("Activity","OnResume");
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        int orient = getResources().getConfiguration().orientation;
        switch (orient) {
            case Configuration.ORIENTATION_LANDSCAPE:
                //setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
                materialCalendarView.setVisibility(View.GONE);
                if (updated) {
                    if (mDate != null) {
                        sync(internet, mDate);
                        setView(mDate);
                        adapter = new EntryListAdapter(OutdoorEntryList.this);
                        recyclerView.setAdapter(adapter);
                        Log.e("Landscape", "Null");
                    } else {
                        Log.e("Landscape", "Null");
                    }
                }
                break;
            case Configuration.ORIENTATION_PORTRAIT:
                //setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                materialCalendarView.setVisibility(View.VISIBLE);
                if (updated) {
                    if (mDate != null) {
                        sync(internet, mDate);
                        setView(mDate);
                        adapter = new EntryListAdapter(OutdoorEntryList.this);
                        recyclerView.setAdapter(adapter);
                    } else {
                        Log.e("Portrait", "Null");
                    }
                }
                break;
            default:
                //setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outdoor_entry_list);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar2);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        initializeViews();
        sync();
        handler = new DatabaseHandler(OutdoorEntryList.this);
        DateList = new ArrayList<>();
        /*Button datePicker = findViewById(R.id.btn);
        datePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar now = Calendar.getInstance();
                DatePickerDialog dpd = DatePickerDialog.newInstance(
                        OutdoorEntryList.this,
                        now.get(Calendar.YEAR),
                        now.get(Calendar.MONTH),
                        now.get(Calendar.DAY_OF_MONTH)
                );
                dpd.show(getFragmentManager(), "Datepickerdialog");
            }
        });*/
        networkHelper = new NetworkHelper(OutdoorEntryList.this);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (networkHelper.isConnected()) {
                    startActivity(new Intent(OutdoorEntryList.this, OutdoorEntryActivity_new.class));
                } else {
                    Toast.makeText(OutdoorEntryList.this, R.string.no_network_error, Toast.LENGTH_SHORT).show();
                }
            }
        });
        recyclerView.addOnItemTouchListener(new RecyclerViewItemClickListener(OutdoorEntryList.this, new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                OutdoorEntry entry = outdoorEntries.get(position);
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
                startActivity(new Intent(OutdoorEntryList.this, OutdoorEntryDisplayActivity.class).putExtras(bundle));
            }
        }));
        btnSyncEntries.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AsyncTask<Void, Void, Boolean>() {
                    @Override
                    protected void onPostExecute(Boolean aBoolean) {
                        super.onPostExecute(aBoolean);
                        sync();
                    }

                    @Override
                    protected Boolean doInBackground(Void... params) {
                        ConnectionDetector detector = new ConnectionDetector(OutdoorEntryList.this);
                        return detector.startDetection();
                    }
                }.execute();
            }
        });
    }

    /*@Override
    public void onDateSet(DatePickerDialog view, final int year, int monthOfYear, final int dayOfMonth) {
        //String date = "You picked the following date: " + dayOfMonth + "/" + (monthOfYear + 1) + "/" + year;
        String month;
        monthOfYear = monthOfYear + 1;
        if (monthOfYear <= 9) {
            month = "0" + monthOfYear;
        } else {
            month = Integer.toString(monthOfYear);
        }
        final String date = year + "-" + month + "-" + dayOfMonth;
        Log.e("Date", date);
        //Recycler Logic Here ...
        new AsyncTask<Void, Void, Boolean>() {
            @Override
            protected void onPostExecute(Boolean aBoolean) {
                super.onPostExecute(aBoolean);
                internet = aBoolean;
                sync(aBoolean, date);
            }

            @Override
            protected Boolean doInBackground(Void... params) {
                ConnectionDetector detector = new ConnectionDetector(OutdoorEntryList.this);
                return detector.startDetection();
            }
        }.execute();
        adapter = new EntryListAdapter(OutdoorEntryList.this);
        recyclerView.setAdapter(adapter);
    }*/
    /**
     * Web Service for loading data of outdoor entry
     * @param isInternetAvailable it will return true if available otherwise return false
     */
    private void sync(boolean isInternetAvailable, final String date) {
        if (isInternetAvailable) {
            Connector connector = new Connector(OutdoorEntryList.this);
            DateList = connector.syncOutdoorEntries();
            connector.setSyncFinishedListener(new Connector.EntrySyncFinishedListener() {
                @Override
                public void onSuccess() {
                    setView(date);
                    Date date1 = DateList.get(DateList.size());
                    Log.e("Date", Integer.toString(DateList.size()));
                }

                @Override
                public void onFailure() {
                    showInfoDialog("Error", "Some error occurred while synchronizing!");
                }
            });
        } else {
            Toast.makeText(this, "Network not available!", Toast.LENGTH_SHORT).show();
//            showInfoDialog("Error","Network not available!");
        }
    }

    private void sync() {
        DateList.clear();
        Connector connector = new Connector(OutdoorEntryList.this);
        DateList = connector.syncOutdoorEntries();
        connector.setSyncFinishedListener(new Connector.EntrySyncFinishedListener() {
            @Override
            public void onSuccess() {
                arrayList = handler.getAllOutdoorEntries();
                Log.e("Size", Integer.toString(arrayList.size()));
                appBarLayout.setExpanded(true);
                //btnSyncEntries.setVisibility(View.GONE);
                tvNoEntries.setVisibility(View.VISIBLE);
                for (int i = 0; i < DateList.size(); i++) {
                   /* Log.e("Year", Integer.toString(DateList.get(i).getYear()));
                    Log.e("Month", Integer.toString(DateList.get(i).getMonth()));
                    Log.e("Day", Integer.toString(DateList.get(i).getDate()));*/
                    Date date = DateList.get(i);
                    CalendarDay day = new CalendarDay(date.getYear(), date.getMonth(), date.getDate());
                    dayCollection.add(day);
                    Log.e("Day", day.toString());
                }
                materialCalendarView.addDecorator(new EventDecorator(dayCollection, getApplicationContext()));
                Log.e("Date", Integer.toString(dayCollection.size()));
                btnSyncEntries.setVisibility(View.GONE);
            }

            @Override
            public void onFailure() {
                showInfoDialog("Error", "Some error occurred while synchronizing!");
                //appBarLayout.setExpanded(true);
                //btnSyncEntries.setVisibility(View.GONE);
                //tvNoEntries.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showInfoDialog(String title, String message) {
        ShowInfoDialog infoDialog = new ShowInfoDialog();
        Bundle bundle = new Bundle();
        bundle.putString("title", title);
        bundle.putString("message", message);
        infoDialog.setArguments(bundle);
        infoDialog.show(getSupportFragmentManager(), "complaint");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_entry_list, menu);
        final MenuItem item = menu.findItem(R.id.action_search);
        final SearchView searchView = (SearchView) MenuItemCompat.getActionView(item);
        searchView.setOnQueryTextListener(this);
        EditText edit = (EditText) searchView.findViewById(R.id.search_src_text);
        edit.setHint(R.string.search_hint);
        edit.setHintTextColor(Color.parseColor("#FFFFFF"));
        MenuItemCompat.setOnActionExpandListener(item, new MenuItemCompat.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                adapter.setEntryFilter(outdoorEntries);
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_today:
                materialCalendarView.setSelectedDate(CalendarDay.today());
                materialCalendarView.setCurrentDate(CalendarDay.today());
                setView(getSelectedDatesString());
                return true;
        }
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }
    /**
     * Updating Views
     */
    private void setView(String date) {
        mDate = date;
        outdoorEntries.clear();
        //arrayList = handler.getAllOutdoorEntries();
        if (!date.equals("")) {
            for (int i = 0; i < arrayList.size(); i++) {
                OutdoorEntry outdoorEntry = arrayList.get(i);
                if (outdoorEntry.getDate().equals(date)) {
                    Log.e("Entry Date", outdoorEntry.getDate());
                    Log.e("Picked Date", date);
                    outdoorEntries.add(outdoorEntry);
                    updated = true;
                }
            }
            if (outdoorEntries != null) {
                if (outdoorEntries.size() > 0) {
                    recyclerView.setVisibility(View.VISIBLE);
                    tvNoEntries.setVisibility(View.GONE);
                    btnSyncEntries.setVisibility(View.GONE);
                    tvNoEntries.setVisibility(View.GONE);
                    adapter.setOutdoorEntries(outdoorEntries);
                    adapter.notifyDataSetChanged();
                    recyclerView.setAdapter(adapter);
                    Log.e("Entry", Integer.toString(outdoorEntries.size()));
                    //nestedScrollView.fullScroll(View.FOCUS_UP);
                } else {
                    recyclerView.setVisibility(View.GONE);
                    tvNoEntries.setVisibility(View.VISIBLE);
                    tvNoEntries.setText("No entries on this day");
                /*tvNoEntries.setVisibility(View.VISIBLE);
                btnSyncEntries.setVisibility(View.VISIBLE);*/
                }
            } else {
                //status.setVisibility(View.VISIBLE);
                tvNoEntries.setText("No entries on this day");
                tvNoEntries.setVisibility(View.VISIBLE);
            }
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvNoEntries.setVisibility(View.GONE);
            btnSyncEntries.setVisibility(View.GONE);
            tvNoEntries.setVisibility(View.GONE);
            adapter.setOutdoorEntries(arrayList);
            adapter.notifyDataSetChanged();
            recyclerView.setAdapter(adapter);
        }
    }

    private void initializeViews() {
        Display display = getWindowManager().getDefaultDisplay();
        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);
        float density = getResources().getDisplayMetrics().density;
        float dpHeight = outMetrics.heightPixels / density;
        float dpWidth = outMetrics.widthPixels / density;
        appBarLayout = findViewById(R.id.appbar);
        appBarLayout.setMinimumHeight(Math.round(dpWidth));
        final CollapsingToolbarLayout collapsingToolbarLayout = findViewById(R.id.collapsing_toolbar);
        appBarLayout.addOnOffsetChangedListener(new AppBarLayout.OnOffsetChangedListener() {
            boolean isShow = true;
            int scrollRange = -1;

            @Override
            public void onOffsetChanged(AppBarLayout appBarLayout, int verticalOffset) {
                if (scrollRange == -1) {
                    scrollRange = appBarLayout.getTotalScrollRange();
                }
                if (scrollRange + verticalOffset == 0) {
                    //collapsingToolbarLayout.setTitle("Outdoor entries");
                    materialCalendarView.setVisibility(View.INVISIBLE);
                    isShow = true;
                } else if (isShow) {
                    materialCalendarView.setVisibility(View.VISIBLE);
                    collapsingToolbarLayout.setTitle(" ");//carefull there should a space between double quote otherwise it wont work
                    isShow = false;
                }
            }
        });
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar2);
        setSupportActionBar(toolbar);
        androidx.appcompat.app.ActionBar actionbar = getSupportActionBar();
        TextView textview = new TextView(getApplicationContext());
        RelativeLayout.LayoutParams layoutparams = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        textview.setLayoutParams(layoutparams);
        textview.setText("Outdoor entries");
        textview.setTextColor(getResources().getColor(R.color.white));
        textview.setGravity(Gravity.CENTER);
        textview.setTextSize(20);
        actionbar.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
        actionbar.setCustomView(textview);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        materialCalendarView = findViewById(R.id.calendarView);
        materialCalendarView.setTileWidthDp(Math.round(dpWidth / 7));
        materialCalendarView.setTileHeightDp(Math.round(dpWidth / 9));
        materialCalendarView.setOnDateChangedListener(this);
        //materialCalendarView.addDecorator(new SundaysDecorator());
        //status = findViewById(R.id.status);
        tvNoEntries = (TextView) findViewById(R.id.tvNoEntries);
        fab = (FloatingActionButton) findViewById(R.id.fab);
        //fab.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.fab_color)));
        recyclerView = (RecyclerView) findViewById(R.id.recyclerViewOutdoorEntry);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        itemDecoration = new DividerItemDecoration(OutdoorEntryList.this, LinearLayoutManager.VERTICAL);
        btnSyncEntries = (Button) findViewById(R.id.btnSyncEntries);
        tv_date = findViewById(R.id.tv_date);
        tv_all_entries = findViewById(R.id.tv_all_entries);
        tv_all_entries.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //setView("");
                if(handler.checkIfEmpty()) {
                    Toast.makeText(OutdoorEntryList.this, "Synchronise entries first", Toast.LENGTH_SHORT).show();
                }
                else
                {
                    startActivity(new Intent(OutdoorEntryList.this, AllEntriesActivity.class));
                }
            }
        });
        appBarLayout.setExpanded(false);
        adapter = new EntryListAdapter(OutdoorEntryList.this);
        handler = new DatabaseHandler(OutdoorEntryList.this);
    }
    private void autoSync() {
        if(handler.checkIfEmpty())
        {
            //table empty
            btnSyncEntries.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            appBarLayout.setExpanded(false);
        }
        else {
            //table not empty
            DateList.clear();
            DateList = handler.getAllOutdoorEntriesDatesOnly();
            arrayList = handler.getAllOutdoorEntries();
            Log.e("Size", Integer.toString(arrayList.size()));
            appBarLayout.setExpanded(true);
            //btnSyncEntries.setVisibility(View.GONE);
            tvNoEntries.setVisibility(View.VISIBLE);
            for (int i = 0; i < DateList.size(); i++) {
                   /* Log.e("Year", Integer.toString(DateList.get(i).getYear()));
                    Log.e("Month", Integer.toString(DateList.get(i).getMonth()));
                    Log.e("Day", Integer.toString(DateList.get(i).getDate()));*/
                Date date = DateList.get(i);
                CalendarDay day = new CalendarDay(date.getYear(), date.getMonth(), date.getDate());
                dayCollection.add(day);
                Log.e("Day", day.toString());
            }
            materialCalendarView.addDecorator(new EventDecorator(dayCollection, getApplicationContext()));
            Log.e("Date", Integer.toString(dayCollection.size()));
            btnSyncEntries.setVisibility(View.GONE);
            materialCalendarView.setSelectedDate(CalendarDay.today());
            materialCalendarView.setCurrentDate(CalendarDay.today());
            setView(getSelectedDatesString());
            tv_date.setText(getSelectedDateText());

        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        moveTaskToBack(true);
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        final ArrayList<OutdoorEntry> filteredList = filter(outdoorEntries, newText);
        adapter.setEntryFilter(filteredList);
        return true;
    }
    /**
     * @param outdoorEntries ArrayList of result from search menu
     * @param newText Entered text in editText
     * @return
     */
    private ArrayList<OutdoorEntry> filter(ArrayList<OutdoorEntry> outdoorEntries, String newText) {
        newText = newText.toLowerCase();
        final ArrayList<OutdoorEntry> filteredEntries = new ArrayList<>();
        for (OutdoorEntry entry : outdoorEntries) {
            final String text = entry.getCustomerCompanyName().toLowerCase();
            final String date = entry.getDate();
            if (text.contains(newText)) {
                filteredEntries.add(entry);
            } else if (date.contains(newText))
                filteredEntries.add(entry);
        }
        return filteredEntries;
    }

    @Override
    public void onDateSelected(@NonNull MaterialCalendarView widget, @NonNull final CalendarDay date, boolean selected) {
        final String mDate = getSelectedDatesString();
        Log.e("Date", mDate);
        //Recycler Logic Here ...
      /*  new AsyncTask<Void, Void, Boolean>() {
            @Override
            protected void onPostExecute(Boolean aBoolean) {
                super.onPostExecute(aBoolean);
                internet = aBoolean;
                sync(aBoolean, mDate);
            }

            @Override
            protected Boolean doInBackground(Void... params) {
                ConnectionDetector detector = new ConnectionDetector(OutdoorEntryList.this);
                return detector.startDetection();
            }
        }.execute();*/
        tv_date.setText(getSelectedDateText());
        setView(mDate);
    }

    private String getSelectedDatesString() {
        CalendarDay date = materialCalendarView.getSelectedDate();
        String month, day, year, mDate;
        if (date.getMonth() <= 8) {
            month = 0 + Integer.toString(date.getMonth() + 1);
        } else {
            month = Integer.toString(date.getMonth() + 1);
        }
        if (date == null) {
            return "No Selection";
        }
        day = Integer.toString(date.getDay());
        if (day.equals("1")) {
            day = "0" + day;
        }
        if (day.equals("2")) {
            day = "0" + day;
        }
        if (day.equals("3")) {
            day = "0" + day;
        }
        if (day.equals("4")) {
            day = "0" + day;
        }
        if (day.equals("5")) {
            day = "0" + day;
        }
        if (day.equals("6")) {
            day = "0" + day;
        }
        if (day.equals("7")) {
            day = "0" + day;
        }
        if (day.equals("8")) {
            day = "0" + day;
        }
        if (day.equals("9")) {
            day = "0" + day;
        }
        year = Integer.toString(date.getYear());
        mDate = year + "-" + month + "-" + day;
        return mDate;
    }

    private String getSelectedDateText() {
        CalendarDay date = materialCalendarView.getSelectedDate();
        String month = "", day, year, mDate;
        if (date.getMonth() == 0) {
            month = "Jan";
        } else if (date.getMonth() == 1) {
            month = "Feb";
        } else if (date.getMonth() == 2) {
            month = "Mar";
        } else if (date.getMonth() == 3) {
            month = "Apr";
        } else if (date.getMonth() == 4) {
            month = "May";
        } else if (date.getMonth() == 5) {
            month = "Jun";
        } else if (date.getMonth() == 6) {
            month = "Jul";
        } else if (date.getMonth() == 7) {
            month = "Aug";
        } else if (date.getMonth() == 8) {
            month = "Sept";
        } else if (date.getMonth() == 9) {
            month = "Oct";
        } else if (date.getMonth() == 10) {
            month = "Nov";
        } else if (date.getMonth() == 11) {
            month = "Dec";
        }
        day = Integer.toString(date.getDay());
        year = Integer.toString(date.getYear());
        mDate = day + " " + month + " " + year;
        return mDate;
    }
}
