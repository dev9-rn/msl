package com.scube.msl.network;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Environment;
import android.util.Log;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.BuildConfig;
import com.scube.msl.OnFetchAllComplaintsListener;
import com.scube.msl.activities.OutdoorEntryList;
import com.scube.msl.pojos.BoxCapacity;
import com.scube.msl.pojos.DailyExpense;
import com.scube.msl.pojos.OutdoorEntry;
import com.scube.msl.pojos.ProductAttributes;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.CustomProgressDialog;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.MyFileUtils;
import com.scube.msl.utils.ProgressDialogManager;

import org.apache.commons.io.FileUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

import cz.msebera.android.httpclient.Header;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okio.Buffer;

import static com.scube.msl.utils.Constants.NEW_COMPLAINTS_URL;

/**
 * Connector class to implement runRequest
 */
public class Connector {
    public Context context;
    public String userId;
    public Bitmap imagebitmap;
    ProgressDialogManager dialogManager;
    private ConnectionCompleteListener listener;
    private ReferenceFetchedListener referenceFetchedListener;
    private ReferenceIdAndOrderIdFetechedListener referenceAndOrderIdFetechedListener;
    private EntrySyncFinishedListener syncFinishedListener;
    private DocumentSyncFinishedListener documentSyncFinishedListener;
    private QuotationSyncFinishedListener quotationSyncFinishedListener;
    private ArrayList<BoxCapacity> boxCapacities = new ArrayList<>();
    OutdoorEntryList outdoorEntryList;
//    Class<ComplaintListActivity> complaintListActivity;

    public Connector(Context context) {
        this.context = context;
        dialogManager = new ProgressDialogManager(context);
//        outdoorEntryList = new OutdoorEntryList();
//        complaintListActivity = ComplaintListActivity.class;
    }

    public void setQuotationSyncFinishedListener(QuotationSyncFinishedListener quotationSyncFinishedListener) {
        this.quotationSyncFinishedListener = quotationSyncFinishedListener;
    }

    public void setConnectionCompleteListener(ConnectionCompleteListener listener) {
        this.listener = listener;
    }

    public void setReferenceFetchedListener(ReferenceFetchedListener referenceFetchedListener) {
        this.referenceFetchedListener = referenceFetchedListener;
    }

    public void setReferenceAndOrderIdFetechedListener(ReferenceIdAndOrderIdFetechedListener referenceAndOrderIdFetechedListener) {
        this.referenceAndOrderIdFetechedListener = referenceAndOrderIdFetechedListener;
    }

    public void setSyncFinishedListener(EntrySyncFinishedListener syncFinishedListener) {
        this.syncFinishedListener = syncFinishedListener;
    }

