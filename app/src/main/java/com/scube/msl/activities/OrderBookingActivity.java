package com.scube.msl.activities;

import android.Manifest;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.StrictMode;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.scube.msl.R;
import com.scube.msl.fragment.FragmentDynamicProducts;
import com.scube.msl.network.Connector;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.NetworkHelper;
import com.scube.msl.utils.ProgressDialogManager;

import java.util.Random;
/**
 * Order Booking activity to generate PDF File
 */
public class OrderBookingActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener {
    public final static int PDF_VIWER_RESULT = 15487;
    public static String str;
    Spinner spinnerPayment, spinnerProducts, spinnerPackSize, spinnerBoxCapacity, spinnerUnitQuantity;
    String initials = "";
    TextView tvReferenceNumber;
    Connector connector;
    TextView boxCapacity;
    LoginSessionManager loginSessionManager;
    DatabaseHandler handler;
    EditText etAddress, editContainer, etdeliveryAddress;
    ProgressDialogManager progressDialog;
    private NetworkHelper networkHelper;
    String s;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_booking_ativity);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
//        isAllPermissionGranted();
        setSupportActionBar(toolbar);
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        networkHelper = new NetworkHelper(OrderBookingActivity.this);
        if (networkHelper.isConnected()) {
            DatabaseHandler databaseHandler = new DatabaseHandler(OrderBookingActivity.this);
            databaseHandler.deleteorderbookingproducts();
            initializeViews();
            connector.getBoxCapacity();
            handler.deleteorderbookingproducts();
            connector.getReferenceIdOfUser(loginSessionManager.getUserId());
            String fullName = loginSessionManager.getFullName().toUpperCase();
            String[] name = fullName.split(" ");
            for (String aName : name) {
                initials += aName.substring(0, 1);
            }
            progressDialog = new ProgressDialogManager(this);
            progressDialog.showDialog();
            connector.setReferenceAndOrderIdFetechedListener(new Connector.ReferenceIdAndOrderIdFetechedListener() {
                @Override
                public void onSuccess(String referenceId, String orderId) {
                    progressDialog.hideDialog();
                    loginSessionManager.setReferenceNumber(referenceId);
                    str = getResources().getString(R.string.ap_id) + referenceId + "-" + initials.toUpperCase() + "-" + orderId;
                    tvReferenceNumber.setText("Reference ID. " + str);
                }

                @Override
                public void onFailure() {
                    progressDialog.hideDialog();
                    str = getResources().getString(R.string.ap_id) + new Random().nextInt(Integer.SIZE - 1) + "-" + initials + "-" + new Random().nextInt(Integer.SIZE - 1);
                    tvReferenceNumber.setText("Reference ID. " + str);
                }
            });
        } else {
            Toast.makeText(this, R.string.no_network_error, Toast.LENGTH_SHORT).show();
        }
        try{
            spinnerProducts.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    FragmentManager manager = getSupportFragmentManager();
                    FragmentTransaction transaction = manager.beginTransaction();
                    FragmentDynamicProducts product = new FragmentDynamicProducts();
                    Bundle bundle = new Bundle();
                    bundle.putString("Product", (spinnerProducts.getSelectedItem().toString()));
                    product.setArguments(bundle);
                    transaction.replace(R.id.fragment_container, product, spinnerProducts.getSelectedItem().toString());
                    transaction.commit();
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        }catch (Exception e){
            Log.e("Error",e.getMessage());
            e.printStackTrace();
        }

        spinnerPackSize.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                FragmentManager manager = getSupportFragmentManager();
                FragmentTransaction transaction = manager.beginTransaction();
                if (position == 0) {
                    boxCapacity.setVisibility(View.VISIBLE);
                    spinnerBoxCapacity.setVisibility(View.VISIBLE);
                    FragmentDynamicProducts product = new FragmentDynamicProducts();
                    Bundle bundle = new Bundle();
                    bundle.putInt("position", position);
                    bundle.putString("0", spinnerPackSize.getSelectedItem().toString());
                    bundle.putString("BoxCapacity", spinnerBoxCapacity.getSelectedItem().toString());
                    product.setArguments(bundle);
                    transaction.replace(R.id.fragment_container, product, spinnerProducts.getSelectedItem().toString());
                    transaction.commit();
                } else if (position == 1) {
                    boxCapacity.setVisibility(View.VISIBLE);
                    spinnerBoxCapacity.setVisibility(View.VISIBLE);
                    FragmentDynamicProducts product = new FragmentDynamicProducts();
                    Bundle bundle = new Bundle();
                    bundle.putInt("position", position);
                    bundle.putString("1", spinnerPackSize.getSelectedItem().toString());
                    bundle.putString("BoxCapacity", spinnerBoxCapacity.getSelectedItem().toString());
                    product.setArguments(bundle);
                    transaction.replace(R.id.fragment_container, product, spinnerProducts.getSelectedItem().toString());
                    transaction.commit();
                } else if (position == 2) {
                    boxCapacity.setVisibility(View.GONE);
                    spinnerBoxCapacity.setVisibility(View.GONE);
                    FragmentDynamicProducts product = new FragmentDynamicProducts();
                    Bundle bundle = new Bundle();
                    bundle.putInt("position", position);
                    bundle.putString("2", spinnerPackSize.getSelectedItem().toString());
                    bundle.putString("BoxCapacity", spinnerBoxCapacity.getSelectedItem().toString());
                    product.setArguments(bundle);
                    transaction.replace(R.id.fragment_container, product, spinnerProducts.getSelectedItem().toString());
                    transaction.commit();
                } else if (position == 3) {
                    boxCapacity.setVisibility(View.GONE);
                    spinnerBoxCapacity.setVisibility(View.GONE);
                    FragmentDynamicProducts product = new FragmentDynamicProducts();
                    Bundle bundle = new Bundle();
                    bundle.putInt("position", position);
                    bundle.putString("3", spinnerPackSize.getSelectedItem().toString());
                    bundle.putString("BoxCapacity", spinnerBoxCapacity.getSelectedItem().toString());
                    product.setArguments(bundle);
                    transaction.replace(R.id.fragment_container, product, spinnerProducts.getSelectedItem().toString());
                    transaction.commit();
                } else if (position == 4) {
                    boxCapacity.setVisibility(View.GONE);
                    spinnerBoxCapacity.setVisibility(View.GONE);
                    FragmentDynamicProducts product = new FragmentDynamicProducts();
                    Bundle bundle = new Bundle();
                    bundle.putInt("position", position);
                    Toast.makeText(OrderBookingActivity.this, spinnerPackSize.getSelectedItem().toString(), Toast.LENGTH_SHORT).show();
                    bundle.putString("4", spinnerPackSize.getSelectedItem().toString());
                    bundle.putString("BoxCapacity", spinnerBoxCapacity.getSelectedItem().toString());
                    product.setArguments(bundle);
                    transaction.replace(R.id.fragment_container, product, spinnerProducts.getSelectedItem().toString());
                    transaction.commit();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }
    /**
     * Binding Data
     */
    private void initializeViews() {
        boxCapacity = findViewById(R.id.boxCapacity);
        spinnerProducts = (Spinner) findViewById(R.id.spinnerProductList);
        spinnerPayment = (Spinner) findViewById(R.id.spinnerPayment);
        spinnerPackSize = (Spinner) findViewById(R.id.spinnerPackSize);
        spinnerBoxCapacity = (Spinner) findViewById(R.id.spinnerBoxCapacity);
        spinnerUnitQuantity = (Spinner) findViewById(R.id.spinnerUnitQuantity);
        etAddress = (EditText) findViewById(R.id.etAddress);
        etdeliveryAddress = (EditText) findViewById(R.id.etdeliveryAddress);
        editContainer = (EditText) findViewById(R.id.editContainer);
        tvReferenceNumber = (TextView) findViewById(R.id.tvReferenceId);
        connector = new Connector(this);
        loginSessionManager = new LoginSessionManager(this);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        handler = new DatabaseHandler(this);
        toolbar.setTitle(R.string.toolbar_title);
        setSupportActionBar(toolbar);
        spinnerProducts.setAdapter(new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_dropdown_item, handler.getProductsMaster("")));
        spinnerProducts.setOnItemSelectedListener(this);
    }

    /**
     * @param parent   The AdapterView where the selection happened
     * @param view     The view within the AdapterView that was clicked
     * @param position The position of the view in the adapter
     * @param id       The row id of the item that is selected
     */
    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        //ProductRecords records = new ProductRecords();
        // etSubject.setText(records.getSubjectForProduct(position));
        if (spinnerProducts.getSelectedItem().toString().contains("Lubricants")) {
            editContainer.setVisibility(View.VISIBLE);
        } else {
            editContainer.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @param parent The AdapterView that now contains no selected item.
     */
    @Override
    public void onNothingSelected(AdapterView<?> parent) {
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        editContainer.setText(savedInstanceState.getString("editContainer"));
    }
    /**
     * gets called whenever you press the home button in your application as well.
     * @param outState
     */
    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("editContainer", editContainer.getText().toString());
        outState.putString("editContainer", editContainer.getText().toString());
    }

    /**
     *
     * @param requestCode Request code for choosing files
     * @param resultCode Result code of the files returned by the request
     * @param data Intent returned by the request
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PDF_VIWER_RESULT) {
            if (resultCode == RESULT_OK) {
                String returnedResult = data.getData().toString();
                //Toast.makeText(this,returnedResult,Toast.LENGTH_LONG).show();
                finish();
            } else {
            }
        }
    }


}
