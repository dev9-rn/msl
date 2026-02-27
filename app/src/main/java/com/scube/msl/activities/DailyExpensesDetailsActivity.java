package com.scube.msl.activities;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.R;
import com.scube.msl.fragment.ShowInfoDialog;
import com.scube.msl.network.Connector;
import com.scube.msl.pojos.BackdateDays;
import com.scube.msl.pojos.DailyExpense;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.NetworkHelper;
import com.scube.msl.utils.ProgressDialogManager;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import cz.msebera.android.httpclient.Header;

import static android.view.View.VISIBLE;

/**
 * Activity to View Daily expenses Detail
 */
public class DailyExpensesDetailsActivity extends AppCompatActivity {
    private static final String PLACES_API_BASE = "https://maps.googleapis.com/maps/api/place";
    private static final String TYPE_AUTOCOMPLETE = "/autocomplete";
    private static final String API_KEY = "AIzaSyB0odmZJOgxEwERO4Zrmd6Z4klVTPCITzc";
    private static final String OUT_JSON = "/json";

    static int outdoor, orderbooking, dailyexpenses, complaint, productquery;
    Button btnSave, btnBack;
    Connector connector;
    DatabaseHandler handler;
    LoginSessionManager loginSessionManager;
    EditText etDate, etConveyanceAmount, etConveyanceAmountA, etTravellingAmout, etPetrolAmount,
            etLodgingAmount, etMobileAmount, etFoodAmount, etMiscAmount, etOtherAmount, etOtherExpense, etRemarks, etTotal,
            etAdvanced;
    CheckBox cbConveyance, cbConveyanceA, cbPetrol, cbTravelling, cbLodging, cbMobile, cbFood, cbMisc, cbOther;
    Switch cbPoeConveyance,/*cbPoeConveyanceA,*/
            cbPoePetrol, cbPoeTravelling, cbPoeLodging, cbPoeMobile, cbPoeFood,
            cbPoeMisc, cbPoeOther;
    ImageView icBus, icAuto, icTravel, icpetrol, iclb, icMobile, icSnacks, icMisc;
    AutoCompleteTextView etVisitedLocation;
    String gPlaceId = null;
    ArrayList<EditText> etList;
    ArrayList<CheckBox> cbList;
    ArrayList<Switch> cbPoeList;
    EditText[] etAmounts;
    private NetworkHelper networkHelper;
    Toolbar toolbar;
    Context mContext;
    ProgressDialogManager dialogManager;

