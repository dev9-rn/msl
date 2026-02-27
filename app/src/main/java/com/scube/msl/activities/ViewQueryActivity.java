package com.scube.msl.activities;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.scube.msl.R;
import com.scube.msl.pojos.ProductQuery;
import com.scube.msl.utils.DatabaseHandler;
import com.squareup.picasso.Picasso;

import java.text.SimpleDateFormat;

public class ViewQueryActivity extends AppCompatActivity {
    TextView tvQueryId, tvName, tvEmailId, tvContact, tvPriority,
            tvDetailsOfQuery, tvApplicationOfProduct, tvsampleCollected,
            tvRequirements, tvsuppliername, tvrecommendedAction, tvRemarks, tvResStatus, tvActiontaken, tvAttachment, tvLastUpdated;
    ProductQuery productQuery;
    ImageView imageView;
    Toolbar toolbar;
    private Context mContext;
    private SimpleDateFormat iso8601Format;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_query);
        mContext = this;
        initializeViews();
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbarComplaints);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        iso8601Format = new SimpleDateFormat("dd-MMM-yyyy");
        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null && intent.getStringExtra("query_id") != null) {
            DatabaseHandler handler = new DatabaseHandler(mContext);
            productQuery = handler.getParticularQuery(intent.getStringExtra("query_id"));
            displayQuery(productQuery);
        }
    }
    private void initializeViews() {
        tvQueryId = (TextView) findViewById(R.id.query_id_tv);
        tvName = (TextView) findViewById(R.id.customer_name_tv);
        tvEmailId = (TextView) findViewById(R.id.customer_email_tv);
        tvContact = (TextView) findViewById(R.id.customer_contact_tv);
        tvPriority = (TextView) findViewById(R.id.priority_tv);
        tvDetailsOfQuery = (TextView) findViewById(R.id.detailsOfQuery_tv);
        tvApplicationOfProduct = (TextView) findViewById(R.id.application_Of_Product_tv);
        tvsampleCollected = (TextView) findViewById(R.id.sample_collected_tv);
        tvRequirements = (TextView) findViewById(R.id.requirement_tv);
        tvsuppliername = (TextView) findViewById(R.id.supplier_name_tv);
        tvrecommendedAction = (TextView) findViewById(R.id.action_tv);
        tvResStatus = (TextView) findViewById(R.id.res_status_tv);
        tvActiontaken = (TextView) findViewById(R.id.res_action_tv);
        tvAttachment = (TextView) findViewById(R.id.attachment_tv);
        tvLastUpdated = (TextView) findViewById(R.id.update_date_tv);
        tvRemarks = (TextView) findViewById(R.id.remark_tv);
        imageView = (ImageView) findViewById(R.id.iv);
    }
    private void displayQuery(final ProductQuery productQuery) {
        tvQueryId.setText(productQuery.getQueryId());
        tvName.setText(productQuery.getCustomerName());
        if (productQuery.getCustomerEmail().equalsIgnoreCase("null") ) {
            tvEmailId.setText("N/A");
        } else {
            tvEmailId.setText(productQuery.getCustomerEmail());
        }
        if (productQuery.getCustomerPhone().equalsIgnoreCase("null")) {
            tvContact.setText("N/A");
        } else {
            tvContact.setText(productQuery.getCustomerPhone());
        }
        tvPriority.setText(productQuery.getPriority());
        tvDetailsOfQuery.setText(productQuery.getQueryDetails());
        tvApplicationOfProduct.setText(productQuery.getProductApplication());
        if (productQuery.getSampleCollected().equals(0)) {
            tvsampleCollected.setText("N/A");
        } else {
            tvsampleCollected.setText(String.valueOf(productQuery.getSampleCollected()));
        }
        if (productQuery.getRequirement().equalsIgnoreCase("")) {
            tvRequirements.setText("N/A");
        } else {
            tvRequirements.setText(String.valueOf(productQuery.getRequirement()));
        }
        if (productQuery.getPresentSupplier().equalsIgnoreCase("")) {
            tvsuppliername.setText("N/A");
        } else {
            tvsuppliername.setText(productQuery.getPresentSupplier());
        }

        tvrecommendedAction.setText(productQuery.getRecommendedAction());
        tvRemarks.setText(productQuery.getRemarks());
        tvResStatus.setText(String.valueOf(productQuery.getQueryStatus()));
        if (productQuery.getActionTaken().equals("null")) {
            tvActiontaken.setText("N/A");
        } else {
            tvActiontaken.setText(String.valueOf(productQuery.getActionTaken()));
        }
        if (productQuery.getDateUpdated() != null) {
            tvLastUpdated.setText(iso8601Format.format(productQuery.getDateUpdated()));
        } else {
            tvLastUpdated.setText("N/A");
        }
      /*  if (productQuery.getAttachment() != null && productQuery.getAttachment() != ""){
            tvAttachment.setText(productQuery.getAttachment());
        }else if (productQuery.getAttachment().equals("null")){
            tvAttachment.setText("N/A");
        }*/
        if (productQuery.getAttachment().equals("null") || productQuery.getAttachment().equalsIgnoreCase("")) {
            tvAttachment.setText("N/A");
        } else {
            tvAttachment.setText(productQuery.getAttachment());
        }
        if (productQuery.getImageUrl() != null && (!productQuery.getImageUrl().equalsIgnoreCase(""))) {
            Picasso.with(mContext).load(productQuery.getImageUrl()).into(imageView);
            imageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    enlargeImage(productQuery.getImageUrl());
                }
            });
        } else {
            imageView.setImageResource(R.drawable.ic_no_preview);
        }
    }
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
        ///
        alertadd.setView(view);
        alertadd.setNeutralButton("ok", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dlg, int sumthin) {
            }
        });
        alertadd.show();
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
}





