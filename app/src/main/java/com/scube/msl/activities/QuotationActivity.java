package com.scube.msl.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.fragment.FragmentDynamicProducts;
import com.scube.msl.network.Connector;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.DatabaseHandler;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Random;
public class QuotationActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener {
    public static String str;
    Spinner spinner;
    String initials = "";
    TextView tvReferenceNumber;
    Connector connector;
    EditText etDate, etAddress;
    LoginSessionManager loginSessionManager;
    DatabaseHandler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quotation);
        initializeViews();
        connector.getReferenceIdOfUser(loginSessionManager.getUserId());
        String fullName = loginSessionManager.getFullName().toUpperCase();
        String[] name = fullName.split(" ");
        for (String aName : name) {
            initials += aName.substring(0, 1);
        }
        connector.setReferenceFetchedListener(new Connector.ReferenceFetchedListener() {
            @Override
            public void onSuccess(String referenceId) {
                loginSessionManager.setReferenceNumber(referenceId);
                str = getResources().getString(R.string.ap_id) + referenceId + "-" + initials;
                tvReferenceNumber.setText("Reference ID. " + str);
            }

            @Override
            public void onFailure() {
                str = getResources().getString(R.string.ap_id) + new Random().nextInt(Integer.SIZE - 1) + "-" + initials;
                tvReferenceNumber.setText("Reference ID. " + str);
            }
        });
        spinner.setOnItemSelectedListener(this);
        etDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });
    }

    private void showDatePicker() {
        Calendar newCalendar = Calendar.getInstance();
        new DatePickerDialog(QuotationActivity.this, new DatePickerDialog.OnDateSetListener() {
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                etDate.setText(new SimpleDateFormat("dd-MM-yyyy").format(newDate.getTime()));
            }
        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH),
                newCalendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void initializeViews() {
        spinner = (Spinner) findViewById(R.id.spinnerProductList);
        etDate = (EditText) findViewById(R.id.etQuoDate);
        etAddress = (EditText) findViewById(R.id.etAddress);
        //etAddress.setAdapter(new GooglePlacesAutocompleteAdapter(this, R.layout.address_list_item));
        // etSubject = (EditText) findViewById(R.id.etSubject);
        tvReferenceNumber = (TextView) findViewById(R.id.tvReferenceId);
        connector = new Connector(QuotationActivity.this);
        loginSessionManager = new LoginSessionManager(QuotationActivity.this);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        handler = new DatabaseHandler(QuotationActivity.this);
        toolbar.setTitle(R.string.toolbar_title);
        setSupportActionBar(toolbar);
        spinner.setAdapter(new ArrayAdapter<String>(QuotationActivity.this,
                android.R.layout.simple_spinner_dropdown_item, handler.getProductsMaster("")));
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        //ProductRecords records = new ProductRecords();
        // etSubject.setText(records.getSubjectForProduct(position));
//        if (position == 0) {
        FragmentDynamicProducts product = new FragmentDynamicProducts();
        transaction.replace(R.id.fragment_container, product, spinner.getSelectedItem().toString());
        transaction.commit();
//        } else if (position == 1) {
//            FragmentDynamicProducts computerStationery = new FragmentDynamicProducts();
//            transaction.replace(R.id.fragment_container, computerStationery, spinner.getSelectedItem().toString());
//            transaction.commit();
//        } else if (position == 2) {
//            FragmentDynamicProducts continuousStationery = new FragmentDynamicProducts();
//            transaction.replace(R.id.fragment_container, continuousStationery, spinner.getSelectedItem().toString());
//            transaction.commit();
//        }
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
    }
}