    /**
     * @param item Menu Item
     * @return
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Initialize views
     *
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_expenses);
        networkHelper = new NetworkHelper(DailyExpensesDetailsActivity.this);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar2);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitle(R.string.Expenses_details);
      //  hideKeyboard(DailyExpensesDetailsActivity.this);
        if (networkHelper.isConnected()) {
            initializeViews();
            Bundle data = getIntent().getExtras();
            if (data != null) {
                //Hide the buttons
                btnSave.setVisibility(View.GONE);
                btnBack.setVisibility(View.GONE);
                displayExpenseDetails(data.getString("sr_no"));
            }
        } else {
            Toast.makeText(this, R.string.no_network_error, Toast.LENGTH_SHORT).show();
        }
        /**
         *  On Click of Checkboxes proofOfExpense Switch button Will get visible accordingly
         */
        for (int i = 0; i < cbList.size(); i++) {
            final int j = i;
            cbList.get(i).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (buttonView.getId() == R.id.cbOther) {
                        if (isChecked) {
                            etOtherAmount.setVisibility(VISIBLE);
                            cbPoeOther.setVisibility(VISIBLE);
                            etOtherExpense.setVisibility(VISIBLE);
                        } else {
                            etOtherAmount.setVisibility(View.GONE);
                            cbPoeOther.setVisibility(View.GONE);
                            etOtherExpense.setVisibility(View.GONE);
                        }
                    } else {
                        if (isChecked) {
                            etList.get(j).setVisibility(VISIBLE);
                            cbPoeList.get(j).setVisibility(VISIBLE);
                        } else {
                            etList.get(j).setVisibility(View.GONE);
                            cbPoeList.get(j).setVisibility(View.GONE);
                        }
                    }
                }
            });
        }
        /**
         * Date Picker Dialog
         */
        etDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                invokeBackDatedWebService();
                showDatePicker();
            }
        });
        for (EditText editText : etAmounts) {
            editText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    calculateTotal();
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }
        /**
         * Set Daily Expenses Data and pass by Calling WebService
         */
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validation()) {
                    DailyExpense expense = new DailyExpense();
                    for (int i = 0; i < cbList.size(); i++) {
                        CheckBox checkBox = cbList.get(i);
                        if (checkBox.isChecked()) {
                            if (etList.get(i).getText().toString().isEmpty()) {
                                etList.get(i).setError("Please enter amount");
                                return;
                            }
                        }
                    }
                    for (int i = 0; i < etAmounts.length; i++) {
                        if (etAmounts[i].getText().toString().isEmpty()) {
                            etAmounts[i].setText("0");
                        }
                    }
                    expense.setUserId(loginSessionManager.getUserId());
                    expense.setUserName(loginSessionManager.getUserName());
                    expense.setVisitedLocation(etVisitedLocation.getText().toString());
                    expense.setRemark(etRemarks.getText().toString());
                    expense.setTotal(etTotal.getText().toString());
                    expense.setAdvanced("0");
                    expense.setDate(etDate.getText().toString());
                    expense.setConveyanceAmount(etConveyanceAmount.getText().toString());
                    expense.setConveyanceAmount2(etConveyanceAmountA.getText().toString());
                    expense.setTravellingAmount(etTravellingAmout.getText().toString());
                    expense.setPetrolAmount(etPetrolAmount.getText().toString());
                    expense.setLbAmount(etLodgingAmount.getText().toString());
                    expense.setMobileAmount(etMobileAmount.getText().toString());
                    expense.setFoodAmount(etFoodAmount.getText().toString());
                    expense.setMiscAmount(etMiscAmount.getText().toString());
                    expense.setOtherAmount(etOtherAmount.getText().toString());
                    expense.setConveyancePoe(cbPoeConveyance.isChecked());
                    expense.setTravellingPoe(cbPoeTravelling.isChecked());
                    expense.setPetrolPoe(cbPoePetrol.isChecked());
                    expense.setLbPoe(cbPoeLodging.isChecked());
                    expense.setMobilePoe(cbPoeMobile.isChecked());
                    expense.setFoodPoe(cbPoeFood.isChecked());
                    expense.setMiscPoe(cbPoeMisc.isChecked());
                    expense.setOtherPoe(cbPoeOther.isChecked());
                    expense.setOtherExpenses(etOtherExpense.getText().toString());
                    submitOnServer(expense);
                }
            }
        });
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /* @Override
     public boolean onOptionsItemSelected(MenuItem item) {
         if (item.getItemId() == android.R.id.home)
             finish();
         return super.onOptionsItemSelected(item);
     }*/

    /**
     * Calculation Of All Expenses
     */
    private void calculateTotal() {
        int total = 0;
        for (EditText etAmount : etAmounts) {
            if (!etAmount.getText().toString().isEmpty()) {
                total += Integer.parseInt(etAmount.getText().toString());
            }
        }
        etTotal.setText("" + total);
    }

    /**
     * Disable Gadgets
     */
    public void disableAll() {
        btnSave.setEnabled(false);
        btnBack.setEnabled(false);
        etVisitedLocation.setEnabled(false);
        etDate.setEnabled(false);
        etAdvanced.setEnabled(false);
        etTravellingAmout.setEnabled(false);
        etConveyanceAmount.setEnabled(false);
        etConveyanceAmountA.setEnabled(false);
        etFoodAmount.setEnabled(false);
        etLodgingAmount.setEnabled(false);
        etMiscAmount.setEnabled(false);
        etMobileAmount.setEnabled(false);
        etOtherAmount.setEnabled(false);
        etOtherExpense.setEnabled(false);
        etOtherAmount.setEnabled(false);
        etPetrolAmount.setEnabled(false);
        etRemarks.setEnabled(false);
        etTotal.setEnabled(false);
        cbConveyance.setEnabled(false);
        cbConveyanceA.setEnabled(false);
        cbPetrol.setEnabled(false);
        cbTravelling.setEnabled(false);
        cbLodging.setEnabled(false);
        cbMobile.setEnabled(false);
        cbFood.setEnabled(false);
        cbMisc.setEnabled(false);
        cbOther.setEnabled(false);
        cbPoeConveyance.setEnabled(false);
//        cbPoeConveyanceA.setEnabled(false);
        cbPoePetrol.setEnabled(false);
        cbPoeTravelling.setEnabled(false);
        cbPoeLodging.setEnabled(false);
        cbPoeMobile.setEnabled(false);
        cbPoeFood.setEnabled(false);
        cbPoeMisc.setEnabled(false);
        cbPoeOther.setEnabled(false);
    }

    /**
     * Check If not null
     *
     * @return
     */
    public Boolean validation() {
        if (etVisitedLocation.getText().toString().trim().equals("")) {
            Toast.makeText(DailyExpensesDetailsActivity.this, "Please enter a location", Toast.LENGTH_LONG).show();
            return false;
        } else if (etDate.getText().toString().trim().equals("")) {
            Toast.makeText(DailyExpensesDetailsActivity.this, "Please enter date", Toast.LENGTH_LONG).show();
            return false;
        } else if (etTotal.getText().toString().trim().equals("")) {
            Toast.makeText(DailyExpensesDetailsActivity.this, "Please Select an option and enter amount", Toast.LENGTH_LONG).show();
            return false;
        } else {
            return true;
        }
    }

    /**
     * Date Picker Dialog
     */
    private void showDatePicker() {
        Calendar newCalendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                etDate.setText(new SimpleDateFormat("dd-MM-yyyy").format(newDate.getTime()));
            }
        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH),
                newCalendar.get(Calendar.DAY_OF_MONTH));
        DatePicker datePicker = datePickerDialog.getDatePicker();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -7);
