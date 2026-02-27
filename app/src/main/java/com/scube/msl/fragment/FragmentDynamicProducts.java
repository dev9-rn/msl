package com.scube.msl.fragment;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AlertDialog;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.R;
import com.scube.msl.pojos.BackdateDays;
import com.scube.msl.pojos.OrderBookingEntity;
import com.scube.msl.pojos.ProductAttributes;
import com.scube.msl.pojos.SubProductAttributes;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.FilterWithSpaceAdapter;
import com.scube.msl.utils.PDFGenerator;
import com.scube.msl.utils.ProgressDialogManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import cz.msebera.android.httpclient.Header;

/**
 * Products and SubProducts of OrderBooking
 */
public class FragmentDynamicProducts extends Fragment implements RadioGroup.OnCheckedChangeListener, AdapterView.OnItemSelectedListener, GoogleApiClient.OnConnectionFailedListener, View.OnClickListener, AdapterView.OnItemClickListener {
    private final int[] bottAgastPacketSize = {20, 20, 20, 20, 6, 6, 4, 4, 4};
    View rootView;
    Spinner spinnerPayment, spinner, spinnerItemName;
    Spinner mSpinnerExcies, spinnerPackateSize;
    Spinner mSpinnerModeOfDilivery;
    Spinner freightCharges;
    Spinner spinnerFormType;
    Spinner spinnerPackSize;
    Spinner spinnerBoxCapacity;
    Spinner spinnerCtsEntries;
    TextView textCts;
    DatabaseHandler databaseHandler;
    LinearLayout layoutCps, layoutTv, mLinearlayoutForm;
    RelativeLayout.LayoutParams layoutParams;
    TableRow.LayoutParams paramsTv;
    EditText etDescription, etRate, etQuantity, transporter_name;
    ArrayList<CheckBox> checkBoxArrayList = new ArrayList<>();
    ArrayList<LinearLayout> linearLayoutArrayList = new ArrayList<>();
    ArrayList<EditText> editDescriptionArrayList = new ArrayList<>();
    ArrayList<EditText> editQuantityArrayList = new ArrayList<>();
    ArrayList<EditText> editRateArrayList = new ArrayList<>();
    ArrayList<Spinner> spinnerPackateSizeArrayList = new ArrayList<>();
    ArrayList<OrderBookingEntity> databaselist;
    ArrayList<OrderBookingEntity> product_list;
    Button btnPreview;
    TextView tvReferenceNumber;
    Spinner spPackateSize;
    EditText mEditQuantity, etAddress, etdeliveryAddress, mEditRate;
    int currentapiVersion = android.os.Build.VERSION.SDK_INT;
    String mStringExcies = "No";
    ArrayAdapter<String> adapter;
    List<String> productMainArray;
    ArrayList<String> client_name;
    ArrayList<String> arr;
    ArrayList<String> strQuantityArrayList;
    ArrayList<String> strRateArrayList;
    ArrayList<String> strDescriptioArrayList;
    ArrayList<String> strPackateSizeAraayList;
    ArrayList<String> strProductNameArrayList;
    TextView mProductName, medtPackateSize, mLinEditDescription, mLinEditRate, mLinEditQuantity;
    String[] packetSizeArray;
    ArrayList<String> packetSubArray;
    static int outdoor, orderbooking, dailyexpenses, complaint, productquery;
    private RadioGroup mExciesRadioGroup;
    private RadioGroup mVatRaditoGroup, mRadoCstGroup, formRadioGroup;
    private RadioButton mRadioExciesYes, mExciesRadioNo, mRadioVatNo, mRadioVatYes, mRadioCstYes, mRadioCstNo, form1RadioButton, formhRadioButton;
    private String mStringVat = "No";
    private String mStringCst = "No";
    private String strForm = "-";
    private String strModeOfDelivery;
    private String strSpinnerExcies = "-";
    private String strItemName;
    private EditText mEditTextNote;
    private EditText mEditPayment;
    private String strPackateSize;
    private EditText mEditDeliveryShedule;
    private EditText etDate;
    private String[] titles;
    private ArrayAdapter<CharSequence> arrayadapter;
    private String[] titles_grease;
    private String[] titles_industrial_lubricant;
    private AutoCompleteTextView autocompletProduct, mClientName;
    private EditText editQuantity, editContainer;
    private EditText editRate;
    private EditText editDescription;
    private TextView addProductView, viewProduct;
    private View mProductrootView;
    private ArrayList<String> quantitytMainArray;
    private ArrayList<String> ratetMainArray;
    private ArrayList<String> desctMainArray;
    private Spinner spineerProductPackateSize;
    private ViewGroup mProductContainer;
    private ViewGroup mNewProductView;
    private LinearLayout llProductLayout;
    private String stringPackateSize;
    private String strFreightChages;
    private String stringspinnerFormType = "-";
    private String stringspinnerCts = "-";
    private String stringSpinnerBoxCapacity;
    private ImageView imgDelete;
    String boxCapacity, productType, packSize;

