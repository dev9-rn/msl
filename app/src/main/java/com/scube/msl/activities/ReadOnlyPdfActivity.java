package com.scube.msl.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;

//import com.joanzapata.pdfview.PDFView;
//import com.joanzapata.pdfview.listener.OnLoadCompleteListener;
//import com.joanzapata.pdfview.listener.OnPageChangeListener;
import com.github.barteksc.pdfviewer.PDFView;
import com.scube.msl.R;
import com.scube.msl.fragment.ShowInfoDialog;

import java.io.File;

public class ReadOnlyPdfActivity extends AppCompatActivity {
    ShowInfoDialog infoDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_read_only_pdf);
        infoDialog = new ShowInfoDialog();
        PDFView pdfView = (PDFView) findViewById(R.id.pdfview2);
        Button btnSendEmail = (Button) findViewById(R.id.btnSendEmail);
        try {
            String path = getIntent().getStringExtra("path");
            final File file = new File(path);
            if (file.exists()) {
               /* pdfView.fromFile(file)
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
               pdfView.fromFile(file).load();
            } else {
                showInfoDialog("Error", "File not found.");
                finish();
            }
            btnSendEmail.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(ReadOnlyPdfActivity.this, EmailActivity.class).putExtra("file", file.getPath()).putExtra("from", "Readonlypdf").putExtra("fileName", file.getName()));
                    finish();
                }
            });
        } catch (Exception e) {
            showInfoDialog("Error", "File not found.");
            finish();
        }
    }

    private void showInfoDialog(String title, String message) {
        Bundle bundle = new Bundle();
        bundle.putString("title", title);
        bundle.putString("message", message);
        infoDialog.setArguments(bundle);
        infoDialog.show(getSupportFragmentManager(), "complaint");
    }
}
