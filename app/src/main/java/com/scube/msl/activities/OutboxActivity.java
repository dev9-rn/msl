package com.scube.msl.activities;

import android.os.AsyncTask;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.R;
import com.scube.msl.adapter.OutboxAdapter;
import com.scube.msl.fragment.ShowInfoDialog;
import com.scube.msl.pojos.Email;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.ConnectionDetector;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DividerItemDecoration;
import com.scube.msl.utils.Mail;
import com.scube.msl.utils.Outbox;
import com.scube.msl.utils.ProgressDialogManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;

import javax.mail.AuthenticationFailedException;

/**
 * failed sending message entries added in outbox
 */

public class OutboxActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    TextView tvNoEntries;
    RecyclerView.ItemDecoration itemDecoration;
    Outbox outbox;
    OutboxAdapter adapter;
    ArrayList<Email> emails;
    boolean isInternetAvailable;
    ProgressDialogManager dialogManager;
    String fromEmail, fromPass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outbox);
        initializeViews();
        setView();
        new CheckInternetTask().execute();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_outbox, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_send_mail) {
            if (isInternetAvailable)
                getEmailFromServerAndSend();//sendAllMails();
            else
                Toast.makeText(OutboxActivity.this, "Unable to connect.", Toast.LENGTH_SHORT).show();
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    private void setView() {
        emails = outbox.getOutboxEmails();
        if (emails.size() > 0) {
            recyclerView.setVisibility(View.VISIBLE);
            tvNoEntries.setVisibility(View.GONE);
            adapter.setOutboxEmails(emails);
        } else {
            recyclerView.setVisibility(View.GONE);
            tvNoEntries.setVisibility(View.VISIBLE);
        }
    }

    private void showInfoDialog(String title, String message) {
        ShowInfoDialog infoDialog = new ShowInfoDialog();
        Bundle bundle = new Bundle();
        bundle.putString("title", title);
        bundle.putString("message", message);
        infoDialog.setArguments(bundle);
        infoDialog.show(getSupportFragmentManager(), "complaint");
    }

    private void initializeViews() {
        tvNoEntries = (TextView) findViewById(R.id.tvEmptyOutbox);
        recyclerView = (RecyclerView) findViewById(R.id.recyclerViewOutBox);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        adapter = new OutboxAdapter(OutboxActivity.this);
        itemDecoration = new DividerItemDecoration(OutboxActivity.this, LinearLayoutManager.VERTICAL);
        outbox = new Outbox(OutboxActivity.this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        recyclerView.addItemDecoration(itemDecoration);
        toolbar.setTitle("Outbox");
        setSupportActionBar(toolbar);
    }

    /**
     * Web Service for sending mail
     */
    private void sendAllMails() {
        new AsyncTask<Void, Void, Boolean>() {
            @Override
            protected void onPostExecute(Boolean aBoolean) {
                super.onPostExecute(aBoolean);
                if (aBoolean) {
                    outbox.deleteOutbox();
                    setView();
                }
            }

            @Override
            protected Boolean doInBackground(Void... params) {
                LoginSessionManager sessionManager = new LoginSessionManager(OutboxActivity.this);
                /*String email = sessionManager.getEmail();
                String pass = sessionManager.getPassword();
                */
                String email = fromEmail;
                String pass = fromPass;
                if (isNotNull(email, pass)) {
                    for (int i = 0; i < emails.size(); i++) {
                        Mail m = new Mail(email, pass);
                        Email pendingEmails = emails.get(i);
                        ArrayList<String> toList = new ArrayList<>();
                        ArrayList<String> ccList = new ArrayList<>();
                        toList.clear();
                        ccList.clear();
                        String[] toEmails = pendingEmails.getTo().split(",");
                        toList = trimAndRemoveEmptyCells(toEmails);
                        toEmails = new String[toList.size()];
                        toEmails = toList.toArray(toEmails);
                        if (pendingEmails.getCc() != null) {
                            String[] ccEmails = pendingEmails.getCc().split(",");
                            ccList = trimAndRemoveEmptyCells(ccEmails);
                            ccEmails = new String[ccList.size()];
                            ccEmails = ccList.toArray(ccEmails);
                            m.setCC(ccEmails);
                        }
                        m.setSubject("Quotation");
                        m.setTo(toEmails);
                        m.setSubject(pendingEmails.getSubject());
                        m.setMailBody(pendingEmails.getBody());
                        // m.setFileName(pendingEmails.getFileName());
                        m.setFrom(getResources().getString(R.string.sender_mail_id));
                        try {
                            if (pendingEmails.getAttachmentPath() != null) {
                                m.addAttachment(pendingEmails.getAttachmentPath());
                            }
                            m.send();
                        } catch (AuthenticationFailedException e) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    showInfoDialog("Error", "Invalid email-id or password. Please contact administrator to change.");
                                }
                            });
                            return false;
                        } catch (Exception e) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    showInfoDialog("Error", "Some error occurred while sending email.");
                                }
                            });
                            e.printStackTrace();
                            e.getCause();
                            return false;
                        }
                    }
                } else {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            showInfoDialog("Warning", "You haven't stored your email and password.");
                        }
                    });
                    return false;
                }
                return true;
            }
        }.execute();
    }

    private boolean isNotNull(String email, String pass) {
        return !(email.isEmpty() || email.length() <= 0 || email.equals(null) ||
                pass.isEmpty() || pass.length() <= 0 || pass.equals(null));
    }

    private ArrayList<String> trimAndRemoveEmptyCells(String[] toemails) {
        ArrayList<String> test = new ArrayList<>(Arrays.asList(toemails));
        for (int i = 0; i < test.size(); i++) {
            if (test.get(i).trim().isEmpty()) {
                test.remove(i);
            }
        }
        return test;
    }

    /**
     * erb service call for getting email recipient.
     */

    private void getEmailFromServerAndSend() {
        dialogManager = new ProgressDialogManager(OutboxActivity.this);
        RequestParams params = new RequestParams();
        AsyncHttpClient client = new AsyncHttpClient();
        client.setTimeout(30000);
        dialogManager.showDialog();
        client.get(Constants.GET_SMTP_EMAIL_URL, params, new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, cz.msebera.android.httpclient.Header[] headers, JSONObject response) {
                super.onSuccess(statusCode, headers, response);
                try {
                    fromEmail = response.getString("default_email_from");
                    fromPass = response.getString("default_email_password");
                    sendAllMails();
                } catch (Exception e) {
                    //addToOutBox();
                    Toast.makeText(OutboxActivity.this, "Server Not Respnding", Toast.LENGTH_SHORT).show();
                }
                dialogManager.hideDialog();
            }

            @Override
            public void onFailure(int statusCode, cz.msebera.android.httpclient.Header[] headers, Throwable throwable, JSONArray errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                dialogManager.hideDialog();
                Toast.makeText(OutboxActivity.this, "Server Not Respnding", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(int statusCode, cz.msebera.android.httpclient.Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                dialogManager.hideDialog();
                Toast.makeText(OutboxActivity.this, "Server Not Respnding", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(int statusCode, cz.msebera.android.httpclient.Header[] headers, String responseString, Throwable throwable) {
                super.onFailure(statusCode, headers, responseString, throwable);
                dialogManager.hideDialog();
                Toast.makeText(OutboxActivity.this, "Server Not Respnding", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * verify internet connection
     */
    private class CheckInternetTask extends AsyncTask<Void, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Void... params) {
            ConnectionDetector detector = new ConnectionDetector(OutboxActivity.this);
            isInternetAvailable = detector.startDetection();
            //Log.v("background", "executed");
            return isInternetAvailable;
        }
    }
}