    public FragmentDynamicProducts() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(final LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        rootView = inflater.inflate(R.layout.fragment_product_cps, container, false);
        initializeViews();
        invokeBackDatedWebService();
        cleareAllArray();
        getnamesuggestions();
        Cursor cursor = databaseHandler.getProductsByType(getTag());
        if (mProductContainer == null) {
            Toast.makeText(getActivity(), mProductContainer.getChildCount(), Toast.LENGTH_LONG).show();
        }
        product_list = new ArrayList<OrderBookingEntity>();
        //    }
        int count = 0;
        try {
            if (cursor != null) {
                /*mEditPayment.setText(cursor.getString(5));*/
                count = cursor.getCount();
            }
            for (int i = 0; i < count; i++) {
                CheckBox checkBox = new CheckBox(getActivity());
                checkBox.setId(i);
                checkBox.setTag(i);
//                productMainArray.add(cursor.getString(2)); //bhavin from 1 to 2
                //Log.e("select string",""+cursor.getString(1));
                productMainArray.add(cursor.getString(1));
//                checkBox.setText(cursor.getString(2));//bhavin from 1 to 2
                checkBox.setText(cursor.getString(1));
                if (currentapiVersion < 18)
                    checkBox.setPadding(80, 8, 0, 0);
                else if (currentapiVersion > 18)
                    checkBox.setPadding(0, 8, 0, 0);
                checkBox.setLayoutParams(layoutParams);
                checkBoxArrayList.add(checkBox);
                etQuantity = new EditText(getActivity());
                etQuantity.setId(500 + i);
                etQuantity.setHint(R.string.hint_quantity);
                if (!cursor.getString(4).equals("-")) {
                    etQuantity.setText(cursor.getString(3));//bhavin from 3 to 4
                    quantitytMainArray.add(cursor.getString(3)); //bhavin from 3 to 4
                }
                editQuantityArrayList.add(etQuantity);
                etDescription = new EditText(getActivity());
                etDescription.setId(301 + i);
                etDescription.setHint(R.string.hint_description);
                if (!cursor.getString(4).equals("-")) {
//                    etDescription.setText(cursor.getString(5));//bhavin from 4 to 5
                    etDescription.setText(cursor.getString(4));
//                    desctMainArray.add(cursor.getString(5));//bhavin from 4 to 5
                    desctMainArray.add(cursor.getString(4));
                }
                etDescription.setLayoutParams(paramsTv);
                etDescription.setInputType(InputType.TYPE_TEXT_FLAG_MULTI_LINE);
                etDescription.setSingleLine(false);
                etDescription.setImeOptions(EditorInfo.IME_FLAG_NO_ENTER_ACTION);
                editDescriptionArrayList.add(etDescription);
                etRate = new EditText(getActivity());
                etRate.setId(400 + i);
//                etRate.setText(cursor.getString(3));//bhavin from 2 to 3
                etRate.setText(cursor.getString(2));
                ratetMainArray.add(cursor.getString(2));
//                ratetMainArray.add(cursor.getString(3));//bhavin from 2 to 3
                etRate.setHint(R.string.hint_rate);
                etRate.setLayoutParams(paramsTv);
                editRateArrayList.add(etRate);
                titles = getActivity().getResources().getStringArray(R.array.unit_qty_lub_can);
                spPackateSize = new Spinner(getActivity());
                productType = spinner.getSelectedItem().toString();
                packSize = spinnerPackSize.getSelectedItem().toString();
                if (productType.contains("Automotive Lubricant")) {
                    if (packSize.equalsIgnoreCase("CAN")) {
                        titles_industrial_lubricant = getActivity().getResources().getStringArray(R.array.unit_qty_lub_can);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_industrial_lubricant);
                        spPackateSize.setAdapter(arrayadapter);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("CONTAINER")) {
                        titles_industrial_lubricant = getActivity().getResources().getStringArray(R.array.unit_lub_container);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_industrial_lubricant);
                        spPackateSize.setAdapter(arrayadapter);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("BUCKET")) {
                        titles_industrial_lubricant = getActivity().getResources().getStringArray(R.array.unit_qty_lub_bucket);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_industrial_lubricant);
                        spPackateSize.setAdapter(arrayadapter);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("PAIL")) {
                        titles_industrial_lubricant = getActivity().getResources().getStringArray(R.array.unit_qty_lub_pails);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_industrial_lubricant);
                        spPackateSize.setAdapter(arrayadapter);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("BARREL")) {
                        titles_industrial_lubricant = getActivity().getResources().getStringArray(R.array.unit_qty_lub_barrel);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_industrial_lubricant);
                        spPackateSize.setAdapter(arrayadapter);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    }
                } else if (productType.contains("Industrial Lubricant")) {
                    if (packSize.equalsIgnoreCase("CAN")) {
                        titles_industrial_lubricant = getActivity().getResources().getStringArray(R.array.unit_qty_lub_can);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_industrial_lubricant);
                        spPackateSize.setAdapter(arrayadapter);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("CONTAINER")) {
                        titles_industrial_lubricant = getActivity().getResources().getStringArray(R.array.unit_lub_container);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_industrial_lubricant);
                        spPackateSize.setAdapter(arrayadapter);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("BUCKET")) {
                        titles_industrial_lubricant = getActivity().getResources().getStringArray(R.array.unit_qty_lub_bucket);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_industrial_lubricant);
                        spPackateSize.setAdapter(arrayadapter);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("PAIL")) {
                        titles_industrial_lubricant = getActivity().getResources().getStringArray(R.array.unit_qty_lub_pails);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_industrial_lubricant);
                        spPackateSize.setAdapter(arrayadapter);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("BARREL")) {
                        titles_industrial_lubricant = getActivity().getResources().getStringArray(R.array.unit_qty_lub_barrel);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_industrial_lubricant);
                        spPackateSize.setAdapter(arrayadapter);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    }
                } else if (productType.contains("GREASE")) {
                    if (packSize.equalsIgnoreCase("CAN")) {
                        titles_industrial_lubricant = getActivity().getResources().getStringArray(R.array.grease_can);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_industrial_lubricant);
                        spPackateSize.setAdapter(arrayadapter);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("CONTAINER")) {
                        titles_grease = getActivity().getResources().getStringArray(R.array.unit_qty_grease_container);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_grease);
                        spPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("BUCKET")) {
                        titles_grease = getActivity().getResources().getStringArray(R.array.unit_qty_grease_bucket);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_grease);
                        spPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("PAIL")) {
                        titles_grease = getActivity().getResources().getStringArray(R.array.unit_qty_grease_pails);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_grease);
                        spPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    } else if (packSize.equalsIgnoreCase("BARREL")) {
                        titles_grease = getActivity().getResources().getStringArray(R.array.unit_qty_grease_barrel);
                        arrayadapter = new ArrayAdapter<CharSequence>(getContext(), R.layout.support_simple_spinner_dropdown_item, titles_grease);
                        spPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setId(100 + i);
                        spineerProductPackateSize.setAdapter(arrayadapter);
                        spPackateSize.setLayoutParams(paramsTv);
                        spinnerPackateSizeArrayList.add(spPackateSize);
                        editQuantity.setText("");
                    }
                }
                layoutTv = new LinearLayout(getActivity());
                layoutTv.setOrientation(LinearLayout.VERTICAL);
                layoutTv.setLayoutParams(paramsTv);
                layoutTv.setId(200 + i);
                layoutTv.setGravity(Gravity.CENTER);
                layoutTv.setVisibility(View.GONE);
                cursor.moveToNext();
                layoutCps.addView(checkBox);
                layoutTv.addView(spPackateSize);
                layoutTv.addView(etQuantity);
                layoutTv.addView(etRate);
                layoutTv.addView(etDescription);
                layoutCps.addView(layoutTv);
                linearLayoutArrayList.add(layoutTv);
                try {
                    ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(),
                            android.R.layout.simple_spinner_dropdown_item, productMainArray);
                    FilterWithSpaceAdapter<String> adapter1;
                    adapter1 = new FilterWithSpaceAdapter<String>(getActivity(), android.R.layout.simple_list_item_1, productMainArray);
                    autocompletProduct.setAdapter(adapter1);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                btnPreview = (Button) getActivity().findViewById(R.id.btnPreview);

                btnPreview.setPadding(0, 8, 0, 0);
                btnPreview.setTextColor(Color.WHITE);
                btnPreview.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        ArrayList<SubProductAttributes> subProductAttributes = addProductForm();
                        ProductAttributes attributes = getProductAttributes();
                        Cursor cursor1 = databaseHandler.getorderbookingproducts();
                        if (mSpinnerModeOfDilivery.getSelectedItemPosition() == 0) {
                            Toast.makeText(getActivity(), "Please select delivery mode", Toast.LENGTH_LONG).show();
                        } else if ((mEditDeliveryShedule.getText().toString()).isEmpty()) {
                            mEditDeliveryShedule.setFocusable(true);
                            mEditDeliveryShedule.requestFocus();
                            Toast.makeText(getActivity(), "Enter Delvery schedule", Toast.LENGTH_LONG).show();
                        } else if ((mClientName.getText().toString()).isEmpty()) {
                            mClientName.setFocusable(true);
                            mClientName.requestFocus();
                            Toast.makeText(getActivity(), "Enter Client Name", Toast.LENGTH_LONG).show();
                        } else if ((etAddress.getText().toString()).isEmpty()) {
                            etAddress.setFocusable(true);
                            etAddress.requestFocus();
                            Toast.makeText(getActivity(), "Enter Billing Address", Toast.LENGTH_LONG).show();
                        } else if ((etdeliveryAddress.getText().toString()).isEmpty()) {
                            etdeliveryAddress.setFocusable(true);
                            etdeliveryAddress.requestFocus();
                            Toast.makeText(getActivity(), "Enter Delivery Address", Toast.LENGTH_LONG).show();
                        } else if ((etDate.getText().toString()).isEmpty()) {
                            etDate.setFocusable(true);
                            etDate.requestFocus();
                            Toast.makeText(getActivity(), "Please Select Date", Toast.LENGTH_LONG).show();
                        } else if (spinnerPayment.getSelectedItemPosition() == 0) {
                            // mEditPayment.setFocusable(true);
                            //mEditPayment.requestFocus();
                            Toast.makeText(getActivity(), "Please enter payment details", Toast.LENGTH_LONG).show();
                        } else if (mRadioExciesYes.isChecked() && mSpinnerExcies.getSelectedItemPosition() == 0) {
                            Toast.makeText(getActivity(), "Please select excies", Toast.LENGTH_LONG).show();
                        } else if (mRadioCstYes.isChecked() && spinnerCtsEntries.getSelectedItemPosition() == 0) {
                            Toast.makeText(getActivity(), "Please select Cts", Toast.LENGTH_LONG).show();
                        } else if (freightCharges.getSelectedItemPosition() == 0) {
                            Toast.makeText(getActivity(), "Please select freight Charges", Toast.LENGTH_LONG).show();
                        } else if (cursor1.getCount() == 0) {
                            Toast.makeText(getActivity(), "Please Add products", Toast.LENGTH_LONG).show();
                        } else {
                            /*if (checkAttributes(attributes)) {*/
                            //checkFieldsAndSubmit();
                            // databaseHandler.insertOrderEntry(attributes);
                            // LoginSessionManager  loginSessionManager = new LoginSessionManager(getActivity());
//sagar
                            new PDFGenerator(getActivity(),
                                    attributes,
                                    subProductAttributes,
                                    spinner.getSelectedItem().toString(),
                                    spinnerPayment.getSelectedItem().toString(),
                                    product_list);

//getActivity().finish();
                            // }
                        }
                    }
                });
            }
            for (final CheckBox checkBox : checkBoxArrayList) {
                checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        int position = (int) checkBox.getTag();
                        if (isChecked)
                            linearLayoutArrayList.get(position).setVisibility(View.VISIBLE);
                        else
                            linearLayoutArrayList.get(position).setVisibility(View.GONE);
                    }
                });
            }
            if (cursor != null) {
                cursor.close();
            }
        } catch (
                Exception e) {
            e.printStackTrace();
            Toast.makeText(getActivity(), "Please Synchronize Database from Settings.", Toast.LENGTH_LONG).show();
        }
        editContainer.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable mEdit) {
                String text = mEdit.toString();
                Log.e("text",text);
                String pacsize[] = null;
                try {
                    pacsize = stringPackateSize.split(" ");
                } catch (Exception e) {
                    e.printStackTrace();
                }
                String value = spineerProductPackateSize.getSelectedItem().toString();
                if (text.equals("")) {
                    text = "0";
                }
                try {
                    boxCapacity = String.valueOf(spinnerBoxCapacity.getSelectedItem());
                    productType = String.valueOf(spinner.getSelectedItem().toString());
                    if (spinner.getSelectedItem().toString().toLowerCase().contains("Automotive Lubricant".toLowerCase())) {
                        if (boxCapacity.contains("16 Pcs/Box")) {
                            if (value.equalsIgnoreCase("500 ml")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 32));
                            } else if (value.equalsIgnoreCase("1 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 16));
                            } else if (value.equalsIgnoreCase("4 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4));
                            } else if (value.equalsIgnoreCase("5 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4));
                            } else if (value.equalsIgnoreCase("7.5 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 7.5));
                            } else if (value.equalsIgnoreCase("10 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 10));
                            } else if (value.equalsIgnoreCase("15 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 15));
                            } else if (value.equalsIgnoreCase("20 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 20));
                            } else if (value.equalsIgnoreCase("26 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 26));
                            } else if (value.equalsIgnoreCase("50 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 50));
                            } else if (value.startsWith("210 LTRS")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            } else if (value.startsWith("210 LTR HDPE")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            } else if (value.startsWith("210 LTR MS")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            }else {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text)));
                            }
                        } else {
                            if (value.equalsIgnoreCase("500 ml")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 40));
                            } else if (value.equalsIgnoreCase("1 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 20));
                            } else if (value.equalsIgnoreCase("4 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4));
                            } else if (value.equalsIgnoreCase("5 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4));
                            } else if (value.equalsIgnoreCase("7.5 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 7.5));
                            } else if (value.equalsIgnoreCase("10 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 10));
                            } else if (value.equalsIgnoreCase("15 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 15));
                            } else if (value.equalsIgnoreCase("20 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 20));
                            } else if (value.equalsIgnoreCase("26 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 26));
                            } else if (value.equalsIgnoreCase("50 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 50));
                            } else if (value.startsWith("210 LTRS")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            } else if (value.startsWith("210 LTR HDPE")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            } else if (value.startsWith("210 LTR MS")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            }else {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text)));
                            }
                        }
                    } else if (spinner.getSelectedItem().toString().toLowerCase().contains("Industrial Lubricant".toLowerCase())) {
                        if (boxCapacity.contains("16 Pcs/Box")) {
                            if (value.equalsIgnoreCase("500 ml")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 32));
                                Log.e("Value",String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 32));
                            } else if (value.equalsIgnoreCase("1 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 16));
                            } else if (value.equalsIgnoreCase("4 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4));
                            } else if (value.equalsIgnoreCase("5 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4));
                            } else if (value.equalsIgnoreCase("7.5 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 7.5));
                            } else if (value.equalsIgnoreCase("10 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 10));
                            } else if (value.equalsIgnoreCase("15 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 15));
                            } else if (value.equalsIgnoreCase("20 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 20));
                            } else if (value.equalsIgnoreCase("26 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 26));
                            } else if (value.equalsIgnoreCase("50 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 50));
                            } else if (value.startsWith("210 LTRS")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            } else if (value.startsWith("210 LTR HDPE")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            } else if (value.startsWith("210 LTR MS")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            }else {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text)));
                            }
                        } else {
                            if (value.equalsIgnoreCase("500 ml")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 40));
                                Log.e("Data",String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 40));
                            } else if (value.equalsIgnoreCase("1 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 20));
                            } else if (value.equalsIgnoreCase("4 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4));
                            } else if (value.equalsIgnoreCase("5 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4));
                            } else if (value.equalsIgnoreCase("7.5 ltr")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 7.5));
                            } else if (value.equalsIgnoreCase("10 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 10));
                            } else if (value.equalsIgnoreCase("15 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 15));
                            } else if (value.equalsIgnoreCase("20 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 20));
                            } else if (value.equalsIgnoreCase("26 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 26));
                            } else if (value.equalsIgnoreCase("50 LTR")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 50));
                            } else if (value.startsWith("210 LTRS")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            } else if (value.startsWith("210 LTR HDPE")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            } else if (value.startsWith("210 LTR MS")) {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 210));
                            }else {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text)));
                            }
                        }
                    } else {
//                        GREASE
                        if (boxCapacity.contains("16 Pcs/Box")) {
                            if (value.startsWith("500 GRM")) {
                                String data = "0.5";
                                String s = String.valueOf(Float.parseFloat(text) * ((int) ((Float.parseFloat(data) / 1000) * 20)));
                                Log.e("S", s);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 20));
                            } else if (value.startsWith("1 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 10);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 10));
                            } else if (value.startsWith("2 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 5);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 5));
                            } else if (value.startsWith("3 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 5);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 5));
                            } else if (value.startsWith("5 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4));
                            } else if (value.startsWith("7 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * 7);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 7));
                            } else if (value.startsWith("18 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * 18);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 18));
                            } else if (value.startsWith("28 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * 28);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 28));
                            } else if (value.startsWith("180 KG HDPE")) {
                                String s = String.valueOf(Float.parseFloat(text) * 180);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 180));
                            } else if (value.startsWith("180 KG MS")) {
                                String s = String.valueOf(Float.parseFloat(text) * 180);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 180));
                            } else if (value.startsWith("180 LTRS MS --GENERAL")) {
                                String s = String.valueOf(Float.parseFloat(text) * 180);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 180));
                            } else if (value.startsWith("180 LTRS HDPE --RECONDITION - RED YELLOW")) {
                                String s = String.valueOf(Float.parseFloat(text) * 180);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 180));
                            } else if (value.startsWith("180 LTRS HDPE --MS - ECONOMICAL")) {
                                String s = String.valueOf(Float.parseFloat(text) * 180);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 180));
                            }else {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text)));
                            }
                        } else {
                            if (value.startsWith("500 GRM")) {
                                String data = "0.5";
                                String s = String.valueOf(Float.parseFloat(text) * ((int) ((Float.parseFloat(data) / 1000) * 24)));
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 24));
                            } else if (value.startsWith("1 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 12);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 12));
                            } else if (value.startsWith("2 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 6);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 6));
                            } else if (value.startsWith("3 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 6);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 6));
                            } else if (value.startsWith("5 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * Float.parseFloat(pacsize[0]) * 4));
                            } else if (value.startsWith("7 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * 7);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 7));
                            } else if (value.startsWith("18 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * 18);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 18));
                            } else if (value.startsWith("28 KG")) {
                                String s = String.valueOf(Float.parseFloat(text) * 28);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 28));
                            } else if (value.startsWith("180 KG HDPE")) {
                                String s = String.valueOf(Float.parseFloat(text) * 180);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 180));
                            } else if (value.startsWith("180 KG MS")) {
                                String s = String.valueOf(Float.parseFloat(text) * 180);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 180));
                            } else if (value.startsWith("180 LTRS MS --GENERAL")) {
                                String s = String.valueOf(Float.parseFloat(text) * 180);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 180));
                            } else if (value.startsWith("180 LTRS HDPE --RECONDITION - RED YELLOW")) {
                                String s = String.valueOf(Float.parseFloat(text) * 180);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 180));
                            } else if (value.startsWith("180 LTRS HDPE --MS - ECONOMICAL")) {
                                String s = String.valueOf(Float.parseFloat(text) * 180);
                                editQuantity.setText(String.valueOf(Float.parseFloat(text) * 180));
                            }else {
                                editQuantity.setText(String.valueOf(Float.parseFloat(text
                                )));
                            }
                        }
                    }
                } catch (
                        Exception e) {
                    e.printStackTrace();
                }
            }

            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });
        return rootView;
    }

    private void cleareAllArray() {
        productMainArray.clear();
        desctMainArray.clear();
        quantitytMainArray.clear();
        ratetMainArray.clear();
    }

    /**
     * get products attributes
     *
     * @return
     */
    private ProductAttributes getProductAttributes() {
        ProductAttributes attributes = new ProductAttributes();
        /*Log.e("strId", "" + str);*/
        /*attributes.setEntryId(str);*/
        attributes.setToName(mClientName.getText().toString());
        attributes.setAddress(etAddress.getText().toString());
        attributes.setDeliveryAddress(etdeliveryAddress.getText().toString());
        attributes.setPackateSize(strPackateSize);
        attributes.setItem(strItemName);
        attributes.setRate(spinnerPayment.getSelectedItem().toString());
        //  attributes.setPayment(mEditPayment.getText().toString());
        attributes.setFreightCharges(strFreightChages);
        attributes.setDeliveryOn(mEditDeliveryShedule.getText().toString());
        attributes.setReferenceNumber(tvReferenceNumber.getText().toString());
        attributes.setDeliveryMode(strModeOfDelivery);
        attributes.setTransportername(transporter_name.getText().toString());
        attributes.setPaymentMode(strModeOfDelivery);
        attributes.setProductIndex(spinner.getSelectedItemPosition());
        attributes.setBoxCapacity(spinnerBoxCapacity.getSelectedItem().toString());
        attributes.setPayment(spinnerPayment.getSelectedItem().toString());
        attributes.setExcise(strSpinnerExcies);
        attributes.setCst(mStringCst);
        attributes.setCstPercent(stringspinnerCts);
        attributes.setVat(mStringVat);
        attributes.setNote(mEditTextNote.getText().toString());
        attributes.setIsExcies(mStringExcies);
        attributes.setFormType(stringspinnerFormType);
        attributes.setDate(etDate.getText().toString());
        return attributes;
    }

    /**
     * add product to form
     *
     * @return
     */
    public ArrayList<SubProductAttributes> addProductForm() {
        ArrayList<SubProductAttributes> attributesArrayList = new ArrayList<>();
        SubProductAttributes attributes;
        for (int i = 0; i < product_list.size(); i++) {
            attributes = new SubProductAttributes();
            String quantity = putSpaceIfNull(product_list.get(i).getQuantity());
            String price = putSpaceIfNull(product_list.get(i).getRate());
            String description = putSpaceIfNull(product_list.get(i).getDescription());
            String strPktSize = putSpaceIfNull(product_list.get(i).getPacketsize());
            attributes.setName(product_list.get(i).getClient_name());
            attributes.setType(getTag());
            attributes.setQuantity(quantity);
            attributes.setPrice(price);
            attributes.setDescription(description);
            attributes.setPackateSize(strPktSize);
            attributesArrayList.add(attributes);
        }
        return attributesArrayList;
    }

    private String putSpaceIfNull(String str) {
        if (str.isEmpty() || str.trim().length() <= 0)
            return " ";
        else
            return str;
    }

    private void initializeViews() {
        editQuantity = (EditText) getActivity().findViewById(R.id.editQuantity);
        editContainer = (EditText) getActivity().findViewById(R.id.editContainer);
        spineerProductPackateSize = (Spinner) getActivity().findViewById(R.id.spinnerUnitQuantity);
        packetSizeArray = getResources().getStringArray(R.array.unit_qty_lub_can);
        packetSubArray = new ArrayList<String>
                (Arrays.asList(Arrays.copyOfRange(packetSizeArray, 0, 9)));
        productMainArray = new ArrayList<>();
        client_name = new ArrayList<>();
        quantitytMainArray = new ArrayList<>();
        ratetMainArray = new ArrayList<>();
        desctMainArray = new ArrayList<>();
        arr = new ArrayList<String>();
        autocompletProduct = (AutoCompleteTextView) getActivity().findViewById(R.id.autocompletProduct);
        mClientName = (AutoCompleteTextView) getActivity().findViewById(R.id.mClientName);
        adapter = new ArrayAdapter<String>
                (getActivity(), android.R.layout.select_dialog_item, arr);
        transporter_name = (EditText) getActivity().findViewById(R.id.edittransporter_name);
        //  mClientName.setAdapter(new OutdoorEntryActivity.GooglePlacesAutocompleteAdapter(this, R.layout.address_list_item));
        mEditDeliveryShedule = (EditText) getActivity().findViewById(R.id.mEditDeliveryShedule);
        mEditTextNote = (EditText) getActivity().findViewById(R.id.mEditTextNote);
        mLinearlayoutForm = (LinearLayout) getActivity().findViewById(R.id.mLinearlayoutForm);
        textCts = (TextView) getActivity().findViewById(R.id.textCts);
        formRadioGroup = (RadioGroup) getActivity().findViewById(R.id.formRadioGroup);
        mExciesRadioGroup = (RadioGroup) getActivity().findViewById(R.id.mTextExciesRadioGroup);
        mVatRaditoGroup = (RadioGroup) getActivity().findViewById(R.id.mTextVaRaditoGroup);
        mRadoCstGroup = (RadioGroup) getActivity().findViewById(R.id.mTextCstGroup);
        mRadioExciesYes = (RadioButton) getActivity().findViewById(R.id.mRadioExciesYes);
        mExciesRadioNo = (RadioButton) getActivity().findViewById(R.id.mExciesRadioNo);
        mRadioVatYes = (RadioButton) getActivity().findViewById(R.id.mRadioVatYes);
        mRadioVatNo = (RadioButton) getActivity().findViewById(R.id.mRadioVatNo);
        mRadioCstNo = (RadioButton) getActivity().findViewById(R.id.mRadioCstNo);
        mRadioCstYes = (RadioButton) getActivity().findViewById(R.id.mRadioCstYes);
        formhRadioButton = (RadioButton) getActivity().findViewById(R.id.formhRadioButton);
        form1RadioButton = (RadioButton) getActivity().findViewById(R.id.form1RadioButton);
        etDate = (EditText) getActivity().findViewById(R.id.etDate);
        mEditQuantity = (EditText) getActivity().findViewById(R.id.mEditQuantity);
        etAddress = (EditText) getActivity().findViewById(R.id.etAddress);
        etdeliveryAddress = (EditText) getActivity().findViewById(R.id.etdeliveryAddress);
        tvReferenceNumber = (TextView) getActivity().findViewById(R.id.tvReferenceId);
        mEditPayment = (EditText) getActivity().findViewById(R.id.mEditPayment);
        spinner = (Spinner) getActivity().findViewById(R.id.spinnerProductList);
        spinnerBoxCapacity = (Spinner) getActivity().findViewById(R.id.spinnerBoxCapacity);
        spinnerPayment = (Spinner) getActivity().findViewById(R.id.spinnerPayment);
        mSpinnerExcies = (Spinner) getActivity().findViewById(R.id.mSpinnerExcies);
        mSpinnerModeOfDilivery = (Spinner) getActivity().findViewById(R.id.mSpinnerModeOfDilivery);
        spinnerItemName = (Spinner) getActivity().findViewById(R.id.spinnerItemName);
        freightCharges = (Spinner) getActivity().findViewById(R.id.freightCharges);
        spinnerFormType = (Spinner) getActivity().findViewById(R.id.spinnerFormType);
        spinnerCtsEntries = (Spinner) getActivity().findViewById(R.id.spinnerCtsEntries);
        spinnerPackSize = (Spinner) getActivity().findViewById(R.id.spinnerPackSize);
        //add view new
        strQuantityArrayList = new ArrayList<>();
        strRateArrayList = new ArrayList<>();
        strDescriptioArrayList = new ArrayList<>();
        strProductNameArrayList = new ArrayList<>();
        strPackateSizeAraayList = new ArrayList<>();
        spinnerPackateSize = (Spinner) getActivity().findViewById(R.id.spinnerPackateSize);
        mProductContainer = (ViewGroup) getActivity().findViewById(R.id.mProductContainer);
        editQuantity = (EditText) getActivity().findViewById(R.id.editQuantity);
        editContainer = (EditText) getActivity().findViewById(R.id.editContainer);
        editRate = (EditText) getActivity().findViewById(R.id.editRate);
        editDescription = (EditText) getActivity().findViewById(R.id.editDescription);
        addProductView = (TextView) getActivity().findViewById(R.id.addProductView);
        viewProduct = (TextView) getActivity().findViewById(R.id.viewProduct);
        addProductView.setOnClickListener(this);
        viewProduct.setOnClickListener(this);
        autocompletProduct.setOnItemClickListener(this);
        mSpinnerModeOfDilivery.setOnItemSelectedListener(this);
        freightCharges.setOnItemSelectedListener(this);
        spinnerPackateSize.setOnItemSelectedListener(this);
        spineerProductPackateSize.setOnItemSelectedListener(this);
        spinnerItemName.setOnItemSelectedListener(this);
        mSpinnerExcies.setOnItemSelectedListener(this);
        spinnerFormType.setOnItemSelectedListener(this);
        spinnerCtsEntries.setOnItemSelectedListener(this);
        etDate.setOnClickListener(this);
        layoutCps = (LinearLayout) rootView.findViewById(R.id.cps_root_layout);
        mExciesRadioGroup.setOnCheckedChangeListener(this);
        formRadioGroup.setOnCheckedChangeListener(this);
        mVatRaditoGroup.setOnCheckedChangeListener(this);
        mRadoCstGroup.setOnCheckedChangeListener(this);
        layoutParams = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        paramsTv = new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, TableRow.LayoutParams.WRAP_CONTENT);
        paramsTv.setMargins(8, 8, 8, 8);
        databaseHandler = new DatabaseHandler(getActivity());
    }

    @Override
    public void onCheckedChanged(RadioGroup group, int checkedId) {
        if (checkedId == R.id.mRadioExciesYes) {
            mStringExcies = "Yes";
            mSpinnerExcies.setVisibility(View.VISIBLE);
        } else if (checkedId == R.id.mExciesRadioNo) {
            mSpinnerExcies.setVisibility(View.GONE);
            mStringExcies = "No";
            strSpinnerExcies = "-";
        } else if (checkedId == R.id.mRadioVatYes) {
            mStringVat = "Yes";
            strForm = "-";
            mRadioCstNo.setChecked(true);
            mLinearlayoutForm.setVisibility(View.GONE);
        } else if (checkedId == R.id.mRadioVatNo) {
            mStringVat = "No";
            mRadioCstYes.setChecked(true);
        } else if (checkedId == R.id.mRadioCstYes) {
            mStringCst = "Yes";
            stringspinnerFormType = "-";
            spinnerCtsEntries.setVisibility(View.VISIBLE);
            mLinearlayoutForm.setVisibility(View.GONE);
        } else if (checkedId == R.id.mRadioCstNo) {
            mStringCst = "No";
            stringspinnerCts = "-";
            spinnerCtsEntries.setVisibility(View.GONE);
            if (mRadioVatNo.isChecked() && mRadioCstNo.isChecked()) {
                mLinearlayoutForm.setVisibility(View.VISIBLE);
            } else {
                mLinearlayoutForm.setVisibility(View.GONE);
            }
        } else if (checkedId == R.id.formhRadioButton) {
            strForm = "Form-H";
        } else if (checkedId == R.id.form1RadioButton) {
            strForm = "Form-1";
        }
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        //Log.e("parent", "" + parent.toString());
        if (parent == mSpinnerModeOfDilivery) {
            strModeOfDelivery = parent.getSelectedItem().toString();
        } else if (parent == mSpinnerExcies) {
            if (parent.getSelectedItemPosition() == 0) {
                strSpinnerExcies = "-";
            } else {
                strSpinnerExcies = parent.getSelectedItem().toString();
            }
        } else if (parent == freightCharges) {
            strFreightChages = parent.getSelectedItem().toString();
            //Log.e("strFreightChages", "" + strFreightChages);
        } else if (parent == spinnerItemName) {
            strItemName = parent.getSelectedItem().toString();
        } else if (parent == spinnerPackateSize) {
            strPackateSize = parent.getSelectedItem().toString();
        } else if (parent == spineerProductPackateSize) {
            String p = parent.getSelectedItem().toString();
            if (p.startsWith("500")) {
                stringPackateSize = "0.5";
            } else {
                stringPackateSize = parent.getSelectedItem().toString();
                editContainer.setText("");
            }
        } else if (parent == spinnerFormType) {
            stringspinnerFormType = parent.getSelectedItem().toString();
        } else if (parent == spinnerCtsEntries) {
            stringspinnerCts = parent.getSelectedItem().toString();
        } else if (parent == spinnerBoxCapacity) {
            stringSpinnerBoxCapacity = parent.getSelectedItem().toString();
            editContainer.setText("");
        } else if (parent == spinnerPackSize) {
            packSize = parent.getSelectedItem().toString();
            editContainer.setText("");
        }
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.etDate:
                final Calendar newCalendar = Calendar.getInstance();
                DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        Calendar date = Calendar.getInstance();
                        date.set(year, monthOfYear, dayOfMonth);
                        long timeInMilliseconds = 0, timeInMilliseconds2 = 0;
                        String givenDateString = dayOfMonth + "-" + monthOfYear + "-" + year;
                        String givenDateString2 = newCalendar.get(Calendar.DAY_OF_MONTH) - 7 + "-" + newCalendar.get(Calendar.MONTH) + "-" + newCalendar.get(Calendar.YEAR);
                        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                        try {
                            Date mDate = sdf.parse(givenDateString);
                            timeInMilliseconds = mDate.getTime();
                            System.out.println("Date in milli :: " + timeInMilliseconds);
                            Date mDate2 = sdf.parse(givenDateString2);
                            timeInMilliseconds2 = mDate2.getTime();
                            System.out.println("Date in milli :: " + timeInMilliseconds2);
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                        /*if (timeInMilliseconds < timeInMilliseconds2) {
                            Toast.makeText(getActivity(), "Selected date cannot be less than 7 days from today's date.", Toast.LENGTH_LONG).show();
                        } else {*/
                        etDate.setText(new SimpleDateFormat("dd-MM-yyyy").format(date.getTime()));
//                        }
                    }
                }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
                DatePicker datePicker = datePickerDialog.getDatePicker();
                Calendar cal = Calendar.getInstance();
