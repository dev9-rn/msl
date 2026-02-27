package com.scube.msl.activities;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.ParseException;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.scube.msl.R;
import com.scube.msl.adapter.DocumentAdapter;
import com.scube.msl.explorer.UiView;
import com.scube.msl.pojos.DigitalLocker;
import com.scube.msl.utils.Constants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import cz.msebera.android.httpclient.HttpEntity;
import cz.msebera.android.httpclient.HttpResponse;
import cz.msebera.android.httpclient.client.HttpClient;
import cz.msebera.android.httpclient.client.methods.HttpGet;
import cz.msebera.android.httpclient.impl.client.DefaultHttpClient;
import cz.msebera.android.httpclient.util.ByteArrayBuffer;
import cz.msebera.android.httpclient.util.EntityUtils;

/**
 * Created by Sc01 on 06-Dec-17.
 */
public class DemoActivity extends AppCompatActivity implements SearchView.OnQueryTextListener {
//    public final static String APP_PATH_SD_CARD = "/DesiredSubfolderName/";
     public final static String APP_PATH_SD_CARD = "/SalesSupport";
    public final static String APP_THUMBNAIL_PATH_SD_CARD = "thumbnails";
    public static ArrayList<DigitalLocker> digitalLockerlist;
    public Button syncButton;
    public ArrayList<HashMap<String, String>> arraylist;
    DocumentAdapter documentAdapter;
    ListView listview;
    File dir;
    List<File> allFiles;
    Button myLockerBtn;
    Toolbar toolbar;
    String fullPath;
    private UiView mView;
    private Context mContext;
    private boolean filesInitialized = false;

    /**
     * Bitmap from URL
     * @param src image URl
     * @return
     */
    public static Bitmap getBitmapFromURL(String src) {
        try {
            URL url = new URL(src);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();
            InputStream input = connection.getInputStream();
            Bitmap myBitmap = BitmapFactory.decodeStream(input);
            return myBitmap;
        } catch (IOException e) {
            // Log exception
            return null;
        }
    }

    /**
     * To search inside listView
     * @param allFiles
     * @param newText
     * @return list of searched items
     */
    private ArrayList<File> filter(List<File> allFiles, String newText) {
        newText = newText.toLowerCase();
        final ArrayList<File> filteredList = new ArrayList<>();
        for (File file : allFiles) {
            if (file.getName().toLowerCase().contains(newText))
                filteredList.add(file);
        }
        return filteredList;
    }

    public List<File> addFiles(List<File> files, File dir) {
        if (files == null)
            files = new LinkedList<>();
        if (!dir.isDirectory()) {
            files.add(dir);
            return files;
        }
        for (File file : dir.listFiles())
            addFiles(files, file);
        return files;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demo);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbarExplorer);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        listview = (ListView) findViewById(R.id.listview);
        myLockerBtn = (Button) findViewById(R.id.myLockerButton);
        syncButton = (Button) findViewById(R.id.syncNowBtn);
        mContext = this;
        toolbar.setTitle("From Company");
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        digitalLockerlist = new ArrayList<DigitalLocker>();
//        digitalLockerlist.addAll(getDigitalLockerlist());
        /**
         * check is Network Available then sync Documents by calling api
         */
        if (isNetworkAvailable()) {
            if (digitalLockerlist == null || digitalLockerlist.size() == 0) {
               /* syncButton.setVisibility(View.VISIBLE);
                syncButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {*/
                new JSONAsyncTask().execute(Constants.GET_ALL_DOCUMENTS_FROM_COMPANY);
                setView();
            }
            /**
             * Popup Chooser Of Sharing Image
             */
            listview.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
                @Override
                public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                    String uri = digitalLockerlist.get(position).getImgUrl();
                    Intent sharingIntent = new Intent(Intent.ACTION_SEND);
                    Uri screenshotUri = Uri.parse(uri);
                    sharingIntent.setType("*/*");
                    sharingIntent.putExtra(Intent.EXTRA_STREAM, screenshotUri);
                    startActivity(Intent.createChooser(sharingIntent, "Share image using"));
                    return false;
                }
            });
        } else {
            digitalLockerlist = getDigitalLockerlist();
//            digitalLockerlist.addAll(getDigitalLockerlist());
            documentAdapter = new DocumentAdapter(mContext, R.layout.company_row, digitalLockerlist);
            listview.setAdapter(documentAdapter);
            documentAdapter.notifyDataSetChanged();
        }
        listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String url = digitalLockerlist.get(position).getImgUrl();
