package com.scube.msl.activities;

import android.content.Context;
import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.maps.model.LatLng;
import com.scube.msl.R;
import com.scube.msl.network.Connector;
import com.scube.msl.pojos.OrderBookingEntity;
import com.scube.msl.pojos.OutdoorEntry;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.DatabaseHandler;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class OutdoorEntryDisplayActivity extends AppCompatActivity {
    private static final String TAG = "MyTag";
    private static final String PLACES_API_BASE = "https://maps.googleapis.com/maps/api/place";
    private static final String TYPE_AUTOCOMPLETE = "/autocomplete";
    private static final String API_KEY = "AIzaSyA223ZUqOvNbC8lck50wxXASzqb9FlxXLw";
    private static final String OUT_JSON = "/json";
    final int PLACE_AUTOCOMPLETE_REQUEST_CODE = 1001;
    public ArrayList<OutdoorEntry> outdoorEntries = new ArrayList<OutdoorEntry>();
    TextView etDate, etContactPerson, etContactPersonEmail, etDesignation, etContactPersonNumber, etProductRecommended, etExpectedVolume, etPotentialVolume, etMom;
    TextView etLocation, etCompanyName;
    ArrayAdapter<String> adapter;
    Toolbar toolbar;
    ArrayList<String> arr;
    TextView tvNewEntryId;
    ImageView fullScreenImage;
    ImageView ivVisitingCard;
    Boolean visible = false;
    CheckBox cbImage;
    RelativeLayout rl_top;
    ScrollView scrollView;
    TextView spinnerEntryStatus, spinnerQuantity, spinnerPayment, spinnerBusinessType, et_userId, tv_image;
    EditText[] editTexts;
    Button btnSubmit, btnClear;
    ImageView img_go;
    LoginSessionManager loginSessionManager;
    String gPlaceId = null;
    LatLng queriedLocation;
    Connector connector;
    String initials = "", str, customer_id = "";
    Uri uri = null;
    File imageFile;
    int currentapiVersion = android.os.Build.VERSION.SDK_INT;
    ArrayList<OrderBookingEntity> name_list;
    DatabaseHandler handler;
    //    public BusinessTypeAdapter businessTypeAdapter;
    Pattern regex = Pattern.compile("[$&+,:;=\\\\?@#|/'<>.^*()%!-]");
    private Context mContext;
    private GoogleApiClient googleApiClient;
    private int PICK_IMAGE_REQUEST = 1;
    private int REQUEST_IMAGE_CAPTURE = 2;
    private String uploadedImgPath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outdoor_entry_display);
        mContext = this;
        toolbar = (Toolbar) findViewById(R.id.toolbarComplaints);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        initializeViews();
        Bundle data = getIntent().getExtras();
        if (data != null) {
            if (data.containsKey("entry_id")) {
                tvNewEntryId.setText(data.getString("entry_id"));
                etCompanyName.setText(data.getString("company_name"));
                etLocation.setText(data.getString("location"));
                etContactPerson.setText(data.getString("contact_person"));
                etContactPersonEmail.setText(data.getString("cp_email"));
                etDesignation.setText(data.getString("designation"));
                etContactPersonNumber.setText(data.getString("cp_number"));
                etProductRecommended.setText(data.getString("product_recommended"));
                etDate.setText(data.getString("date"));
                etMom.setText(data.getString("mom"));
                spinnerQuantity.setText(data.getString("category"));
                spinnerBusinessType.setText(data.getString("type_of_business"));
                spinnerPayment.setText(data.getString("payment_category"));
                spinnerEntryStatus.setText(data.getString("entry_status"));
                etDate.setText(data.getString("date"));
                et_userId.setText(data.getString("entry_id"));
                if (!data.getString("file_path").equals("null")) {
                    Picasso.Builder builder = new Picasso.Builder(this);
                    builder.listener(new Picasso.Listener() {
                        @Override
                        public void onImageLoadFailed(Picasso picasso, Uri uri, Exception exception) {
                            ivVisitingCard.setVisibility(View.GONE);
                            tv_image.setVisibility(View.GONE);
                            exception.printStackTrace();
                        }
                    });
                    ivVisitingCard.setVisibility(View.VISIBLE);
                    tv_image.setVisibility(View.VISIBLE);
                    builder.build().load(data.getString("file_path").replaceAll(" ", "%20")).into(ivVisitingCard);
                } else {
                    ivVisitingCard.setVisibility(View.GONE);
                    tv_image.setVisibility(View.GONE);
                }
                final String imgLink = data.getString("file_path");
                ivVisitingCard.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        enlargeImage(imgLink);
                    }
                });
            }
        }
    }
    /**
     * onclick of imagview it will resize into larger view
     * @param filePath location of file
     */
    public void enlargeImage(String filePath) {
        // TODO Auto-generated method stub
        AlertDialog.Builder alertadd = new AlertDialog.Builder(
                mContext);
        LayoutInflater factory = LayoutInflater.from(mContext);
        final View view = factory.inflate(R.layout.custom, null);
        ImageView image = (ImageView) view.findViewById(R.id.imageView);
        //
        Picasso.Builder builder = new Picasso.Builder(this);
        builder.listener(new Picasso.Listener() {
            @Override
            public void onImageLoadFailed(Picasso picasso, Uri uri, Exception exception) {
                Toast.makeText(mContext, "Image Not Avaliable", Toast.LENGTH_SHORT).show();
                exception.printStackTrace();
            }
        });
        builder.build().load(filePath.replaceAll(" ", "%20")).into(image);
        alertadd.setView(view);
        alertadd.setNeutralButton("ok", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dlg, int sumthin) {
            }
        });
        alertadd.show();
    }

    @Override
    public void onBackPressed() {
        if (visible) {
            toggleViews();
        } else {
            super.onBackPressed();
        }
    }

    /**
     * switch buttons for on and off
     */
    private void toggleViews() {
        rl_top.setVisibility(View.VISIBLE);
        scrollView.setVisibility(View.VISIBLE);
        toolbar.setVisibility(View.VISIBLE);
        fullScreenImage.setVisibility(View.GONE);
        visible = false;
    }

    private void initializeViews() {
        arr = new ArrayList<String>();
        name_list = new ArrayList<OrderBookingEntity>();
        etCompanyName = (TextView) findViewById(R.id.etCompanyName);
        et_userId = (TextView) findViewById(R.id.et_userId);
        etLocation = (TextView) findViewById(R.id.etLocation);
        etDate = (TextView) findViewById(R.id.etDate);
        etContactPerson = (TextView) findViewById(R.id.etContactPerson);
        etContactPersonEmail = (TextView) findViewById(R.id.etContactPersonEmail);
        etDesignation = (TextView) findViewById(R.id.etDesignation);
        etContactPersonNumber = (TextView) findViewById(R.id.etContactPersonNumber);
        etProductRecommended = (TextView) findViewById(R.id.etProductRecommended);
        etMom = (TextView) findViewById(R.id.etMom);
        tvNewEntryId = (TextView) findViewById(R.id.tvNewEntryId);
        spinnerBusinessType = (TextView) findViewById(R.id.spinnerBusinessTypes);
        spinnerQuantity = (TextView) findViewById(R.id.spinnerQuantity);
        spinnerPayment = (TextView) findViewById(R.id.spinnerPayment);
        spinnerEntryStatus = (TextView) findViewById(R.id.spinnerEntryStatus);
        ivVisitingCard = (ImageView) findViewById(R.id.ivVisitingCard);
        fullScreenImage = (ImageView) findViewById(R.id.fullScreenImage);
        rl_top = (RelativeLayout) findViewById(R.id.rl_top);
        scrollView = (ScrollView) findViewById(R.id.scrollView);
        tv_image = (TextView) findViewById(R.id.tv_image);
    }
}
