package com.scube.msl.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import androidx.appcompat.app.AppCompatActivity;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.github.barteksc.pdfviewer.PDFView;
//import com.joanzapata.pdfview.listener.OnLoadCompleteListener;
//import com.joanzapata.pdfview.listener.OnPageChangeListener;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import com.scube.msl.R;
import com.scube.msl.fragment.ShowInfoDialog;
import com.scube.msl.network.Connector;
import com.scube.msl.pojos.Email;
import com.scube.msl.pojos.ProductAttributes;
import com.scube.msl.pojos.Products;
import com.scube.msl.sessions.LoginSessionManager;
import com.scube.msl.utils.ConnectionDetector;
import com.scube.msl.utils.Constants;
import com.scube.msl.utils.DatabaseHandler;
import com.scube.msl.utils.Mail;
import com.scube.msl.utils.Outbox;
import com.scube.msl.utils.PDFGenerator;
import com.scube.msl.utils.ProgressDialogManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Arrays;

import javax.mail.AuthenticationFailedException;

public class PDFViewer extends AppCompatActivity {
    Button btnSave, btnEdit;
    File myFile;
    ProgressDialogManager dialogManager;
    String from, fromEmail, fromPass, subject, body, toEmail, ccEmail;
    String filepath, fileName, quotationId, productType;
    DatabaseHandler handler;
    boolean isInternetAvailable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdfviewer);
        handler = new DatabaseHandler(PDFViewer.this);
        new CheckInternetTask().execute();
       // PDFView pdfView =  findViewById(R.id.pdfview);
        PDFView pdfView =  findViewById(R.id.pdfview);
        btnSave =  findViewById(R.id.btnSave);
        btnEdit =  findViewById(R.id.btnEdit);
        try {
            /*pdfView.fromFile(PDFGenerator.file)
                    .defaultPage(1)
                    .showMinimap(false)
                    .enableSwipe(true)
                    .onLoad(new OnLoadCompleteListener() {
                        @Override
                        public void loadComplete(int nbPages) {
                        }
                    })
                    .onPageChange(new OnPageChangeListener() {
                        @Override
                        public void onPageChanged(int page, int pageCount) {
                        }
                    })
                    .load();*/
            pdfView.fromFile(PDFGenerator.file).load();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            Log.e("load error",e.toString());
        }
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyFile();
                insertToDatabase();
                LoginSessionManager loginSessionManager = new LoginSessionManager(PDFViewer.this);
                int refNo = loginSessionManager.getReferenceNumber() + 1;
                String userId = loginSessionManager.getUserId();
                Connector connector = new Connector(PDFViewer.this);
                connector.updateReferenceNumber(String.valueOf(refNo), userId);
                Log.e("pdf_path",myFile.getAbsolutePath());
                connector.uploadFile(myFile.getAbsolutePath(), userId, getIntent().getExtras().getString("name"), getIntent().getExtras().getString("product"));
                filepath = myFile.getPath();
                fileName = myFile.getName();
                quotationId = OrderBookingActivity.str;
                productType = getIntent().getExtras().getString("product");
                sendMail();
            }
        });
        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /**
     * set Result of Intent Data
     */
    private void setResult() {
        Intent data = new Intent();
        String text = "success";
        data.setData(Uri.parse(text));
        setResult(RESULT_OK, data);
        finish();
    }

    /**
     * Database method for adding Quotation Attributes
     */
    private void insertToDatabase() {
        Bundle bundle = getIntent().getExtras();
        ProductAttributes productAttributes = new ProductAttributes();
        productAttributes.setToName(bundle.getString("name"));
        productAttributes.setReferenceNumber(bundle.getString("ref_no"));
        productAttributes.setDate(bundle.getString("date"));
        productAttributes.setFilePath(myFile.getPath());
        handler.insertQuotationAttributes(productAttributes);
    }

    /**
     * get Path From External Storage Directory
     */
    private void copyFile() {
        File rootFolder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File directory = new File(rootFolder.getAbsolutePath() + "/SalesSupport");
        if (!directory.isDirectory()) {
            directory.mkdirs();
        }
        myFile = new File(directory, OrderBookingActivity.str + ".pdf");
        FileChannel source = null;
        FileChannel destination = null;
        try {//TODO
            source = new FileInputStream(PDFGenerator.file).getChannel();
            destination = new FileOutputStream(myFile).getChannel();
            destination.transferFrom(source, 0, source.size());
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (source != null) {
                try {
                    source.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (destination != null) {
                try {
                    destination.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void sendMail() {
        DatabaseHandler databaseHandler = new DatabaseHandler(PDFViewer.this);
        databaseHandler.deleteorderbookingproducts();
        fetchUserIdAndPassword();
    }
    /**
     * Web Service to fetch UserId and Password For Sending OrderBooking PDF Mail
     */
    private void fetchUserIdAndPassword() {
        dialogManager = new ProgressDialogManager(PDFViewer.this);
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
                    createMail();
                } catch (Exception e) {
//                    showInfoDialog("Error", "Failed to send email, adding to Outbox.");
                    addToOutBox();
                    setResult();
                }
                dialogManager.hideDialog();
            }

            @Override
            public void onFailure(int statusCode, cz.msebera.android.httpclient.Header[] headers, Throwable throwable, JSONArray errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
//                showInfoDialog("Error", "Failed to send email, adding to Outbox.");
                addToOutBox();
                dialogManager.hideDialog();
                setResult();
            }

            @Override
            public void onFailure(int statusCode, cz.msebera.android.httpclient.Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
//                showInfoDialog("Error", "Failed to send email, adding to Outbox.");
                addToOutBox();
                dialogManager.hideDialog();
                setResult();
            }

            @Override
            public void onFailure(int statusCode, cz.msebera.android.httpclient.Header[] headers, String responseString, Throwable throwable) {
                super.onFailure(statusCode, headers, responseString, throwable);
                addToOutBox();
//                showInfoDialog("Error", "Failed to send email, adding to Outbox.");
                dialogManager.hideDialog();
                setResult();
            }
        });
    }

    /**
     * Configuration of Mail and if network is available it will send mail automatically
     */
    public void createMail() {
        Products products;
        LoginSessionManager loginSessionManager = new LoginSessionManager(PDFViewer.this);
        ArrayList<String> toList, ccList;
//        toEmail = getResources().getString(R.string.mail_sending_email_id);
        ccEmail = loginSessionManager.getReportingEmails() + ","
                + loginSessionManager.getEmail();
        products = handler.getDefaultSubjectAndBody(productType);
        subject = products.getDefaultEmailSubject();
        body = products.getDefaultEmailSubject() + "\n\n" + Html.fromHtml(loginSessionManager.getEmailSignature()).toString();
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
            Toast.makeText(PDFViewer.this, "Sending mail...", Toast.LENGTH_SHORT).show();
            setResult();
        } else {
//            showInfoDialog("Error", "Failed to send email, adding to Outbox.");
            Email email = new Email(subject, body, toEmail, ccEmail, filepath, fileName, quotationId);
            Outbox outbox = new Outbox(PDFViewer.this);
            outbox.add(email);
            setResult();
        }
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

    private void showInfoDialog(String title, String message) {
        ShowInfoDialog infoDialog = new ShowInfoDialog();
        Bundle bundle = new Bundle();
        bundle.putString("title", title);
        bundle.putString("message", message);
        infoDialog.setArguments(bundle);
        infoDialog.show(getSupportFragmentManager(), "complaint");
    }

    /**
     * UnSend email is added into Outbox
     */
    public void addToOutBox() {
        Products products;
        LoginSessionManager loginSessionManager = new LoginSessionManager(PDFViewer.this);
        ArrayList<String> toList, ccList;
        String ccEmail;
        toEmail = getResources().getString(R.string.mail_sending_email_id);
        ccEmail = loginSessionManager.getReportingEmails() + ","
                + loginSessionManager.getEmail();
        products = handler.getDefaultSubjectAndBody(productType);
        subject = products.getDefaultEmailSubject();
        body = products.getDefaultEmailSubject() + "\n\n" + Html.fromHtml(loginSessionManager.getEmailSignature()).toString();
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
//        showInfoDialog("Error", "Failed to send email, adding to Outbox.");
        Email email = new Email(subject, body, toEmail, ccEmail, filepath, fileName, quotationId);
        Outbox outbox = new Outbox(PDFViewer.this);
        outbox.add(email);
    }

    /**
     * @param toemails recipient mail id
     * @param ccemails mailId of person to whom forward a copy of the mail
     * @param subject subject of mail
     * @param body content of mail
     * @param filePath path
     * @param fileName name of file
     */
    private void sendEmail(final String[] toemails, final String[] ccemails, final String subject, final String body,
                           final String filePath, final String fileName) {
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected Void doInBackground(Void... params) {
                LoginSessionManager sessionManager = new LoginSessionManager(PDFViewer.this);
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
//                                showInfoDialog("Error", "Invalid email-id or password. Please contact administrator to change.");
                                addToOutBox();
                            }
                        });
                    } catch (Exception e) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
//                                showInfoDialog("Error", "Some error occurred while sending email.");
                                addToOutBox();
                            }
                        });
                        e.printStackTrace();
                    }
                } else
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            showInfoDialog("Warning!", "You haven't stored your email and password.");
                            addToOutBox();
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

    private class CheckInternetTask extends AsyncTask<Void, Void, Boolean> {
        @Override
        protected void onPostExecute(Boolean aBoolean) {
            super.onPostExecute(aBoolean);
        }

        @Override
        protected Boolean doInBackground(Void... params) {
            ConnectionDetector detector = new ConnectionDetector(PDFViewer.this);
            isInternetAvailable = detector.startDetection();
            return isInternetAvailable;
        }
    }
}