//                cal.add(Calendar.DATE, -25);
                cal.add(Calendar.DATE, 0 - orderbooking);
                datePicker.setMinDate(cal.getTimeInMillis());
                datePicker.setMaxDate(System.currentTimeMillis());
                datePickerDialog.show();
                break;
            case R.id.addProductView:
                /*ArrayList<SubProductAttributes> subProductAttributes = addProductForm();*/
                databaselist = new ArrayList<OrderBookingEntity>();
                OrderBookingEntity entity = new OrderBookingEntity();
                if (spinner.getSelectedItemPosition() == 1) {
                    if (!checkEmpty(autocompletProduct.getText().toString())
                            && !checkEmpty(editQuantity.getText().toString())
                            && !checkEmpty(editRate.getText().toString()) &&
                            !checkEmpty(editDescription.getText().toString()) &&
                            !checkEmpty(editContainer.getText().toString())) {
                        strProductNameArrayList.add(autocompletProduct.getText().toString());
                        strQuantityArrayList.add(editQuantity.getText().toString());
                        strRateArrayList.add(editRate.getText().toString());
                        strDescriptioArrayList.add(editDescription.getText().toString());
                        strPackateSizeAraayList.add(stringPackateSize);
                        mProductContainer.removeAllViews();
                        entity.setProductname(autocompletProduct.getText().toString());
                        entity.setQuantity(editQuantity.getText().toString());
                        entity.setRate(editRate.getText().toString());
                        entity.setDescription(editDescription.getText().toString());
                        entity.setPacketsize(stringPackateSize);
                        entity.setPackSize(packSize);
                        entity.setContainer(editContainer.getText().toString());
                        entity.setIsautomotive(true);
                        entity.setProducttype(spinner.getSelectedItem().toString());
                        product_list.add(entity);
                        databaseHandler.insertorderentryProducts(product_list);
//                       // for (int i = 0; i < product_list.size(); i++) {
//                        Cursor c=databaseHandler.getorderbookingproducts();
//        for(int j=0;j<c.getCount();j++){
//
//                            showProductViewView(j,c);
//            c.moveToNext();
//                        }
                    } else {
                        Toast.makeText(getContext(), "Please fill all details", Toast.LENGTH_LONG).show();
                    }
                } else {
                    if (!checkEmpty(autocompletProduct.getText().toString())
                            && !checkEmpty(editQuantity.getText().toString())
                            && !checkEmpty(editRate.getText().toString()) &&
                            !checkEmpty(editDescription.getText().toString())) {
                        strProductNameArrayList.add(autocompletProduct.getText().toString());
                        strQuantityArrayList.add(editQuantity.getText().toString());
                        strRateArrayList.add(editRate.getText().toString());
                        strDescriptioArrayList.add(editDescription.getText().toString());
                        strPackateSizeAraayList.add(stringPackateSize);
                        mProductContainer.removeAllViews();
                        entity.setProductname(autocompletProduct.getText().toString());
                        entity.setQuantity(editQuantity.getText().toString());
                        entity.setRate(editRate.getText().toString());
                        entity.setDescription(editDescription.getText().toString());
                        entity.setPacketsize(stringPackateSize);
                        entity.setPackSize(packSize);
                        entity.setIsautomotive(false);
                        entity.setProducttype(spinner.getSelectedItem().toString());
                        entity.setContainer(editContainer.getText().toString());
                        //entity.setContainer("");
                        product_list.add(entity);
                        databaseHandler.insertorderentryProducts(product_list);
                        // for (int i = 0; i < product_list.size(); i++) {
//                        Cursor c=databaseHandler.getorderbookingproducts();
//                        for(int j=0;j<c.getCount();j++){
//
//                            showProductViewView(j,c);
//                            c.moveToNext();
//                        }
                    } else {
                        Toast.makeText(getContext(), "Please fill all details", Toast.LENGTH_LONG).show();
                    }
                }
                mProductContainer.removeAllViews();
                Cursor c = databaseHandler.getorderbookingproducts();
                for (int j = 0; j < c.getCount(); j++) {
                    showProductViewView(j, c);
                    c.moveToNext();
                }
                cleareEditText();
                break;
            case R.id.viewProduct:
                break;
        }
    }

    private void cleareEditText() {
        editDescription.setText("");
        autocompletProduct.setText("");
        editRate.setText("");
        editQuantity.setText("");
        if (spinner.getSelectedItemPosition() == 1) {
            editContainer.setText("");
            //  editContainer.setVisibility(View.GONE);
        }
    }

    private boolean checkEmpty(String s) {
        return s.isEmpty();
    }

    private void showProductViewView(int i, Cursor c) {
        mNewProductView = (ViewGroup) LayoutInflater.from(getActivity()).inflate(R.layout.fragment_add_product_row, mProductContainer, false);
        llProductLayout = (LinearLayout) mNewProductView.findViewById(R.id.llProductLayout);
        mProductName = (TextView) mNewProductView.findViewById(R.id.mProductName);
        medtPackateSize = (TextView) mNewProductView.findViewById(R.id.medtPackateSize);
        mLinEditQuantity = (TextView) mNewProductView.findViewById(R.id.mLinEditQuantity);
        mLinEditRate = (TextView) mNewProductView.findViewById(R.id.mLinEditRate);
        mLinEditDescription = (TextView) mNewProductView.findViewById(R.id.mLinEditDescription);
        imgDelete = (ImageView) mNewProductView.findViewById(R.id.imgDelete);
        llProductLayout.setTag(i);
        imgDelete.setTag(i);
        // mProductContainer.removeAllViews();
        product_list.clear();
        mProductName.setText(c.getString(1));
        medtPackateSize.setText(c.getString(2));
        mLinEditQuantity.setText(c.getString(4));
        mLinEditRate.setText(c.getString(5));
        mLinEditDescription.setText(c.getString(6));
        OrderBookingEntity ent = new OrderBookingEntity();
        ent.setProducttype(c.getString(0));
        ent.setProductname(c.getString(1));
        ent.setPacketsize(c.getString(2));
        ent.setContainer(c.getString(3));
        ent.setQuantity(c.getString(4));
        ent.setRate(c.getString(5));
        ent.setDescription(c.getString(6));
        databaselist.add(ent);
//
//        mProductName.setText(product_list.get(i).getProductname());
//        medtPackateSize.setText(product_list.get(i).getPacketsize());
//        mLinEditQuantity.setText(product_list.get(i).getQuantity());
//        mLinEditRate.setText(product_list.get(i).getRate());
//        mLinEditDescription.setText(product_list.get(i).getDescription());
        mProductContainer.addView(mNewProductView, i);
        llProductLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int viewPos = (int) v.getTag();
                showAlertDialog(viewPos);
            }
        });
        imgDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int viewPos = (int) v.getTag();
                showAlertDialog(viewPos);
            }
        });
    }

    /**
     * alert dialog to remove image after captured
     *
     * @param viewPos
     */
    public void showAlertDialog(final int viewPos) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setMessage("Remove View");
        builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                Cursor c = databaseHandler.getorderbookingproducts();
                if (c.getCount() > 1) {
                    mProductContainer.removeViewAt(viewPos);
                    //  strProductNameArrayList.remove(viewPos);
                    //  strPackateSizeAraayList.remove(viewPos);
                    //  strQuantityArrayList.remove(viewPos);
                    // strRateArrayList.remove(viewPos);
                    // strDescriptioArrayList.remove(viewPos);
                    databaseHandler.deleteOrderbookingproduct(databaselist.get(viewPos).getProductname());
                    // product_list.remove(viewPos);
                } else {
                    mProductContainer.removeAllViews();
                    // strProductNameArrayList.clear();
                    //strPackateSizeAraayList.clear();
                    // strQuantityArrayList.clear();
                    // strRateArrayList.clear();
                    // strDescriptioArrayList.clear();
                    databaseHandler.deleteorderbookingproducts();
                    //  product_list.clear();
                }
                dialog.dismiss();
