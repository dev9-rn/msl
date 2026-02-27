package com.scube.msl.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.ContactsContract;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.text.Html;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.MultiAutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.R;
import com.scube.msl.fragment.ShowInfoDialog;
import com.scube.msl.pojos.Email;
import com.scube.msl.pojos.Products;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.ConnectionDetector;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.ContactsUtil;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.Mail;
import com.scube.msl.utils.Outbox;
import com.scube.msl.utils.ProgressDialogManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;

import javax.mail.AuthenticationFailedException;


/**
 * EmailActivity is a class which will Send OrderBooking PDf file to client via Email
 */
public class EmailActivity extends AppCompatActivity {
    static final int PICK_CONTACT_REQUEST = 1;
    MultiAutoCompleteTextView autoCompleteTextViewTo, autoCompleteTextViewCC;
    EditText etMailSubject, etMailBody;
    Button btnSend;
    TextView tvNoInternet;
    DatabaseHandler handler;
    LoginSessionManager loginSessionManager;
    boolean isInternetAvailable;
    ImageButton imgButton;
    String filepath, fileName, quotationId, productType, date, complaints, nature_complaint, image_uploaded, customer_name;
    String from, fromEmail, fromPass, subject, body, toEmail, ccEmail;
    ProgressDialogManager dialogManager;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email);
        initializeViews();
        new CheckInternetTask().execute();
        ArrayList<String> emails = handler.getEmails();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, emails);
        autoCompleteTextViewTo.setAdapter(adapter);
        autoCompleteTextViewCC.setAdapter(adapter);
        Bundle bundle = getIntent().getExtras();
        from = bundle.getString("from");
        if (from.equals("Pdfviewer") || from.equals("Readonlypdf")) {
            filepath = bundle.getString("file");
            fileName = bundle.getString("fileName");
            quotationId = bundle.getString("quotationId");
            productType = bundle.getString("product_name");
        } else {
            date = bundle.getString("date");
            complaints = bundle.getString("complaint");
            nature_complaint = bundle.getString("nature_complaint");
            customer_name = bundle.getString("customer_name");
            image_uploaded = bundle.getString("image_uploaded");
            etMailBody.setText("Date: " + date + "\nCustomer name: " + customer_name + "\nComplaint: " + complaints + "\nNature of complaint: " + nature_complaint);
            etMailSubject.setText("Complaint");
            if (image_uploaded.equals("yes")) {
                filepath = bundle.getString("filepath");
                fileName = bundle.getString("filename");
            }
        }
        Products products;
        if (productType != null) {
            products = handler.getDefaultSubjectAndBody(productType);
            etMailSubject.setText(products.getDefaultEmailSubject());
            etMailBody.setText(products.getDefaultEmailBody());
        }
        imgButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickContact();
            }
        });
        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //btnSubmitClick();
                DatabaseHandler databaseHandler = new DatabaseHandler(EmailActivity.this);
                databaseHandler.deleteorderbookingproducts();
                btnSend.setEnabled(false);
                fetchFromEmail();
            }
        });
    }

    /**
     * Send email to Client by checking not null field
     */
    public void btnSubmitClick() {
        if (!autoCompleteTextViewTo.getText().toString().isEmpty()) {
            if (from.equalsIgnoreCase("Complaints")) {
            } else {//from pdfViwer
                ArrayList<String> toList, ccList;
                toEmail = autoCompleteTextViewTo.getText().toString();
                if (/*loginSessionManager.getReportingEmails().contains(" ") ||*/ loginSessionManager.getReportingEmails().startsWith("No ")) {
                    ccEmail = loginSessionManager.getEmail() + "," +
                            autoCompleteTextViewCC.getText().toString() +
                            "orders@arabianpetroleum.co.in";
//                            "dev6@scube.net.in";
                } else {
                    ccEmail = loginSessionManager.getReportingEmails() + ","
                            + loginSessionManager.getEmail() + "," +
                            autoCompleteTextViewCC.getText().toString() + "," +
                            "orders@arabianpetroleum.co.in";
//                            "dev6@scube.net.in";
                }
                subject = etMailSubject.getText().toString();
                body = etMailBody.getText().toString() + "\n\n" + Html.fromHtml(loginSessionManager.getEmailSignature()).toString();
                String[] toemails = toEmail.split(",");
                toList = trimAndRemoveEmptyCells(toemails);
                toemails = new String[toList.size()];
                toemails = toList.toArray(toemails);
                handler.addEmails(toList);
                String[] ccemails = ccEmail.split(",");
                ccList = trimAndRemoveEmptyCells(ccemails);
                ccemails = new String[ccList.size()];
                ccemails = ccList.toArray(ccemails);
                handler.addEmails(ccList);
                if (isInternetAvailable) {
                    //showInfoDialog("Info", "Sending mail..");
                    sendEmail(toemails, ccemails, subject, body, filepath, fileName);
                    Toast.makeText(EmailActivity.this, "Sending mail...", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    showInfoDialog("Error", "Failed to send email, adding to Outbox.");
                    Email email = new Email(subject, body, toEmail, ccEmail, filepath, fileName, quotationId);
                    Outbox outbox = new Outbox(EmailActivity.this);
                    outbox.add(email);
                }
            }
        } else {
            showInfoDialog("Warning!", "Fields marked with * are compulsory.");
        }
        //int refNo = loginSessionManager.getReferenceNumber() + 1;
        //new Connector(EmailActivity.this).updateReferenceNumber(String.valueOf(refNo), loginSessionManager.getUserId());
    }
    /**
     * result of pick contact request
     * @param requestCode Request code for choosing contact
     * @param resultCode Result code of the contact returned by the request
     * @param data Intent returned by the request
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_CONTACT_REQUEST) {
            if (resultCode == RESULT_OK) {
                Uri pickedPhoneNumber = data.getData();
                String email = ContactsUtil.getEmailFromUri(EmailActivity.this, pickedPhoneNumber);
                if (email != null) {
                    autoCompleteTextViewTo.setText(email);
                } else
                    Toast.makeText(EmailActivity.this, "Selected contact doesn't have an email address.", Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Pick contact dialog box
     */
    private void pickContact() {
        Intent pickContactIntent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
        startActivityForResult(pickContactIntent, PICK_CONTACT_REQUEST);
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
     * @param toemails recipients who will receive Email
     * @param ccemails recipients who will receive mail along with other recipients
     * @param subject  Subject For the email
     * @param body     actual oontent of mail
     * @param filePath retriving attachment as per filepath
     * @param fileName name of file which is going to attach
     */
    private void sendEmail(final String[] toemails, final String[] ccemails, final String subject, final String body, final String filePath, final String fileName) {
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected Void doInBackground(Void... params) {
                LoginSessionManager sessionManager = new LoginSessionManager(EmailActivity.this);
                String email = fromEmail;
                String pass = fromPass;
                if (isNotNull(email, pass)) {
                    Mail m = new Mail(email, pass);
                    m.setSubject("Quotation");
                    m.setTo(toemails);
                    m.setCC(ccemails);
                    m.setSubject(subject);
                    m.setMailBody(body);
                    // m.setFrom(email);
                    m.setFrom(getResources().getString(R.string.sender_mail_id));
                    try {
                        m.addAttachment(filePath);
                    } catch (Exception e) {
                    }
                    try {
                        m.send();
                    } catch (AuthenticationFailedException e) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                showInfoDialog("Error", "Invalid email-id or password. Please contact administrator to change.");
                            }
                        });
                    } catch (Exception e) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                showInfoDialog("Error", "Some error occurred while sending email.");
                            }
                        });
                        e.printStackTrace();
                    }
                } else
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            showInfoDialog("Warning!", "You haven't stored your email and password.");
                        }
                    });
                return null;
            }
        }.execute();
    }

    private boolean isNotNull(String email, String pass) {
        return !(email.isEmpty() || email.length() <= 0 || email.equals(null) ||
                pass.isEmpty() || pass.length() <= 0 || pass.equals(null));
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
        loginSessionManager = new LoginSessionManager(EmailActivity.this);
        tvNoInternet = (TextView) findViewById(R.id.tvEmailNoInternet);
        autoCompleteTextViewTo = (MultiAutoCompleteTextView) findViewById(R.id.multiAutoCompleteTextView);
        autoCompleteTextViewCC = (MultiAutoCompleteTextView) findViewById(R.id.multiAutoCompleteTextViewCC);
        autoCompleteTextViewTo.setThreshold(1);
        autoCompleteTextViewTo.setTokenizer(new MultiAutoCompleteTextView.CommaTokenizer());
        autoCompleteTextViewCC.setThreshold(1);
        autoCompleteTextViewCC.setTokenizer(new MultiAutoCompleteTextView.CommaTokenizer());
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setTitle("Send Email");
        setSupportActionBar(toolbar);
        handler = new DatabaseHandler(EmailActivity.this);
        btnSend = (Button) findViewById(R.id.btnEmailSend);
        etMailBody = (EditText) findViewById(R.id.etMailBody);
        etMailSubject = (EditText) findViewById(R.id.etMailSubject);
        imgButton = (ImageButton) findViewById(R.id.imgBtnEmail);
    }

    /**
     * receiving default email address and password
     */
    private void fetchFromEmail() {
        dialogManager = new ProgressDialogManager(EmailActivity.this);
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
                    btnSubmitClick();
                } catch (Exception e) {
                    showInfoDialog("Error", "Failed to send email, adding to Outbox.");
                    addToOutBox();
                }
                dialogManager.hideDialog();
            }

            @Override
            public void onFailure(int statusCode, cz.msebera.android.httpclient.Header[] headers, Throwable throwable, JSONArray errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                showInfoDialog("Error", "Failed to send email, adding to Outbox.");
                addToOutBox();
                dialogManager.hideDialog();
            }

            @Override
            public void onFailure(int statusCode, cz.msebera.android.httpclient.Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                showInfoDialog("Error", "Failed to send email, adding to Outbox.");
                addToOutBox();
                dialogManager.hideDialog();
            }

            @Override
            public void onFailure(int statusCode, cz.msebera.android.httpclient.Header[] headers, String responseString, Throwable throwable) {
                super.onFailure(statusCode, headers, responseString, throwable);
                addToOutBox();
                showInfoDialog("Error", "Failed to send email, adding to Outbox.");
                dialogManager.hideDialog();
            }
        });
    }

    /**
     * Due to Network issue if email won't send it will added into outbox
     */
    //SendingFail
    public void addToOutBox() {
        ArrayList<String> toList, ccList;
        String ccEmail;
        String toEmail = autoCompleteTextViewTo.getText().toString();
        if (/*loginSessionManager.getReportingEmails().contains(" ") ||*/ loginSessionManager.getReportingEmails().startsWith("No ")) {
            ccEmail = loginSessionManager.getEmail() + "," + autoCompleteTextViewCC.getText().toString();
        } else {
            ccEmail = loginSessionManager.getReportingEmails() + "," + loginSessionManager.getEmail() + "," + autoCompleteTextViewCC.getText().toString();
        }
        String subject = etMailSubject.getText().toString();
        String body = etMailBody.getText().toString() + "\n\n" + Html.fromHtml(loginSessionManager.getEmailSignature()).toString();
        String[] toemails = toEmail.split(",");
        toList = trimAndRemoveEmptyCells(toemails);
        toemails = new String[toList.size()];
        toemails = toList.toArray(toemails);
        handler.addEmails(toList);
        String[] ccemails = ccEmail.split(",");
        ccList = trimAndRemoveEmptyCells(ccemails);
        ccemails = new String[ccList.size()];
        ccemails = ccList.toArray(ccemails);
        handler.addEmails(ccList);
        showInfoDialog("Error", "Failed to send email, adding to Outbox.");
        Email email = new Email(subject, body, toEmail, ccEmail, filepath, fileName, quotationId);
        Outbox outbox = new Outbox(EmailActivity.this);
        outbox.add(email);
    }

    /**
     * Check Network Connection
     */
    private class CheckInternetTask extends AsyncTask<Void, Void, Boolean> {
        @Override
        protected void onPostExecute(Boolean aBoolean) {
            super.onPostExecute(aBoolean);
            if (!isInternetAvailable) {
                tvNoInternet.setText("Unable to connect!");
                tvNoInternet.setVisibility(View.VISIBLE);
            } else tvNoInternet.setVisibility(View.GONE);
        }

        @Override
        protected Boolean doInBackground(Void... params) {
            ConnectionDetector detector = new ConnectionDetector(EmailActivity.this);
            isInternetAvailable = detector.startDetection();
            return isInternetAvailable;
        }
    }
}
