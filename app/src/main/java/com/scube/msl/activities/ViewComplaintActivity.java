package com.scube.msl.activities;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import androidx.databinding.DataBindingUtil;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.scube.msl.R;
import com.scube.msl.databinding.ActivityViewComplaintBinding;
import com.scube.msl.pojos.Complaint;
import com.scube.msl.utils.DatabaseHandler;
import com.squareup.picasso.Picasso;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

/**
 * view complaint class
 */
public class ViewComplaintActivity extends AppCompatActivity {
    private ActivityViewComplaintBinding binding;
    private Context mContext;
    private Complaint complaint;
    private SimpleDateFormat iso8601Format;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = this;
        binding = DataBindingUtil.setContentView(this, R.layout.activity_view_complaint);
        iso8601Format = new SimpleDateFormat("dd-MMM-yyyy");
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbarComplaints);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null && intent.getStringExtra("COMPLAINT_ID") != null) {
            DatabaseHandler handler = new DatabaseHandler(mContext);
            complaint = handler.getParticularComplaint(intent.getStringExtra("COMPLAINT_ID"));
            displayComplaint(complaint);
        }
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home)
            finish();
        return super.onOptionsItemSelected(item);
    }

    /**
     * Details of complaint
     * @param complaint object of complaint class
     */
    private void displayComplaint(final Complaint complaint) {
        binding.complaintIdTv.setText(complaint.getComplaintId());
        binding.customerNameTv.setText(complaint.getCustName());
        binding.productNameTv.setText(complaint.getProductName());
        binding.batchNoTv.setText(complaint.getProductBatchNo());
        if (complaint.getProductBatchDate() != null) {
            binding.batchDateTv.setText(iso8601Format.format(complaint.getProductBatchDate()));
        } else {
            binding.batchDateTv.setText("N/A");
        }
        binding.natureOfComplaintTv.setText(complaint.getComplaintNature());
        binding.complaintDetailsTv.setText(complaint.getComplaintDetails());
        binding.complaintDateTv.setText(iso8601Format.format(complaint.getDateCreated()));
        binding.sampleCollectedTv.setText(complaint.getSampleCollected() ? "Yes" : "No");
        if (complaint.getImageUrl() != null && !complaint.getImageUrl().equalsIgnoreCase("")) {
            final String[] imageUri = complaint.getImageUrl().split(",");
            final ArrayList arrayList = new ArrayList();
            for (int i = 0; i < imageUri.length; i++) {
                final int z = i;
                if (i == 0) {
                    Picasso.with(mContext).load(/*complaint.getImageUrl()*/imageUri[i])
                            .resize(50, 50)
                            .centerCrop()
                            .into(binding.imagesTv);
                    binding.imagesTv.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            enlargeImage(imageUri[z]);
                        }
                    });
                } else if (i == 1) {
                    Picasso.with(mContext).load(/*complaint.getImageUrl()*/imageUri[i])
                            .resize(50, 50)
                            .centerCrop()
                            .into(binding.imagesTv1);
                    binding.imagesTv1.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            enlargeImage(imageUri[z]);
                        }
                    });
                } else if (i == 2) {
                    Picasso.with(mContext).load(/*complaint.getImageUrl()*/imageUri[i])
                            .resize(50, 50)
                            .centerCrop()
                            .into(binding.imagesTv2);
                    binding.imagesTv2.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            enlargeImage(imageUri[z]);
                        }
                    });
                } else if (i == 3) {
                    Picasso.with(mContext).load(/*complaint.getImageUrl()*/imageUri[i])
                            .resize(50, 50)
                            .centerCrop()
                            .into(binding.imagesTv3);
                    binding.imagesTv3.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            enlargeImage(imageUri[z]);
                        }
                    });
                } else {
                    Picasso.with(mContext).load(/*complaint.getImageUrl()*/imageUri[i])
                            .resize(50, 50)
                            .into(binding.imagesTv4);
                    binding.imagesTv4.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            enlargeImage(imageUri[z]);
                        }
                    });
                }
                arrayList.add(complaint);
            }
        } else {
            binding.imagesTv.setImageResource(R.drawable.ic_no_preview);
        }
        binding.recommendedActionTv.setText(complaint.getRecommendedAction());
        binding.priorityTv.setText(complaint.getPriority());
        binding.remarksTv.setText(complaint.getRemarks());
        if (complaint.getDateUpdated() != null) {
            binding.updateDateTv.setText(iso8601Format.format(complaint.getDateUpdated()));
        } else {
            binding.updateDateTv.setText("N/A");
        }
        binding.statusTv.setText(complaint.getComplaintStatus() == 1 ? "Closed" : "Pending");
        if (complaint.getAttachment() != null) {
            binding.attachmentTv.setText(complaint.getAttachment());
            //binding.attachmentTv.setMovementMethod(LinkMovementMethod.getInstance());
        } else {
            binding.attachmentTv.setText("N/A");
        }
        if (complaint.getActionTaken() != null /*&& complaint.getActionTaken().equals("null")*/) {
            binding.actionTv.setText(complaint.getActionTaken());
        } else {
            binding.actionTv.setText("No action taken yet!");
        }
    }

    /**
     * @param filePath image filepath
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
        ///
        alertadd.setView(view);
        alertadd.setNeutralButton("ok", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dlg, int sumthin) {
            }
        });
        alertadd.show();
    }
}