    /**
     * web Service for getting query id
     *
     * @param userId   logged in userId
     * @param userName logged in username
     */
    public void getQueryId(String userId, String userName) {
        RequestParams params = new RequestParams();
        params.add("sales_person_id", userId);
        params.add("user_name", userName);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        client.setResponseTimeout(30000);
        client.get(Constants.QUERY_ID_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getBoolean("status")) {
                        referenceFetchedListener.onSuccess(response.getString("query_id"));
                    } else {
                        referenceFetchedListener.onFailure();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                referenceFetchedListener.onFailure();
                //Toast.makeText(context, "Unable to retrieve DailyExpense ID. Generating random.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                referenceFetchedListener.onFailure();
                //Toast.makeText(context, "Unable to retrieve DailyExpense ID. Generating random.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * getAllQueriesFromCloud web service for getting all queries from server
     * @param userId
     * @param listener
     */
    public void getAllQueriesFromCloud(String userId, final OnFetchAllComplaintsListener listener) {
        RequestParams params = new RequestParams();
        params.add("sales_person_id", userId);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        client.setResponseTimeout(30000);
        client.get(Constants.GET_ALL_QUERIES_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                try {
                    if (response != null && response.length() > 0) {
                        new DatabaseHandler(context).deleteAllQueries();
                        for (int i = 0; i < response.length(); i++) {
                            createQueryHashMapAndSaveToLocalDB((JSONObject) response.get(i));
                        }
                        listener.onAllQueriesFetched();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                listener.onFailure();
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                listener.onFailure();
                //Toast.makeText(context, "Unable to retrieve DailyExpense ID. Generating random.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Web Service to syncing Daily Expenses
     */
    public void syncDailyExpenses() {
        dialogManager = new ProgressDialogManager(context);
        LoginSessionManager loginSessionManager = new LoginSessionManager(context);
        String userId = loginSessionManager.getUserId();
        RequestParams params = new RequestParams();
        final DatabaseHandler handler = new DatabaseHandler(context);
        params.put("user_id", userId);
        AsyncHttpClient httpClient = new AsyncHttpClient();
        httpClient.setTimeout(30000);
        httpClient.setMaxRetriesAndTimeout(3, 2000);
        dialogManager.showDialog();
        httpClient.get(context, Constants.GET_ALL_DAILY_EXPENSES, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                try {
                    if (response.length() <= 0) {
                        Toast.makeText(context, "You haven't made any entries yet!", Toast.LENGTH_LONG).show();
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
                            handler.insertDailyExpenses(dailyExpense);
                        }
                    }
                    dialogManager.hideDialog();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                syncFinishedListener.onSuccess();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                dialogManager.hideDialog();
                syncFinishedListener.onFailure();
            }
        });
    }

    DailyExpense newDailyExpense;
    CustomProgressDialog customProgressDialog;

    /**
     * AsyncTask for conveyance bus
     */
    public class sendConvFileAsync extends AsyncTask<Void, Integer, String> {
        @Override
        protected void onPreExecute() {
//            customProgressDialog = new CustomProgressDialog();
//            customProgressDialog.showDialog();
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(Void... voids) {
            if (newDailyExpense != null) {
                invokeConveyanceBusWebService(newDailyExpense);
            } else {
                Log.e("Async", "Null");
            }
            return null;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
//            customProgressDialog.hideDialog();
        }
    }

    /**
     * Web Service for invoking Conveyance Bus Ervice
     *
     * @param dailyExpense
     * @return
     */
    private String invokeConveyanceBusWebService(DailyExpense dailyExpense) {
        Log.e("Async", "Hit");
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        LoginSessionManager loginSessionManager = new LoginSessionManager(context);
        MultipartBody.Builder builder = new MultipartBody.Builder();
        builder.setType(MultipartBody.FORM);
        RequestBody requestBody = null;
        File file = null;
        MediaType MEDIA_TYPE_IMG;
        try {
            if (dailyExpense.getConveyance_poe_imageBUS() != null) {
                file = dailyExpense.getConveyance_poe_imageBUS();
                MEDIA_TYPE_IMG = MediaType.parse(MyFileUtils.getExtension(dailyExpense.getConveyance_poe_imageBUS().getPath()).endsWith("png") ? "image/png" : "image/jpeg");
                requestBody = RequestBody.create(MEDIA_TYPE_IMG, file);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (file != null && dailyExpense.isConveyancePoeBUS()) {
            builder.addFormDataPart("conveyance_poe_image", file.getName(), requestBody);
        }
        if (dailyExpense.getConveyance_poe_imageAUTO() != null && dailyExpense.isConveyancePoeAUTO()) {
            file = dailyExpense.getConveyance_poe_imageAUTO();
            MEDIA_TYPE_IMG = MediaType.parse(MyFileUtils.getExtension(dailyExpense.getConveyance_poe_imageAUTO().getPath()).endsWith("png") ? "image/png" : "image/jpeg");
            requestBody = RequestBody.create(MEDIA_TYPE_IMG, file);
            builder.addFormDataPart("conveyance2_poe_image", file.getName(), requestBody);
        }
        if (dailyExpense.getTravelling_poe_image() != null && dailyExpense.isTravellingPoe()) {
            file = dailyExpense.getTravelling_poe_image();
            MEDIA_TYPE_IMG = MediaType.parse(MyFileUtils.getExtension(dailyExpense.getTravelling_poe_image().getPath()).endsWith("png") ? "image/png" : "image/jpeg");
            requestBody = RequestBody.create(MEDIA_TYPE_IMG, file);
            builder.addFormDataPart("travelling_poe_image", file.getName(), requestBody);
        }
        if (dailyExpense.getPetrol_Poe_image() != null && dailyExpense.isPetrolPoe()) {
            file = dailyExpense.getPetrol_Poe_image();
            MEDIA_TYPE_IMG = MediaType.parse(MyFileUtils.getExtension(dailyExpense.getPetrol_Poe_image().getPath()).endsWith("png") ? "image/png" : "image/jpeg");
            requestBody = RequestBody.create(MEDIA_TYPE_IMG, file);
            builder.addFormDataPart("petrol_poe_image", file.getName(), requestBody);
        }
        if (dailyExpense.getLb_poe_image() != null && dailyExpense.isLbPoe()) {
            file = dailyExpense.getLb_poe_image();
            MEDIA_TYPE_IMG = MediaType.parse(MyFileUtils.getExtension(dailyExpense.getLb_poe_image().getPath()).endsWith("png") ? "image/png" : "image/jpeg");
            requestBody = RequestBody.create(MEDIA_TYPE_IMG, file);
            builder.addFormDataPart("lb_poe_image", file.getName(), requestBody);
        }
        if (dailyExpense.getMobile_poe_image() != null && dailyExpense.isMobilePoe()) {
            file = dailyExpense.getMobile_poe_image();
            MEDIA_TYPE_IMG = MediaType.parse(MyFileUtils.getExtension(dailyExpense.getMobile_poe_image().getPath()).endsWith("png") ? "image/png" : "image/jpeg");
            requestBody = RequestBody.create(MEDIA_TYPE_IMG, file);
            builder.addFormDataPart("mobile_poe_image", file.getName(), requestBody);
        }
        if (dailyExpense.getFood_poe_image() != null && dailyExpense.isFoodPoe()) {
            file = dailyExpense.getFood_poe_image();
            MEDIA_TYPE_IMG = MediaType.parse(MyFileUtils.getExtension(dailyExpense.getFood_poe_image().getPath()).endsWith("png") ? "image/png" : "image/jpeg");
            requestBody = RequestBody.create(MEDIA_TYPE_IMG, file);
            builder.addFormDataPart("food_poe_image", file.getName(), requestBody);
        }
        if (dailyExpense.getMisc_poe_image() != null && dailyExpense.isMiscPoe()) {
            file = dailyExpense.getMisc_poe_image();
            MEDIA_TYPE_IMG = MediaType.parse(MyFileUtils.getExtension(dailyExpense.getMisc_poe_image().getPath()).endsWith("png") ? "image/png" : "image/jpeg");
            requestBody = RequestBody.create(MEDIA_TYPE_IMG, file);
            builder.addFormDataPart("misc_poe_image", file.getName(), requestBody);
        }
        builder.addFormDataPart("user_id", new LoginSessionManager(context).getUserId());
        builder.addFormDataPart("user_name", dailyExpense.getUserName());
        builder.addFormDataPart("visited_location", dailyExpense.getVisitedLocation());
        builder.addFormDataPart("date", dailyExpense.getDate());
        builder.addFormDataPart("advanced", dailyExpense.getAdvanced());
        builder.addFormDataPart("total", dailyExpense.getTotal());
        builder.addFormDataPart("remark", dailyExpense.getRemark());
        builder.addFormDataPart("conveyance_amount", dailyExpense.getConveyanceAmount());
        builder.addFormDataPart("conveyance2_amount", dailyExpense.getConveyanceAmount2());
        builder.addFormDataPart("conveyance_poe", String.valueOf(dailyExpense.isConveyancePoeBUS()));
        builder.addFormDataPart("conveyance2_poe", String.valueOf(dailyExpense.isConveyancePoeAUTO()));
        builder.addFormDataPart("travelling_amount", dailyExpense.getTravellingAmount());
        builder.addFormDataPart("travelling_poe", String.valueOf(dailyExpense.isTravellingPoe()));
        builder.addFormDataPart("petrol_amount", dailyExpense.getPetrolAmount());
        builder.addFormDataPart("petrol_poe", String.valueOf(dailyExpense.isPetrolPoe()));
        builder.addFormDataPart("lb_amount", dailyExpense.getLbAmount());
        builder.addFormDataPart("lb_poe", String.valueOf(dailyExpense.isLbPoe()));
        builder.addFormDataPart("mobile_amount", dailyExpense.getMobileAmount());
        builder.addFormDataPart("mobile_poe", String.valueOf(dailyExpense.isMobilePoe()));
        builder.addFormDataPart("food_amount", dailyExpense.getFoodAmount());
        builder.addFormDataPart("food_poe", String.valueOf(dailyExpense.isFoodPoe()));
        builder.addFormDataPart("misc_amount", dailyExpense.getMiscAmount());
        builder.addFormDataPart("misc_poe", String.valueOf(dailyExpense.isMiscPoe()));
        builder.addFormDataPart("other_amount", dailyExpense.getOtherAmount());
        builder.addFormDataPart("other_poe", String.valueOf(dailyExpense.isOtherPoe()));
        builder.addFormDataPart("other_expense", dailyExpense.getOtherExpenses());
        builder.addFormDataPart("version", BuildConfig.VERSION_NAME);
        Log.e("Params", builder.toString());
        RequestBody finalRequestBody = builder.build();
        Request request;
        request = new Request.Builder()
                .url(Constants.INSERT_DAILY_EXPENSES)
                .post(finalRequestBody)
                .build();
        okhttp3.Response response = null;
        Log.e("OkHttp params", bodyToString(request));
        try {
            response = client.newCall(request).execute();
            response.body();
            Log.e("Upload Response all bus", response.body().toString());
//            context.startActivity(new Intent(context, DailyExpensesList.class));
            return response.body().string();
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("Upload Response", "Exception 1");
            return null;
        }
    }

    /**
     * Conversion Of Request To String
     * @param request
     * @return
     */
    private static String bodyToString(final Request request) {
        try {
            final Request copy = request.newBuilder().build();
            final Buffer buffer = new Buffer();
            copy.body().writeTo(buffer);
            return buffer.readUtf8();
        } catch (final IOException e) {
            return "did not work";
        }
    }

    String fileKeyConB, fileKeyConA;

    /**
     * Executing background asyncTask for new expense
     * @param dailyExpense
     * @param key
     * @return
     */
    public String newDailyExpenseBus(DailyExpense dailyExpense, String key) {
        fileKeyConB = key;
        newDailyExpense = dailyExpense;
        new sendConvFileAsync().execute();
        return "";
    }

    /**
     * CreateQueryHashMapAndSaveToLocalDB will save data in to database
     * @param singleQuery
     * @throws JSONException
     */
    private void createQueryHashMapAndSaveToLocalDB(JSONObject singleQuery) throws JSONException {
        HashMap<String, Object> queryHashMap = new HashMap<>();
        queryHashMap.put("sales_person_name", singleQuery.getString("sales_person_name"));
        queryHashMap.put("sales_person_id", singleQuery.getString("sales_person_id"));
        queryHashMap.put("query_id", singleQuery.getString("query_id"));
        queryHashMap.put("customer_name", singleQuery.getString("customer_name"));
        queryHashMap.put("customer_id", singleQuery.getString("customer_id"));
        queryHashMap.put("customer_email", singleQuery.getString("customer_email"));
        queryHashMap.put("customer_number", singleQuery.getString("customer_number"));
        queryHashMap.put("query_details", singleQuery.getString("query_details"));
        queryHashMap.put("entry_date", singleQuery.getString("entry_date"));
        queryHashMap.put("image_url", singleQuery.getString("image_url"));
        queryHashMap.put("product_application", singleQuery.getString("product_application"));
        queryHashMap.put("sample_collected", Integer.parseInt(singleQuery.getString("sample_collected")));
        queryHashMap.put("requirement", singleQuery.getString("requirement"));
        queryHashMap.put("present_supplier_name", singleQuery.getString("present_supplier_name"));
        queryHashMap.put("recommended_action", singleQuery.getString("recommended_action"));
        queryHashMap.put("priority", singleQuery.getString("priority"));
        queryHashMap.put("remarks", singleQuery.getString("remarks"));
        queryHashMap.put("status", singleQuery.getString("status"));
        queryHashMap.put("action_taken", singleQuery.getString("action_taken"));
        queryHashMap.put("attachment", singleQuery.getString("attachment"));
        queryHashMap.put("date_updated", singleQuery.getString("date_updated"));
        DatabaseHandler handler = new DatabaseHandler(context);
        handler.insertQueryToLocalDB(queryHashMap);
    }

    /**
     * Web Service to get Complaint Id
     *
     * @param userId   LoggedIn User id
     * @param userName LoggedIn UserName
     */
    public void getComplaintId(String userId, String userName) {
        RequestParams params = new RequestParams();
        params.add("sales_person_id", userId);
        params.add("user_name", userName);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        client.setResponseTimeout(30000);
        client.get(Constants.COMPLAINTS_ID_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getBoolean("status")) {
                        referenceFetchedListener.onSuccess(response.getString("complaint_id"));
                    } else {
                        referenceFetchedListener.onFailure();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                referenceFetchedListener.onFailure();
                //Toast.makeText(context, "Unable to retrieve DailyExpense ID. Generating random.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                referenceFetchedListener.onFailure();
                //Toast.makeText(context, "Unable to retrieve DailyExpense ID. Generating random.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Web Service To send outdoor entry data over server
     * @param entry object class for accessing properties
     */
    public void insertOutDoorEntry(OutdoorEntry entry) {
        RequestParams params = new RequestParams();
        params.put("entryId", entry.getEntryId());
        params.put("userId", new LoginSessionManager(context).getUserId());
        params.put("customerName", entry.getCustomerCompanyName());
        params.put("location", entry.getLocation());
        params.put("contact_person", entry.getContactPerson());
        params.put("cp_email", entry.getEmailId());
        params.put("designation", entry.getDesignation() != null ? entry.getDesignation() : "");
        params.put("cp_number", entry.getContactNumber()/* != null ? entry.getContactNumber() : ""*/);
        params.put("product_recommended", entry.getProduct());
        params.put("expected_volume", entry.getVolume());
        params.put("potential_volume", entry.getPotentialVolume());
        params.put("mom", entry.getMom());
        params.put("date", entry.getDate());

        params.put("category", entry.getQuantityCategory());
        params.put("payment_category", entry.getPaymentCategory());
        params.put("type_of_business", entry.getTypeOfBusiness());
        params.put("entry_status", entry.getEntryStatus());
        params.put("version", BuildConfig.VERSION_NAME);
        try {
            params.put("clatitude", entry.getcLatitude());
            params.put("clongitude", entry.getcLongitude());

           // params.put("latitude", entry.getLatitude());
            params.put("latitude", "");
           // params.put("longitude", entry.getLongitude());
            params.put("longitude", "");
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (entry.getFilePath() == null)
            params.put("file", "null");
        else {
            try {
                params.put("file", new File(entry.getFilePath()));
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                params.put("file", "null");
            }
        }
        runRequest(params, Constants.OUTDOOR_ENTRY_URL);
    }

    /**
     * web service to get all complaints from cloud
     *
     * @param userId   LoggedIn User id
     * @param listener
     */
    public void getAllComplaintsFromCloud(String userId, final OnFetchAllComplaintsListener listener) {
        RequestParams params = new RequestParams();
        params.add("sales_person_id", userId);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        client.setResponseTimeout(30000);
        client.get(Constants.GET_ALL_COMPLAINTS_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                try {
                    if (response != null && response.length() > 0) {
                        new DatabaseHandler(context).deleteAllComplaints();
                        for (int i = 0; i < response.length(); i++) {
                            createHashMapAndSaveToLocalDB((JSONObject) response.get(i));
                        }
                        listener.onAllComplaintsFetched();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                listener.onFailure();
                //Toast.makeText(context, "Unable to retrieve DailyExpense ID. Generating random.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                listener.onFailure();
                //Toast.makeText(context, "Unable to retrieve DailyExpense ID. Generating random.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Web service for fetching capacity of box
     */
    public void getBoxCapacity() {
        dialogManager = new ProgressDialogManager(context);
        RequestParams params = new RequestParams();
        AsyncHttpClient httpClient = new AsyncHttpClient();
        httpClient.setTimeout(30000);
        httpClient.setMaxRetriesAndTimeout(3, 2000);
        dialogManager.showDialog();
        httpClient.get(context, Constants.GET_BOX_CAPACITY, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                dialogManager.hideDialog();
                try {
                    if (response.length() <= 0) {
                        Toast.makeText(context, "You haven't made any entries yet!", Toast.LENGTH_LONG).show();
                    } else {
                        BoxCapacity boxCapacity = new BoxCapacity();
                        JSONObject pcs1 = response.getJSONObject("20 PCs");
                        JSONObject pcs2 = response.getJSONObject("16 PCs");
                        JSONObject greaseJsonObject20 = pcs1.getJSONObject("grease");
                        JSONObject oilJsonObject20 = pcs1.getJSONObject("oil");
                        boxCapacity.setPcs20greaseValue1(greaseJsonObject20.getString("1"));
                        boxCapacity.setPcs20greaseValue2(greaseJsonObject20.getString("2"));
                        boxCapacity.setPcs20greaseValue3(greaseJsonObject20.getString("3"));
                        boxCapacity.setPcs20greaseValue4(greaseJsonObject20.getString("5"));
                        boxCapacity.setPcs20greaseValue5(greaseJsonObject20.getString("0.5"));
                        boxCapacity.setPcs20oilValue1(oilJsonObject20.getString("1"));
                        boxCapacity.setPcs20oilValue2(oilJsonObject20.getString("2"));
                        boxCapacity.setPcs20oilValue3(oilJsonObject20.getString("3"));
                        boxCapacity.setPcs20oilValue4(oilJsonObject20.getString("5"));
                        boxCapacity.setPcs20oilValue5(oilJsonObject20.getString("0.5"));
                        JSONObject greaseJsonObject16 = pcs2.getJSONObject("grease");
                        JSONObject oilJsonObject16 = pcs2.getJSONObject("oil");
                        boxCapacity.setPcs16greaseValue1(greaseJsonObject16.getString("1"));
                        boxCapacity.setPcs16greaseValue2(greaseJsonObject16.getString("2"));
                        boxCapacity.setPcs16greaseValue3(greaseJsonObject16.getString("3"));
                        boxCapacity.setPcs16greaseValue4(greaseJsonObject16.getString("5"));
                        boxCapacity.setPcs16greaseValue5(greaseJsonObject16.getString("0.5"));
                        boxCapacity.setPcs16OilValue1(oilJsonObject16.getString("1"));
                        boxCapacity.setPcs16OilValue2(oilJsonObject16.getString("2"));
                        boxCapacity.setPcs16OilValue3(oilJsonObject16.getString("3"));
                        boxCapacity.setPcs16OilValue4(oilJsonObject16.getString("5"));
                        boxCapacity.setPcs16OilValue5(oilJsonObject16.getString("0.5"));
                        boxCapacities.add(boxCapacity);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Web Service to add product Query
     *
     * @param params
     * @param urlToHit
     */
    private void runRequest(RequestParams params, String urlToHit) {
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.setResponseTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        params.setForceMultipartEntityContentType(true);
        client.post(context, urlToHit, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                if (responseBody != null && responseBody.length > 0) {
                    try {
                        JSONObject jsonObj = new JSONObject(new String(responseBody));
                        if (jsonObj.get("status").equals("true")) {
                            String temp = jsonObj.toString();
                            if (jsonObj.has("images")) {
                                listener.onSuccess(jsonObj.getString("images"));
                            } else {
                                listener.onSuccess(temp);
                            }
                            Toast.makeText(context, "Submitted Successfully", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "" + jsonObj.get("msg"), Toast.LENGTH_SHORT).show();
                            listener.onFailure();
                        }
                    } catch (Exception e) {
                        listener.onFailure();
                    }
                } else {
                    listener.onFailure();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                listener.onFailure();
                Toast.makeText(context, "Some error occurred", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Web Service for getting reference id of user
     * @param userId
     */
    public void getReferenceIdOfUser(String userId) {
        RequestParams params = new RequestParams("user_id", userId);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        client.setResponseTimeout(30000);
        client.get(Constants.REFERENCE_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getBoolean("status")) {
                        referenceAndOrderIdFetechedListener.onSuccess(response.getString("reference_id"), response.getString("order_id"));
                    } else {
                        referenceAndOrderIdFetechedListener.onFailure();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                referenceAndOrderIdFetechedListener.onFailure();
                Toast.makeText(context, "Unable to retrieve Reference ID. Generating random.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                referenceAndOrderIdFetechedListener.onFailure();
                Toast.makeText(context, "Unable to retrieve Reference ID. Generating random.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * web Service for getting entry id of user
     *
     * @param userId
     * @param userName
     */
    public void getEntryId(String userId, String userName) {
        RequestParams params = new RequestParams();
        params.add("user_id", userId);
        //  params.add("user_name", userName);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        client.setResponseTimeout(30000);
        client.get(Constants.GET_OUTDOOR_ENTRY_ID_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getBoolean("status")) {
                        referenceFetchedListener.onSuccess(response.getString("entry_id"));
                    } else {
                        referenceFetchedListener.onFailure();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                referenceFetchedListener.onFailure();
                Toast.makeText(context, "Unable to retrieve Entry ID. Generating random.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                referenceFetchedListener.onFailure();
                Toast.makeText(context, "Unable to retrieve Entry ID. Generating random.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Web Service to update reference number
     * @param referenceNumber
     * @param userID
     */
    public void updateReferenceNumber(String referenceNumber, String userID) {
        dialogManager = new ProgressDialogManager(context);
        RequestParams params = new RequestParams();
        params.add("ref_no", referenceNumber);
        params.add("user_id", userID);
        params.put("version", BuildConfig.VERSION_NAME);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        client.setResponseTimeout(30000);
        dialogManager.showDialog();
        client.post(context, Constants.UPDATE_REFERENCE, null, params, "application/x-www-form-urlencoded", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getBoolean("status"))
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

    /**
     * @param filePath file path from Which document will gets upload
     * @param userId   userId logged in User's id
     * @param name     userName logged in User's name
     * @param product  product in terms of oil/lubricants
     */
    public void uploadFile(final String filePath, final String userId, final String name, final String product) {
        dialogManager.showDialog();
        File myFile = new File(filePath);
        DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
        Date date = new Date();
        RequestParams params = new RequestParams();
        params.add("user_id", userId);
        params.add("date", dateFormat.format(date));
        params.add("name", name);
        params.add("product", product);
        params.put("version", BuildConfig.VERSION_NAME);
        try {
            params.put("pdf", myFile);
        } catch (FileNotFoundException e) {
        }
        AsyncHttpClient client = new AsyncHttpClient();
        client.setMaxRetriesAndTimeout(3, 2000);
        client.post(Constants.UPLOAD_PDF_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] bytes) {
                dialogManager.hideDialog();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] bytes, Throwable throwable) {
                DatabaseHandler databaseHandler = new DatabaseHandler(context);
                databaseHandler.insertFailOutDoorEntries(filePath, userId, name, product);//save in temp table fore resend upload
                dialogManager.hideDialog();
                Toast.makeText(context, "There was an error uploading file to server.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Syncing Outdoor Entries
     */
    public ArrayList<Date> syncOutdoorEntries() {
        final ArrayList<Date> DateList = new ArrayList<>();
        dialogManager = new ProgressDialogManager(context);
        LoginSessionManager loginSessionManager = new LoginSessionManager(context);
        String userId = loginSessionManager.getUserId();
        RequestParams params = new RequestParams();
        final DatabaseHandler handler = new DatabaseHandler(context);
        handler.clearOutDoorEntries();
        params.put("user_id", userId);
        params.put("version", BuildConfig.VERSION_NAME);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        dialogManager.showDialog();
        client.get(context, Constants.GET_OUTDOOR_ENTRY_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                DateList.clear();
                try {
                    if (response.length() <= 0) {
                        Toast.makeText(context, "You haven't made any entries yet!", Toast.LENGTH_LONG).show();
                    } else {
                        for (int i = 0; i < response.length(); i++) {
                            OutdoorEntry entry = new OutdoorEntry();
                            entry.setEntryId(response.getJSONObject(i).getString("entry_id"));
                            entry.setCustomerCompanyName(response.getJSONObject(i).getString("company_name"));
                            entry.setLocation(response.getJSONObject(i).getString("location"));
                            entry.setContactPerson(response.getJSONObject(i).getString("contact_person"));
                            entry.setContactNumber(response.getJSONObject(i).getString("contact_number"));
                            entry.setEmailId(response.getJSONObject(i).getString("cp_email"));
                            entry.setDesignation(response.getJSONObject(i).getString("designation"));
                            entry.setVolume(response.getJSONObject(i).getString("expected_volume"));
                            entry.setPotentialVolume(response.getJSONObject(i).getString("potential_volume"));
                            entry.setProduct(response.getJSONObject(i).getString("product_recommended"));
                            entry.setMom(response.getJSONObject(i).getString("mom"));
                            entry.setQuantityCategory(response.getJSONObject(i).getString("category"));
                            entry.setTypeOfBusiness(response.getJSONObject(i).getString("type_of_business"));
                            entry.setDate(response.getJSONObject(i).getString("date"));
                            entry.setLatitude(response.getJSONObject(i).getString("latitude"));
                            entry.setLongitude(response.getJSONObject(i).getString("longitude"));
                            entry.setEntryStatus(response.getJSONObject(i).getString("lead_status"));
                            entry.setPaymentCategory(response.getJSONObject(i).getString("payment_category"));
                            entry.setFilePath(response.getJSONObject(i).getString("file_path"));
//                            entry.setLastUpdatedDatetime(String.valueOf(System.currentTimeMillis()));
                            // Log.e("1111111111",response.toString());
                            handler.insertOutdoorEntry(entry);
                            Date date = stringToDate(response.getJSONObject(i).getString("date"));
                            DateList.add(date);
                        }
                    }
                    dialogManager.hideDialog();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                syncFinishedListener.onSuccess();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                dialogManager.hideDialog();
                syncFinishedListener.onFailure();
            }
        });
        return DateList;
    }

    /**
     * string to date conversion
     *
     * @param date
     * @return
     */
    private Date stringToDate(String date) {
        String year = date.substring(0, 4);
        String month = date.substring(5, 7);
        Integer temp = Integer.valueOf(month);
        temp = temp - 1;
        month = temp.toString();
        String day = date.substring(8);
        //Log.e("Year", (year + " " + month + " " + day));
        Date date1 = new Date();
        date1.setYear(Integer.valueOf(year));
        date1.setMonth(Integer.valueOf(month));
        date1.setDate(Integer.valueOf(day));
        //Log.e("Year",date1.toString());
        return date1;
    }

    /**
     * Web Service For Sending token over server
     *
     * @param url   Token Update Url
     * @param token refreshed Token
     */
    public void sendToken(String url, String token, String deviceId) {
        dialogManager = new ProgressDialogManager(context);
        dialogManager.showDialog();
        LoginSessionManager loginSessionManager = new LoginSessionManager(context);
        RequestParams params = new RequestParams();
        params.put("user_id", loginSessionManager.getUserId());
        params.put("token", token);
        params.put("device_id", deviceId);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        client.post(context, url, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getBoolean("status")) {
                        if (listener != null) {
                            //Log.e("RESPONSE", "SUCCESS");
                            listener.onSuccess("");
                        }
                        dialogManager.hideDialog();
                    } else {
                        if (listener != null) {
                            listener.onFailure();
                        }
                        showError();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    listener.onFailure();
                    showError();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                listener.onFailure();
                dialogManager.hideDialog();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                listener.onFailure();
                dialogManager.hideDialog();
            }
        });
    }

    public void deleteToken(String url, String token) {
        dialogManager = new ProgressDialogManager(context);
        dialogManager.showDialog();
        LoginSessionManager loginSessionManager = new LoginSessionManager(context);
        RequestParams params = new RequestParams();
        params.put("user_id", loginSessionManager.getUserId());
        params.put("token", token);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        client.post(context, url, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getBoolean("status")) {
                        if (listener != null) {
                            //Log.e("RESPONSE", "SUCCESS");
                            listener.onSuccess("");
                        }
                        dialogManager.hideDialog();
                    } else {
                        if (listener != null) {
                            listener.onFailure();
                        }
                        showError();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    listener.onFailure();
                    showError();
                }
                dialogManager.hideDialog();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                listener.onFailure();
                dialogManager.hideDialog();
                // showError();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                listener.onFailure();
                dialogManager.hideDialog();
                //  showError();
            }
        });
    }

    /**
     * web service to sync Quotations
     */
    public void syncQuotations() {
        dialogManager = new ProgressDialogManager(context);
        LoginSessionManager loginSessionManager = new LoginSessionManager(context);
        userId = loginSessionManager.getUserId();
        RequestParams params = new RequestParams();
        final DatabaseHandler handler = new DatabaseHandler(context);
        params.put("user_id", userId);
        params.put("version", BuildConfig.VERSION_NAME);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        dialogManager.showDialog();
        client.get(context, Constants.GET_QUOTATIONS_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                try {
                    if (response.length() <= 0) {
                        Toast.makeText(context, "You haven't made any quotations yet!", Toast.LENGTH_LONG).show();
                    } else {
                        String url, fileName;
                        for (int i = 0; i < response.length(); i++) {
                            ProductAttributes attributes = new ProductAttributes();
                            url = response.getJSONObject(i).getString("pdf_path");
                            fileName = getFileNameFromUrl(url);
                            copyFile(url, fileName);
                            if (fileName.endsWith(".pdf")) {
                                attributes.setReferenceNumber(fileName.substring(0, fileName.lastIndexOf(".")));
                            } else {
                                attributes.setReferenceNumber(fileName);
                            }
                            attributes.setDate(response.getJSONObject(i).getString("date"));
                            attributes.setToName(response.getJSONObject(i).getString("customer_name"));
                            attributes.setFilePath(Environment.getExternalStorageDirectory().getAbsolutePath() + "/" + fileName);
                            handler.insertQuotationAttributes(attributes);
                        }
                    }
                    dialogManager.hideDialog();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                quotationSyncFinishedListener.onSuccess();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                dialogManager.hideDialog();
                quotationSyncFinishedListener.onFailure();
            }
        });
    }

    public void syncCompanyDocument() {
        dialogManager = new ProgressDialogManager(context);
        LoginSessionManager loginSessionManager = new LoginSessionManager(context);
        String userId = loginSessionManager.getUserId();
        RequestParams params = new RequestParams();
        final DatabaseHandler handler = new DatabaseHandler(context);
        params.put("user_id", userId);
        AsyncHttpClient httpClient = new AsyncHttpClient();
        httpClient.setTimeout(30000);
        httpClient.setMaxRetriesAndTimeout(3, 2000);
        dialogManager.showDialog();
        httpClient.get(context, Constants.GET_ALL_DOCUMENTS_FROM_COMPANY, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                try {
                    if (response.length() <= 0) {
                        Toast.makeText(context, "You haven't made any entries yet!", Toast.LENGTH_LONG).show();
                    } else {
                        String fileName;
                        for (int i = 0; i < response.length(); i++) {
//                            url = response.getJSONObject(i).getString("filename");
//                            fileName = getFileNameFromUrl(url);
//                            copyFile(url, fileName);
                            try {
                                URL url = new URL(response.getJSONObject(i).getString("filename"));
                                fileName = getFileNameFromUrl(String.valueOf(url));
                                copyFile(String.valueOf(url), fileName);
                                imagebitmap = BitmapFactory.decodeStream(url.openConnection().getInputStream());
                            } catch (IOException e) {
                                System.out.println(e);
                            }
                            handler.insertBitmap(imagebitmap);
                        }
                    }
                    dialogManager.hideDialog();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                documentSyncFinishedListener.onSuccess();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                dialogManager.hideDialog();
                documentSyncFinishedListener.onFailure();
            }
        });
    }

    /**
     * copy file will copy file frm desired location
     *
     * @param fileUrl  url of fle
     * @param fileName name of file
     */
    private void copyFile(String fileUrl, final String fileName) {
        new AsyncTask<String, Void, Void>() {
            @Override
            protected Void doInBackground(String... params) {
                URL link;
                File file;
                try {
                    link = new URL(params[0]);
                    file = new File(Environment.getExternalStorageDirectory().getAbsolutePath(), params[1]);
                    FileUtils.copyURLToFile(link, file);
                } catch (IOException e) {
                    e.printStackTrace();
                    //Log.e("QUOTATION SYNC", "ONE OR MORE FILES MAY BE MISSING", e.getCause());
                }
                return null;
            }
        }.execute(fileUrl, fileName);
    }

    /**
     * Method for getting Filename Form URL
     *
     * @param url URL for fetching Filename
     * @return
     */
    private String getFileNameFromUrl(String url) {
        String[] urlPart = url.split("/");
        return urlPart[urlPart.length - 1];
    }

    /**
     * Method for showing error alert dialog
     */
    private void showError() {
        dialogManager.hideDialog();
        Toast.makeText(context, "Some error occurred", Toast.LENGTH_SHORT).show();
        listener.onFailure();
    }

    /**
     * @param filePath filepath which needs to upload along with request
     * @param userId   userId
     * @param name     Username
     * @param product  product name
     */
    public void uploadFailOutDoorFile(final String filePath, String userId, String name, String product) {
        final DatabaseHandler databaseHandler = new DatabaseHandler(context);
        File myFile = new File(filePath);
        DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
        Date date = new Date();
        RequestParams params = new RequestParams();
        params.add("user_id", userId);
        params.add("date", dateFormat.format(date));
        params.add("name", name);
        params.add("product", product);
        try {
            params.put("pdf", myFile);
        } catch (FileNotFoundException e) {
        }
        AsyncHttpClient client = new AsyncHttpClient();
        client.setMaxRetriesAndTimeout(3, 2000);
        client.post(Constants.UPLOAD_PDF_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] bytes) {
                databaseHandler.deleteFailOrderEntries(filePath);
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] bytes, Throwable throwable) {
                throwable.printStackTrace();
            }
        });
    }

    /**
     * @param referenceNumber reference number to be updated
     * @param userID          loggedIn User
     * @param filePath        path of file
     * @param name            name of user
     * @param product         product in terms of oil/lubricant
     */
    public void updateReferenceNumberBackground(String referenceNumber, final String userID, final String filePath, final String name, final String product) {
        RequestParams params = new RequestParams();
        params.add("ref_no", referenceNumber);
        params.add("user_id", userID);
        AsyncHttpClient client = new AsyncHttpClient();
        client.setConnectTimeout(30000);
        client.setMaxRetriesAndTimeout(3, 2000);
        client.setResponseTimeout(30000);
        client.post(context, Constants.UPDATE_REFERENCE, null, params, "application/x-www-form-urlencoded", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                Connector connector = new Connector(context);
                connector.uploadFailOutDoorFile(filePath,
                        userID,//userIdid
                        name, //name
                        product);//product
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
            }
        });
    }

    public interface QuotationSyncFinishedListener {
        void onSuccess();
        void onFailure();
    }

    public interface EntrySyncFinishedListener {
        void onSuccess();
        void onFailure();
    }

    public interface DocumentSyncFinishedListener {
        void onSuccess();
        void onFailure();
    }

    public interface ConnectionCompleteListener {
        void onSuccess(String str);
        void onFailure();
    }

    public interface ReferenceFetchedListener {
        void onSuccess(String referenceId);
        void onFailure();
    }

    public interface ReferenceIdAndOrderIdFetechedListener {
        void onSuccess(String referenceId, String orderId);
        void onFailure();
    }
    /**
     * @param singleComplaint object of Complaint
     * @throws
     */
    private void createHashMapAndSaveToLocalDB(JSONObject singleComplaint) throws Exception {
        HashMap<String, Object> complaintHashMap = new HashMap<>();
        complaintHashMap.put("sales_person_name", singleComplaint.getString("sales_person_name"));
        complaintHashMap.put("sales_person_id", singleComplaint.getString("sales_person_id"));
        complaintHashMap.put("complaint_id", singleComplaint.getString("complaint_id"));
        complaintHashMap.put("complaint_details", singleComplaint.getString("complaint_details"));
        complaintHashMap.put("recommended_action", singleComplaint.getString("recommended_action"));
        complaintHashMap.put("customer_name", singleComplaint.getString("customer_name"));
        complaintHashMap.put("product_name", singleComplaint.getString("product_name"));
        complaintHashMap.put("product_batch_no", singleComplaint.getString("product_batch_no"));
        complaintHashMap.put("complaint_nature", singleComplaint.getString("complaint_nature"));
        complaintHashMap.put("image_url", singleComplaint.getString("image_url"));
        complaintHashMap.put("sample_collected", singleComplaint.getInt("sample_collected"));
        complaintHashMap.put("priority", singleComplaint.getString("priority"));
        complaintHashMap.put("remarks", singleComplaint.getString("remarks"));
        complaintHashMap.put("product_batch_date", singleComplaint.getString("product_batch_date"));
        complaintHashMap.put("customer_id", singleComplaint.getString("customer_id"));
        complaintHashMap.put("status", singleComplaint.getString("status"));
        complaintHashMap.put("action_taken", singleComplaint.getString("action_taken"));
        complaintHashMap.put("attachment", singleComplaint.getString("attachment"));
        complaintHashMap.put("date_created", singleComplaint.getString("date_created"));
        complaintHashMap.put("date_updated", singleComplaint.getString("date_updated"));
        DatabaseHandler handler = new DatabaseHandler(context);
        handler.insertComplaintToLocalDB(complaintHashMap);
    }

    /**
     * web service to save complaint to server
     * @param hashMap complaint hashMap
     */
    public void saveComplaintToCloud(HashMap<String, Object> hashMap) {
        RequestParams requestParam = new RequestParams();
        for (String key : hashMap.keySet()) {
            if (key.equals("imageUri")) {
                File[] files = new File[((ArrayList<Uri>) hashMap.get("imageUri")).size()];
                for (int i = 0; i < ((ArrayList<Uri>) hashMap.get("imageUri")).size(); i++) {
                    files[i] = new File(((ArrayList<Uri>) hashMap.get("imageUri")).get(i).getPath());
                }
                try {
                    requestParam.put("file[]", files);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                requestParam.add(key, String.valueOf(hashMap.get(key)));
            }
        }
        runRequest(requestParam, NEW_COMPLAINTS_URL);
//        complaintListActivity.fetchAllComplaintsFromCloud1();
    }
}