//                for(int j=0;j<c.getCount();j++){
//
//                    showProductViewView(j,c);
//                    c.moveToNext();
//                }
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        String selection = (String) parent.getItemAtPosition(position);
        int pos = -1;
        for (int i = 0; i < productMainArray.size(); i++) {
            String item = productMainArray.get(i);
            if (item.equals(selection)) {
                pos = i;
                break;
            }
        }
        if (quantitytMainArray.size() < pos) {
            editQuantity.setText("1");
        } else {
            editQuantity.setText(quantitytMainArray.get(pos));
        }
        editRate.setText(ratetMainArray.get(pos));
        editDescription.setText(desctMainArray.get(pos));
    }

    /**
     * web Service for name suggestion
     */
    private void getnamesuggestions() {
        final ProgressDialogManager dialogManager = new ProgressDialogManager(getActivity());
        dialogManager.showDialog();
        LoginSessionManager loginSessionManager = new LoginSessionManager(getActivity());
        RequestParams params = new RequestParams();
        // params.put("name", name);
        params.put("sales_person_id", loginSessionManager.getUserId());
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        client.post(Constants.GET_CUSTOMER_NAME_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                dialogManager.hideDialog();
                // showInfoDialog("Error", "Some error occurred.");
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable,
                                  JSONObject errorResponse) {
                dialogManager.hideDialog();
                //   showInfoDialog("Error","Some error occurred.");
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                dialogManager.hideDialog();
                try {
                    if (response.getString("return_code").equals("2")) {
//                            JSONArray jsonArray = response.getJSONArray("data");
//                            for (int i = 0; i < jsonArray.length(); i++) {
//                                arr.add(jsonArray.getString(i));
//                            }
                        JSONArray jsonArray = response.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            arr.add(jsonObject.getString("company_name"));
                        }
                        mClientName.setAdapter(adapter);
                    } else {
                        // showInfoDialog("Error",response.getString("error_msg"));
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        if (savedInstanceState != null) {
            stringPackateSize = savedInstanceState.getString("stringPackateSize");
        }
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (stringPackateSize != null) {
            outState.putBoolean("ISstringPackateSize", true);
            outState.putString("stringPackateSize", stringPackateSize);
        } else {
            outState.putBoolean("ISstringPackateSize", false);
        }
    }

    /**
     * web service which allowed tpo select past 6 days
     */
    public static void invokeBackDatedWebService() {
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
                    complaint = Integer.parseInt(days.getCompliant());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }
}