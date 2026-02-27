package com.scube.msl.activities;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.core.app.NavUtils;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import com.scube.msl.R;
import com.scube.msl.sessions.LoginSessionManager;
import com.squareup.picasso.Picasso;

import de.hdodenhof.circleimageview.CircleImageView;

import static com.scube.msl.utils.Constants.IMAGE_INITIAL_URL;

public class ProfileActivity extends AppCompatActivity {
    TextView profile_fullname;
    TextView profile_username;
    TextView profile_designation;
    TextView profile_emailid;
    TextView profile_reportingid;
    TextView profile_emailSignature;
    CircleImageView profile_image;
    LoginSessionManager loginSessionManager;
    Toolbar t;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);
        initializeViews();
        t = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(t);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        // getActionBar().setDisplayShowHomeEnabled(true);
        loginSessionManager = new LoginSessionManager(ProfileActivity.this);
        if (loginSessionManager.isUserLoggedIn()) {
            setProfileText();
        } else {
            Intent HomeIntent = new Intent(this, LoginActivity.class);
            startActivity(HomeIntent);
            Toast.makeText(getBaseContext(), "Session expired! Pls login again", Toast.LENGTH_LONG).show();
            finish();
        }
    }
    private void initializeViews() {
        profile_fullname = (TextView) findViewById(R.id.profile_fullname);
        profile_username = (TextView) findViewById(R.id.profile_username);
        profile_designation = (TextView) findViewById(R.id.profile_designation);
        profile_emailid = (TextView) findViewById(R.id.profile_emailid);
        profile_reportingid = (TextView) findViewById(R.id.profile_reportingid);
        profile_emailSignature = (TextView) findViewById(R.id.profile_emailSignature);
        profile_image = (CircleImageView) findViewById(R.id.profile_image);
    }

    /**
     * user profile Description
     */
    private void setProfileText() {
        //t.setTitle(loginSessionManager.getFullName());
        profile_fullname.setText(loginSessionManager.getFullName());
        profile_username.setText(loginSessionManager.getUser_profile());
        profile_designation.setText(loginSessionManager.getUserDesignation());
        profile_emailid.setText(loginSessionManager.getEmail());
        profile_reportingid.setText(loginSessionManager.getReportingEmails());
        profile_emailSignature.setText(loginSessionManager.getEmailSignature().replaceAll("\\<.*?>", ""));
        Picasso.Builder builder = new Picasso.Builder(this);
        builder.listener(new Picasso.Listener() {
            @Override
            public void onImageLoadFailed(Picasso picasso, Uri uri, Exception exception) {
                exception.printStackTrace();
            }
        });
        if (loginSessionManager.getImageUrl().replaceAll(" ", "%20").startsWith("uploads")) {
            builder.build().load(IMAGE_INITIAL_URL + loginSessionManager.getImageUrl().replaceAll(" ", "%20")).into(profile_image);
        } else {
            builder.build().load(loginSessionManager.getImageUrl().replaceAll(" ", "%20")).into(profile_image);
        }
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            // Respond to the action bar's Up/Home button
            case android.R.id.home:
                Intent backIntent = new Intent(this, MainActivity.class);
                //  NavUtils.navigateUpFromSameTask(this,MainActivity.class);
                NavUtils.navigateUpTo(this, backIntent);
                return true;
        }
        return super.onOptionsItemSelected(item);
    }
}