//                Uri fileUri = Uri.parse(url);
                try {
                    Intent myIntent = new Intent(Intent.ACTION_VIEW);
                    myIntent.setData(Uri.parse(url));
                   /* File file = new File(fileUri.getPath());
                    String extension = android.webkit.MimeTypeMap.getFileExtensionFromUrl(Uri.fromFile(file).toString());
                    String mimetype = android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
                    myIntent.setDataAndType(Uri.fromFile(file),mimetype);*/
                    startActivity(myIntent);
                } catch (Exception e) {
                    // TODO: handle exception
                }
            }
        });
        listview.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                String uri = digitalLockerlist.get(position).getImgUrl();
                Intent sharingIntent = new Intent(Intent.ACTION_SEND);
                Uri screenshotUri = Uri.parse(uri);
                sharingIntent.setType("*/*");
                sharingIntent.putExtra(Intent.EXTRA_STREAM, screenshotUri);
                startActivity(Intent.createChooser(sharingIntent, "Share image using"));
                return false;
            }
        });
        /**
         * set the ArrayList into digital locker adapter
         */
        documentAdapter = new DocumentAdapter(mContext, R.layout.company_row, digitalLockerlist);
        listview.setAdapter(documentAdapter);
        /**
         * Redirected Towards Explorer Activity
         */
        myLockerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(mContext, ExplorerActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * if data is present show the INVISIBLE Elements
     */
    private void setView() {
        if (digitalLockerlist.size() > 0) {
            listview.setVisibility(View.VISIBLE);
            syncButton.setVisibility(View.INVISIBLE);
            listview.setAdapter(documentAdapter);
        }
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        //Check if already initialized, if yes then don't
        if (!filesInitialized) {
            allFiles = addFiles(null, mView.getPresenter().getmModel().getmCurrentDir());
            filesInitialized = true;
        }
        final ArrayList<File> arrayList = filter(allFiles, newText);
        if (!newText.isEmpty() && newText.length() > 0)
            mView.getPresenter().updateAdapter(arrayList);
        return true;
    }

    /**
     * get data from Particular Filepath
     * @return
     */
    public ArrayList<DigitalLocker> getDigitalLockerlist() {
        ArrayList<DigitalLocker> digitalLockerArrayList = new ArrayList<>();
//        File downloadedFile = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + APP_PATH_SD_CARD + APP_THUMBNAIL_PATH_SD_CARD);
        File downloadedFile = new File( Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + APP_PATH_SD_CARD);

        DigitalLocker d;
        if (downloadedFile.exists()) {
            File[] files = downloadedFile.listFiles();
            for (int i = 0; i < files.length; i++) {
                File file1 = files[i];
                d = new DigitalLocker();
                d.setImgUrl(String.valueOf(Uri.fromFile(file1)));
                d.setName(file1.getName());
                digitalLockerArrayList.add(d);
            }
        }
        return digitalLockerArrayList;
    }

    /**
     * Save image data to folder in external storage directory
     * @param image
     * @param i
     * @return
     */
    public boolean saveImageToExternalStorage(Bitmap image, int i) {
//        fullPath = Environment.getExternalStorageDirectory().getAbsolutePath() + APP_PATH_SD_CARD + APP_THUMBNAIL_PATH_SD_CARD;
        fullPath =  Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + APP_PATH_SD_CARD;

        try {

            dir = new File(fullPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            OutputStream fOut = null;
            String s = digitalLockerlist.get(i).getImgUrl();
            File file = new File(fullPath, s.substring(s.lastIndexOf('/')) + 1 + ".png");
            file.createNewFile();
            fOut = new FileOutputStream(file);
// 100 means no compression, the lower you go, the stronger the compression
            image.compress(Bitmap.CompressFormat.PNG, 100, fOut);
            fOut.flush();
            fOut.close();
            MediaStore.Images.Media.insertImage(mContext.getContentResolver(), file.getAbsolutePath(), file.getName(), file.getName());
            return true;
        } catch (Exception e) {
            Log.e("saveToExternalStorage()", e.getMessage());
            return false;
        }
    }

    public void mp4load(String urling, int i) {
        try {
            URL url = new URL(urling);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            //c.setDoOutput(true);
            con.connect();
            String fullPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + APP_PATH_SD_CARD;

//            String fullPath = Environment.getExternalStorageDirectory().getAbsolutePath() + APP_PATH_SD_CARD + APP_THUMBNAIL_PATH_SD_CARD;
            //Log.v(LOG_TAG, "PATH: " + PATH);
            File file = new File(fullPath);
            file.mkdirs();
            String s = digitalLockerlist.get(i).getImgUrl();
//            String fileName = i + "test1.mp4";
            String fileName = s.substring(s.lastIndexOf('/')) + 1 + ".mp4";
            File outputFile = new File(file, fileName);
            if (!outputFile.exists()) {
                outputFile.createNewFile();
            }
            FileOutputStream fos = new FileOutputStream(outputFile);
            int status = con.getResponseCode();//my doctory
            InputStream is = con.getInputStream();
            byte[] buffer = new byte[1024];
            int len1 = 0;
            while ((len1 = is.read(buffer)) != -1) {
                fos.write(buffer, 0, len1);
            }
            fos.close();
            is.close();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e1) {
            e1.printStackTrace();
        }
    }

    /**
     * Load pdf document according to URl
     * @param strUrl
     * @param i
     */
    public void DownloadPdf(String strUrl, int i) {
//        String fullPath = Environment.getExternalStorageDirectory().getAbsolutePath() + APP_PATH_SD_CARD + APP_THUMBNAIL_PATH_SD_CARD;
        String fullPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + APP_PATH_SD_CARD;

        try {
            File dir = new File(fullPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            URL url = new URL(strUrl);
            String s = digitalLockerlist.get(i).getImgUrl();
            File file = new File(fullPath, s.substring(s.lastIndexOf('/')) + 1 + ".pdf");
            URLConnection ucon = url.openConnection();
            InputStream is = ucon.getInputStream();
            BufferedInputStream bis = new BufferedInputStream(is);
            ByteArrayBuffer baf = new ByteArrayBuffer(20000);
            int current = 0;
            while ((current = bis.read()) != -1) {
                baf.append((byte) current);
            }
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(baf.toByteArray());
            fos.flush();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Load document according to URl
     * @param strUrl
     * @param i
     */
    public void DownloadDoc(String strUrl, int i) {
        String fullPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + APP_PATH_SD_CARD;
        try {
            File dir = new File(fullPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            URL url = new URL(strUrl);
            String s = digitalLockerlist.get(i).getImgUrl();
            File file = new File(fullPath, s.substring(s.lastIndexOf('/')) + 1 + ".doc");
            URLConnection ucon = url.openConnection();
            InputStream is = ucon.getInputStream();
            BufferedInputStream bis = new BufferedInputStream(is);
            ByteArrayBuffer baf = new ByteArrayBuffer(20000);
            int current = 0;
            while ((current = bis.read()) != -1) {
                baf.append((byte) current);
            }
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(baf.toByteArray());
            fos.flush();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Checking Internet Connection
     * @return
     */
    public boolean isNetworkAvailable() {
        ConnectivityManager cm =
                (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnectedOrConnecting();
    }

    /**
     * Load data as per type of document
     */

    public class JSONAsyncTask extends AsyncTask<String, Void, Boolean> {
        ProgressDialog dialog;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(mContext);
            dialog.setMessage("Loading, please wait");
            dialog.setTitle("Connecting server");
            dialog.show();
            dialog.setCancelable(false);
        }

        @Override
        protected Boolean doInBackground(String... urls) {
            try {
                //------------------>>
                HttpGet httppost = new HttpGet(urls[0]);
                HttpClient httpclient = new DefaultHttpClient();
                HttpResponse response = httpclient.execute(httppost);
                // StatusLine stat = response.getStatusLine();
                int status = response.getStatusLine().getStatusCode();
                if (status == 200) {
                    HttpEntity entity = response.getEntity();
                    String data = EntityUtils.toString(entity);
                    JSONArray jsonarray = new JSONArray(data);
                    for (int i = 0; i < jsonarray.length(); i++) {
                        JSONObject object = jsonarray.getJSONObject(i);
                        DigitalLocker locker = new DigitalLocker();
                        locker.setImgUrl(object.getString("filename"));
//
                        digitalLockerlist.add(locker);
                        String url = locker.getImgUrl();
                        String extension = null;
                        if (url.contains(".")) {
                            extension = url.substring(url.lastIndexOf("."));
                        }
                        if (extension.endsWith(".png")) {
                            Bitmap bitmap = getBitmapFromURL(url);
                            saveImageToExternalStorage(bitmap, i);
                        } else if (extension.endsWith(".mp4")) {
                            mp4load(url, i);
                        } else if (extension.endsWith(".MP4")) {
                            mp4load(url, i);
                        } else if (extension.endsWith(".pdf")) {
                            DownloadPdf(url, i);
                        } else if (extension.endsWith(".doc")) {
                            DownloadDoc(url, i);
                        }
                    }
                    return true;
                }
                //------------------>>
            } catch (ParseException e1) {
                e1.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return false;
        }

        protected void onPostExecute(Boolean result) {
            dialog.cancel();
            documentAdapter.notifyDataSetChanged();
            listview.setAdapter(documentAdapter);
            if (result == false)
                Toast.makeText(mContext, "Unable to fetch data from server", Toast.LENGTH_LONG).show();
        }
    }
}
