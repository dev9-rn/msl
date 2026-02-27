package com.scube.msl.network;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.pojos.Products;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import cz.msebera.android.httpclient.Header;
/**
 * Created by scube on 10/12/15.
 */
public class ProductSynchronizer {
    Context context;
    DatabaseHandler databaseHandler;
    LoginSessionManager loginSessionManager;
    private OnSyncCompleteListener listener;

    public ProductSynchronizer(Context context) {
        this.context = context;
        databaseHandler = new DatabaseHandler(context);
    }

    public void setSyncCompleteListener(OnSyncCompleteListener listener) {
        this.listener = listener;
    }

    /**
     * web service to sync products and insert into database
     */
    public void startSynchronization() {
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        final String strDate = sdf.format(new Date());
        client.get(context, Constants.PRODUCTS_URL, null, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                try {
                    ArrayList<Products> products = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        Products product = new Products();
                        product.setSsProductId(response.getJSONObject(i).getString("ss_product_id"));
                        product.setProductType(response.getJSONObject(i).getString("product_type"));
                        product.setProductName(response.getJSONObject(i).getString("product_name"));
                        product.setProductRate(response.getJSONObject(i).getString("product_rate"));
                        product.setProductQuantity(response.getJSONObject(i).getString("default_quantity"));
                        product.setProductDescription(response.getJSONObject(i).getString("default_description"));
                        product.setProductSubject(response.getJSONObject(i).getString("quotation_subject"));
                        product.setDefaultEmailSubject(response.getJSONObject(i).getString("default_email_subject"));
                        product.setDefaultEmailBody(response.getJSONObject(i).getString("default_email_body"));
                        product.setLastUpdatedDatetime(strDate);
//                        product.setIsVersionUpdated();
                        products.add(product);
                        /*if (response.getJSONObject(i).getString("product_name").equals("SPL CUT 2 CUT – Soluble Cutting Oil")) {
                            product.toString();
                            Log.e("11111111111", "true");
                        }*/
                    }
                    databaseHandler.insertProducts(products);
                    startMasterSynchronization();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                Toast.makeText(context, "Some error occurred while synchronizing", Toast.LENGTH_LONG).show();
                listener.onSyncFailure();
            }
        });
    }

    /**
     * web service for getting master products
     */
    public void startMasterSynchronization() {
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.get(context, Constants.PRODUCTS_MASTER_URL, null, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONArray response) {
                try {
                    ArrayList<Products> products = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        Products product = new Products();
                        product.setMasterProductId(response.getJSONObject(i).getString("product_id"));
                        product.setMasterProductName(response.getJSONObject(i).getString("product_name"));
                        product.setMasterProductDate(response.getJSONObject(i).getString("date_created"));
                        product.setStatus(response.getJSONObject(i).getString("status"));
                        products.add(product);
                    }
                    databaseHandler.insertMasterProducts(products);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                //listener.onSyncSuccess();
                startUserInfoSynchronization();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                Toast.makeText(context, "Some error occurred while synchronizing", Toast.LENGTH_LONG).show();
                listener.onSyncFailure();
            }
        });
    }

    /**
     * synchronize after user Synchronization
     */

    public void startUserInfoSynchronization() {
        loginSessionManager = new LoginSessionManager(context);
        final AsyncHttpClient client = new AsyncHttpClient();
        RequestParams params = new RequestParams();
        params.put("user_id", loginSessionManager.getUserId());
        client.setTimeout(30000);
        client.post(context, Constants.USER_INFO_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                try {
                    if (response.getBoolean("status")) {
                        if (response.getString("user_status").equalsIgnoreCase("active")) {
                            loginSessionManager.markUserLoggedIn(response.getString("user_id"),
                                    response.getString("full_name"),
                                    response.getString("user_designation"),
                                    response.getString("ss_email"),
                                    response.getString("ss_email_pass"),
                                    response.getString("image_path"),
                                    response.getString("reporting_email"),
                                    response.getString("email_signature"),
                                    response.getString("sesskey"), response.getString("user_name"));
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                listener.onSyncSuccess();
                // startUserInfoSynchronization();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                Toast.makeText(context, "Some error occurred while synchronizing", Toast.LENGTH_LONG).show();
                listener.onSyncFailure();
            }
        });
    }

    public interface OnSyncCompleteListener {
        void onSyncSuccess();
        void onSyncFailure();
    }
}