//        datePicker.setMinDate(cal.getTimeInMillis());
        datePickerDialog.show();
    }

    /**
     * Web Service to Submit expense data on Server
     *
     * @param expense
     */
    private void submitOnServer(DailyExpense expense) {
        Connector connector = new Connector(DailyExpensesDetailsActivity.this);
        connector.setConnectionCompleteListener(new Connector.ConnectionCompleteListener() {
            @Override
            public void onSuccess(String str) {
                Toast.makeText(DailyExpensesDetailsActivity.this, "SUCCESS", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure() {
                Toast.makeText(DailyExpensesDetailsActivity.this, "FAILED", Toast.LENGTH_SHORT).show();
            }
        });
        connector.newDailyExpenseBus(expense, "conveyance2_poe_imag");
    }

    /**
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

    private void initializeViews() {
        mContext = DailyExpensesDetailsActivity.this;
        handler = new DatabaseHandler(DailyExpensesDetailsActivity.this);
        btnSave = (Button) findViewById(R.id.btnComplaintSave);
        btnBack = (Button) findViewById(R.id.btnComplaintBack);
        connector = new Connector(DailyExpensesDetailsActivity.this);
        loginSessionManager = new LoginSessionManager(DailyExpensesDetailsActivity.this);
        etVisitedLocation = (AutoCompleteTextView) findViewById(R.id.etVisitedLocation);
        etVisitedLocation.setAdapter(new DailyExpensesDetailsActivity.GooglePlacesAutocompleteAdapter(this, R.layout.address_list_item));
        etDate = (EditText) findViewById(R.id.etDE_Date);
        etConveyanceAmount = (EditText) findViewById(R.id.etConveyanceAmount);
        etConveyanceAmountA = (EditText) findViewById(R.id.etConveyanceAmountAuto);
        etTravellingAmout = (EditText) findViewById(R.id.etTravelingAmount);
        etPetrolAmount = (EditText) findViewById(R.id.etPetrolAmount);
        etLodgingAmount = (EditText) findViewById(R.id.etLBAmount);
        etMobileAmount = (EditText) findViewById(R.id.etMobileAmount);
        etFoodAmount = (EditText) findViewById(R.id.etFoodAmount);
        etMiscAmount = (EditText) findViewById(R.id.etMiscAmount);
        etOtherAmount = (EditText) findViewById(R.id.etOtherAmount);
        etOtherExpense = (EditText) findViewById(R.id.etOtherExpense);
        etRemarks = (EditText) findViewById(R.id.etRemarks);
        etTotal = (EditText) findViewById(R.id.etTotal);
        etAdvanced = (EditText) findViewById(R.id.etAdvance);
        //  etAdvanced.setText("0");
        SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
        Date date = new Date();
        etDate.setText(format.format(date));
        etAmounts = new EditText[]{etConveyanceAmount, etConveyanceAmountA, etTravellingAmout, etPetrolAmount, etLodgingAmount, etMobileAmount, etFoodAmount, etMiscAmount, etOtherAmount};
        etList = new ArrayList<>();
        etList.add(etConveyanceAmount);
        etList.add(etConveyanceAmountA);
        etList.add(etTravellingAmout);
        etList.add(etPetrolAmount);
        etList.add(etLodgingAmount);
        etList.add(etMobileAmount);
        etList.add(etFoodAmount);
        etList.add(etMiscAmount);
        etList.add(etOtherAmount);
        cbConveyance = (CheckBox) findViewById(R.id.cbConveyance);
        cbConveyanceA = (CheckBox) findViewById(R.id.cbConveyanceAuto);
        cbPetrol = (CheckBox) findViewById(R.id.cbPetrol);
        cbTravelling = (CheckBox) findViewById(R.id.cbTraveling);
        cbLodging = (CheckBox) findViewById(R.id.cbLB);
        cbMobile = (CheckBox) findViewById(R.id.cbMobile);
        cbFood = (CheckBox) findViewById(R.id.cbFood);
        cbMisc = (CheckBox) findViewById(R.id.cbMisc);
        cbOther = (CheckBox) findViewById(R.id.cbOther);

        icAuto = (ImageView) findViewById(R.id.ivconauto);
        icBus = (ImageView) findViewById(R.id.ivconbus);
        iclb = (ImageView) findViewById(R.id.ivlb);
        icMisc = (ImageView) findViewById(R.id.ivmisc);
        icMobile = (ImageView) findViewById(R.id.ivmobile);
        icpetrol = (ImageView)findViewById(R.id.ivpetrol);
        icSnacks = (ImageView)findViewById(R.id.ivsnacks);
        icTravel = (ImageView)findViewById(R.id.ivcontravel);

        cbList = new ArrayList<>();
        cbList.add(cbConveyance);
        cbList.add(cbConveyanceA);
        cbList.add(cbTravelling);
        cbList.add(cbPetrol);
        cbList.add(cbLodging);
        cbList.add(cbMobile);
        cbList.add(cbFood);
        cbList.add(cbMisc);
        //cbList.add(cbOther);
        cbPoeConveyance = (Switch) findViewById(R.id.cbPoeConveyance);
//        cbPoeConveyanceA = (Switch)findViewById(R.id.cbPoeConveyanceAuto);
        cbPoePetrol = (Switch) findViewById(R.id.cbPoePetrol);
        cbPoeTravelling = (Switch) findViewById(R.id.cbPoeTravelling);
        cbPoeLodging = (Switch) findViewById(R.id.cbPoeLB);
        cbPoeMobile = (Switch) findViewById(R.id.cbPoeMobile);
        cbPoeFood = (Switch) findViewById(R.id.cbPoeSnacks);
        cbPoeMisc = (Switch) findViewById(R.id.cbPoeMisc);
        cbPoeOther = (Switch) findViewById(R.id.cbPoeOther);
        cbPoeList = new ArrayList<>();
        cbPoeList.add(cbPoeConveyance);
        cbPoeList.add(cbPoeTravelling);
        cbPoeList.add(cbPoePetrol);
        cbPoeList.add(cbPoeLodging);
        cbPoeList.add(cbPoeMobile);
        cbPoeList.add(cbPoeFood);
        cbPoeList.add(cbPoeMisc);
        cbPoeList.add(cbPoeOther);

    }

    /**
     * location Api which give AutoSuggestion
     *
     * @param input
     * @return
     */
    public ArrayList<LocalPlaces> autocomplete(String input) {
        //ArrayList<String> resultList = null;
        ArrayList<LocalPlaces> places = null;
        LocalPlaces place;
        HttpURLConnection conn = null;
        StringBuilder jsonResults = new StringBuilder();
        try {
            StringBuilder sb = new StringBuilder(PLACES_API_BASE + TYPE_AUTOCOMPLETE + OUT_JSON);
            sb.append("?key=" + API_KEY);
            //sb.append("&components=country:in");
            sb.append("&input=").append(URLEncoder.encode(input, "utf8"));
            URL url = new URL(sb.toString());
            conn = (HttpURLConnection) url.openConnection();
            InputStreamReader in = new InputStreamReader(conn.getInputStream());
            // Load the results into a StringBuilder
            int read;
            char[] buff = new char[1024];
            while ((read = in.read(buff)) != -1) {
                jsonResults.append(buff, 0, read);
            }
        } catch (IOException e) {
            //showInfoDialog("Error","Some error occurred!");
            // return resultList;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        try {
            // Create a JSON object hierarchy from the results
            JSONObject jsonObj = new JSONObject(jsonResults.toString());
            JSONArray predsJsonArray = jsonObj.getJSONArray("predictions");
            // Extract the Place descriptions from the results
            //resultList = new ArrayList<String>(predsJsonArray.length());
            places = new ArrayList<>(predsJsonArray.length());
            for (int i = 0; i < predsJsonArray.length(); i++) {
                place = new LocalPlaces();
                place.setDescription(predsJsonArray.getJSONObject(i).getString("description"));
                place.setPlaceID(predsJsonArray.getJSONObject(i).getString("place_id"));
                places.add(place);
                //resultList.add(predsJsonArray.getJSONObject(i).getString("description"));
            }
        } catch (JSONException e) {
            showInfoDialog("Error", "Some error occurred!");
            e.printStackTrace();
        }
        return places;
        //return resultList;
    }

    class GooglePlacesAutocompleteAdapter extends ArrayAdapter implements Filterable {
        private ArrayList<LocalPlaces> resultList;

        public GooglePlacesAutocompleteAdapter(Context context, int textViewResourceId) {
            super(context, textViewResourceId);
        }

        @Override
        public int getCount() {
            return resultList.size();
        }

        @Override
        public String getItem(int index) {
            gPlaceId = resultList.get(index).getPlaceID();
            return resultList.get(index).getDescription();
        }

        @Override
        public Filter getFilter() {
            Filter filter = new Filter() {
                @Override
                protected FilterResults performFiltering(CharSequence constraint) {
                    FilterResults filterResults = new FilterResults();
                    if (constraint != null) {
                        // Retrieve the autocomplete results.
                        resultList = autocomplete(constraint.toString());
                        // Assign the data to the FilterResults
                        ArrayList<String> descriptionList = new ArrayList<>();
                        if (resultList != null) {
                            for (int i = 0; i < resultList.size(); i++) {
                                descriptionList.add(resultList.get(i).getDescription());
                            }
                            filterResults.values = descriptionList;
                            filterResults.count = resultList.size();
                        }
                    }
                    return filterResults;
                }

                @Override
                protected void publishResults(CharSequence constraint, FilterResults results) {
                    if (results != null && results.count > 0) {
                        notifyDataSetChanged();
                    } else {
                        notifyDataSetInvalidated();
                    }
                }
            };
            return filter;
        }
    }

    /**
     * POJO class for places
     */
    class LocalPlaces {
        String description, placeID;

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getPlaceID() {
            return placeID;
        }

        public void setPlaceID(String placeID) {
            this.placeID = placeID;
        }
    }

    /**
     * Web Service which allows you to select past 7 days on those user can Add entry
     */
    public static void invokeBackDatedWebService() {
//        dialogManager.showDialog();
        RequestParams params = new RequestParams();
        params.put("", "");
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.get(Constants.API_ALLOWED_BACKDATED, params, new JsonHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
//                dialogManager.hideDialog();
//                showInfoDialog("Error", "Some error occurred.");
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable,
                                  JSONObject errorResponse) {
//                dialogManager.hideDialog();
//                showInfoDialog("Error", "Some error occurred.");
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
//                dialogManager.hideDialog();
                try {
                    BackdateDays days = new BackdateDays();
                    days.setCompliant(response.getString("complaint"));
                    days.setDailyExpenses(response.getString("dailyexpenses"));
                    days.setOutdoor(response.getString("outdoor"));
                    days.setOrderBooking(response.getString("orderbooking"));
                    days.setProductQuery(response.getString("productquery"));
                    days.setBackdateDays(days);
                    outdoor = Integer.parseInt(days.getOutdoor());
                    orderbooking = Integer.parseInt(days.getOrderBooking());
                    dailyexpenses = Integer.parseInt(days.getCompliant());
                    productquery = Integer.parseInt(days.getProductQuery());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void displayExpenseDetails(final String sr_no) {
        dialogManager = new ProgressDialogManager(DailyExpensesDetailsActivity.this);
        LoginSessionManager loginSessionManager = new LoginSessionManager(DailyExpensesDetailsActivity.this);
        String userId = loginSessionManager.getUserId();
        RequestParams params = new RequestParams();
        final DatabaseHandler handler = new DatabaseHandler(DailyExpensesDetailsActivity.this);
        params.put("user_id", userId);
        AsyncHttpClient httpClient = new AsyncHttpClient();
        httpClient.setTimeout(30000);
        httpClient.setMaxRetriesAndTimeout(3, 2000);
        dialogManager.showDialog();
        httpClient.get(DailyExpensesDetailsActivity.this, Constants.GET_ALL_DAILY_EXPENSES, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                try {
                    disableAll();
                        for (int i = 0; i < response.length(); i++) {

                            if(response.getJSONObject(i).getString("sr_no").equalsIgnoreCase(sr_no))
                            {

                            //Set the data in the edit texts
                            etVisitedLocation.setText(response.getJSONObject(i).getString("visited_locaion"));
                            etDate.setText(response.getJSONObject(i).getString("date"));
                            if (!response.getJSONObject(i).getString("conveyance_amount").equalsIgnoreCase("0")) {
                                cbConveyance.setChecked(true);
                                etConveyanceAmount.setVisibility(VISIBLE);
                                etConveyanceAmount.setText(response.getJSONObject(i).getString("conveyance_amount"));
                                cbPoeConveyance.setVisibility(VISIBLE);
                                cbPoeConveyance.setChecked(true);
                                if (Boolean.parseBoolean(response.getJSONObject(i).getString("conveyance_poe"))) {
                                    cbPoeConveyance.setVisibility(VISIBLE);
                                    cbPoeConveyance.setChecked(true);
                                    icBus.setVisibility(VISIBLE);
                                    Picasso.with(mContext).load(response.getJSONObject(i).getString("conveyance_poe_image"))
                                            .resize(50, 50)
                                            .centerCrop()
                                            .into(icBus);
                                } else {
                                    cbPoeConveyance.setVisibility(VISIBLE);
                                    cbPoeConveyance.setChecked(false);
                                }
                            }
                            if (!response.getJSONObject(i).getString("conveyance2_amount").equalsIgnoreCase("0")) {
                                cbConveyanceA.setChecked(true);
                                etConveyanceAmountA.setVisibility(VISIBLE);
                                etConveyanceAmountA.setText(response.getJSONObject(i).getString("conveyance2_amount"));
                                if (Boolean.parseBoolean(response.getJSONObject(i).getString("conveyance2_poe"))) {
                                    cbConveyanceA.setChecked(true);
                                    etConveyanceAmountA.setVisibility(VISIBLE);
                                    icAuto.setVisibility(VISIBLE);
                                    Picasso.with(mContext).load(response.getJSONObject(i).getString("conveyance2_poe_image"))
                                            .resize(50, 50)
                                            .centerCrop()
                                            .into(icAuto);
                                } else {
                                    etConveyanceAmountA.setVisibility(VISIBLE);
                                    cbConveyanceA.setChecked(false);
                                }
                            }
                            if (!response.getJSONObject(i).getString("travelling_amount").equalsIgnoreCase("0")) {
                                cbTravelling.setChecked(true);
                                etTravellingAmout.setVisibility(VISIBLE);
                                etTravellingAmout.setText(response.getJSONObject(i).getString("travelling_amount"));
                                cbPoeTravelling.setVisibility(VISIBLE);
                                cbPoeTravelling.setChecked(true);
                                if (Boolean.parseBoolean(response.getJSONObject(i).getString("travelling_poe"))) {
                                    cbPoeTravelling.setVisibility(VISIBLE);
                                    cbPoeTravelling.setChecked(true);
                                    icTravel.setVisibility(VISIBLE);
                                    Picasso.with(mContext).load(response.getJSONObject(i).getString("travelling_poe_image"))
                                            .resize(50, 50)
                                            .centerCrop()
                                            .into(icTravel);
                                } else {
                                    cbPoeTravelling.setVisibility(VISIBLE);
                                    cbPoeTravelling.setChecked(false);
                                }
                            }
                            if (!response.getJSONObject(i).getString("petrol_amount").equalsIgnoreCase("0")) {
                                cbPetrol.setChecked(true);
                                etPetrolAmount.setVisibility(VISIBLE);
                                etPetrolAmount.setText(response.getJSONObject(i).getString("petrol_amount"));
                                if (Boolean.parseBoolean(response.getJSONObject(i).getString("petrol_poe"))) {
                                    cbPoePetrol.setVisibility(VISIBLE);
                                    cbPoePetrol.setChecked(true);
                                    icpetrol.setVisibility(VISIBLE);
                                    Picasso.with(mContext).load(response.getJSONObject(i).getString(("petrol_poe_image")))
                                            .resize(50, 50)
                                            .centerCrop()
                                            .into(icpetrol);
                                } else {
                                    cbPoePetrol.setVisibility(VISIBLE);
                                    cbPoeTravelling.setChecked(false);

                                }
                            }
                            if (!response.getJSONObject(i).getString("lb_amount").equalsIgnoreCase("0")) {
                                cbLodging.setChecked(true);
                                etLodgingAmount.setVisibility(VISIBLE);
                                etLodgingAmount.setText(response.getJSONObject(i).getString("lb_amount"));
                                if (Boolean.parseBoolean(response.getJSONObject(i).getString("lb_poe"))) {
                                    cbPoeLodging.setVisibility(VISIBLE);
                                    cbPoeLodging.setChecked(true);
                                    iclb.setVisibility(VISIBLE);
                                    Picasso.with(mContext).load(response.getJSONObject(i).getString("lb_poe_image"))
                                            .resize(50, 50)
                                            .centerCrop()
                                            .into(iclb);
                                } else {
                                    cbPoeLodging.setVisibility(VISIBLE);
                                    cbPoeLodging.setChecked(false);
                                }
                            }
                            if (!response.getJSONObject(i).getString("mobile_amount").equalsIgnoreCase("0")) {
                                cbMobile.setChecked(true);
                                etMobileAmount.setVisibility(VISIBLE);
                                etMobileAmount.setText(response.getJSONObject(i).getString("mobile_amount"));
                                if (Boolean.parseBoolean(response.getJSONObject(i).getString("mobile_poe"))) {
                                    cbPoeMobile.setVisibility(VISIBLE);
                                    cbPoeMobile.setChecked(true);
                                    icMobile.setVisibility(VISIBLE);
                                    Picasso.with(mContext).load(response.getJSONObject(i).getString("mobile_poe_image"))
                                            .resize(50, 50)
                                            .centerCrop()
                                            .into(icMobile);
                                } else {
                                    cbPoeMobile.setVisibility(VISIBLE);
                                    cbPoeMobile.setChecked(false);
                                }
                            }
                            if (!response.getJSONObject(i).getString("food_amount").equalsIgnoreCase("0")) {
                                cbFood.setChecked(true);
                                etFoodAmount.setVisibility(VISIBLE);
                                etFoodAmount.setText(response.getJSONObject(i).getString("food_amount"));
                                if (Boolean.parseBoolean(response.getJSONObject(i).getString("food_poe"))) {
                                    cbPoeFood.setVisibility(VISIBLE);
                                    cbPoeFood.setChecked(true);
                                    icSnacks.setVisibility(VISIBLE);
                                    Picasso.with(mContext).load(response.getJSONObject(i).getString("food_poe_image"))
                                            .resize(50, 50)
                                            .centerCrop()
                                            .into(icSnacks);
                                } else {
                                    cbPoeFood.setVisibility(VISIBLE);
                                    cbPoeFood.setChecked(false);
                                }
                            }
                            if (!response.getJSONObject(i).getString("misc_amount").equalsIgnoreCase("0")) {
                                cbMisc.setChecked(true);
                                etMiscAmount.setVisibility(VISIBLE);
                                etMiscAmount.setText(response.getJSONObject(i).getString("misc_amount"));
                                if (Boolean.parseBoolean(response.getJSONObject(i).getString("misc_poe"))) {
                                    cbPoeMisc.setVisibility(VISIBLE);
                                    cbPoeMisc.setChecked(true);
                                    icMisc.setVisibility(VISIBLE);
                                    Picasso.with(mContext).load(response.getJSONObject(i).getString("misc_poe_image"))
                                            .resize(50, 50)
                                            .centerCrop()
                                            .into(icMisc);
                                } else {
                                    cbPoeMisc.setVisibility(View.GONE);
                                    cbPoeMisc.setChecked(false);
                                }
                            }
                            if (!response.getJSONObject(i).getString("total").equalsIgnoreCase("0")) {
                                etTotal.setText(response.getJSONObject(i).getString("total"));
                            }
                            if (!response.getJSONObject(i).getString("remark").equalsIgnoreCase("null")) {
                                etRemarks.setText(response.getJSONObject(i).getString("remark"));
                            } else {
                                etRemarks.setText("");
                            }


                        }
                    }
                    dialogManager.hideDialog();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
               // syncFinishedListener.onSuccess();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                dialogManager.hideDialog();
               // syncFinishedListener.onFailure();
            }
        });
    }

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        //Find the currently focused view, so we can grab the correct window token from it.
        View view = activity.getCurrentFocus();
        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}