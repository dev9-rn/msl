package com.scube.msl.activities;

import android.annotation.TargetApi;
import android.content.ContentResolver;
import android.content.Context;
import android.content.CursorLoader;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.AssetManager;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.fragment.app.FragmentManager;
import androidx.core.view.MenuItemCompat;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import com.scube.msl.R;
import com.scube.msl.explorer.UiView;
import com.scube.msl.fragment.EditNameDialog;
import com.scube.msl.fragment.ShowInfoDialog;
import com.scube.msl.utils.ProgressDialogManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class ExplorerActivity extends AppCompatActivity implements EditNameDialog.EditNameDialogListener, SearchView.OnQueryTextListener {
    private static final int PICKFILE_RESULT_CODE = 1;
    private static final int CAPTURE_IMAGE_ACTIVITY_REQUEST_CODE = 100;
    Toolbar toolbar;
    FloatingActionButton fab;
    List<File> allFiles;
    ArrayList<Integer> positions = new ArrayList<>();
    //Responsible variables for receiving content.
    Intent receivedIntent;
    String action;
    String type;
    Boolean isDefaultfileLoaded = false;
    private UiView mView;
    private ListView listView;
    private boolean filesInitialized = false;

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_camera) {
            startActivityForResult(new Intent(ExplorerActivity.this, ImageCaptureActivity.class), 101);
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_explorer, menu);
        final MenuItem item = menu.findItem(R.id.action_search_explorer);
        final SearchView searchView = (SearchView) MenuItemCompat.getActionView(item);
        searchView.setOnQueryTextListener(this);
        EditText edit = (EditText) searchView.findViewById(R.id.search_src_text);
        edit.setHint("Search by name...");
        edit.setHintTextColor(Color.parseColor("#FFFFFF"));
        MenuItemCompat.setOnActionExpandListener(item, new MenuItemCompat.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                //Reset the adapter
                mView.getPresenter().getLoader().forceLoad();
                return true;
            }
        });
        return true;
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
//        Below method also works but doesn't search inside the directory.

/*        File currentDirectory=new File(mView.getPresenter().getmModel().getmCurrentDir().getPath());
          FilenameFilter filenameFilter=new FilenameFilter() {
            @Override
            public boolean accept(File dir, String filename) {
                return filename.toLowerCase().contains(newText.toLowerCase());
            }
        };
        mView.getPresenter().updateAdapter(Arrays.asList(currentDirectory.listFiles(filenameFilter)));*/
        return true;
    }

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

    private void copyAssets() {
        AssetManager assetManager = getAssets();
        String[] files = null;
        try {
            files = assetManager.list("");
        } catch (IOException e) {
            //Log.e("tag", "Failed to get asset file list.", e);
        }
        if (files != null) for (String filename : files) {
            InputStream in = null;
            OutputStream out = null;
            try {
                if (filename.equalsIgnoreCase("GST_APL.pdf") || filename.equalsIgnoreCase("APL_BANK_DETAILS.pdf")
                        || filename.equalsIgnoreCase("APL_STATUTORY_DETAILS.pdf") || filename.equalsIgnoreCase("PRICE_LIST_GST_01.07.17.pdf")
                        || filename.equalsIgnoreCase("Prices_GST_1..07.pdf") || filename.equalsIgnoreCase("videoplayback.mp4")) {
                    in = assetManager.open(filename);
                    String out1 = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + "/SalesSupport";
                    //File outFile = new File(out, Filename);
                    File outFile = new File(out1, filename);
                    out = new FileOutputStream(outFile);
                    copyFile(in, out);
                }
            } catch (IOException e) {
                //Log.e("tag", "Failed to copy asset file: " + filename, e);
            } finally {
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e) {
                        // NOOP
                    }
                }
                if (out != null) {
                    try {
                        out.close();
                    } catch (IOException e) {
                        // NOOP
                    }
                }
            }
        }
    }

    private void copyFile(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[1024];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        isDefaultfileLoaded = true;
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.setHeaderTitle("Select file type..");
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        int id = item.getItemId();
        switch (id) {
            case R.id.image_menu:
                pickFile("image/*");
                break;
            case R.id.video:
                pickFile("video/*");
                break;
            case R.id.audio:
                pickFile("audio/*");
                break;
            case R.id.document:
                pickFile("application/*,text/*");
                break;
        }
        return true;
    }

    private void pickFile(String mimeType) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType(mimeType);
        startActivityForResult(intent, PICKFILE_RESULT_CODE);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explorer);
        initializeViews();
        registerForContextMenu(fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openContextMenu(fab);
            }
        });
        listView.setMultiChoiceModeListener(new AbsListView.MultiChoiceModeListener() {
            @Override
            public void onItemCheckedStateChanged(android.view.ActionMode mode, int position, long id, boolean checked) {
                if (checked) {
                    positions.add(position);
                }
                final int checkedCount = listView.getCheckedItemCount();
                MenuItem item = mode.getMenu().findItem(R.id.edit);
                switch (checkedCount) {
                    case 0:
                        mode.setSubtitle(null);
                        break;
                    case 1:
                        if (!item.isEnabled()) {
                            item.setEnabled(true);
                            item.setVisible(true);
                        }
                        mode.setSubtitle("One item selected");
                        break;
                    case 2:
                        if (item.isEnabled()) {
                            item.setEnabled(false);
                            item.setVisible(false);
                        }
                        mode.setSubtitle("" + checkedCount + " items selected");
                        break;
                    default:
                        mode.setSubtitle("" + checkedCount + " items selected");
                        break;
                }
            }

            @Override
            public boolean onCreateActionMode(android.view.ActionMode mode, Menu menu) {
                MenuInflater inflater = mode.getMenuInflater();
                inflater.inflate(R.menu.cab_menu, menu);
                mode.setTitle("Select Items");
                return true;
            }

            @Override
            public boolean onPrepareActionMode(android.view.ActionMode mode, Menu menu) {
                return false;
            }

            @Override
            public boolean onActionItemClicked(android.view.ActionMode mode, MenuItem item) {
                if (item.getItemId() == R.id.delete) {
                    confirmDelete();
                } else if (item.getItemId() == R.id.share) {
                    share();
                } else if (item.getItemId() == R.id.edit) {
                    showEditDialog();
                }
                mode.finish();
                return true;
            }

            @Override
            public void onDestroyActionMode(android.view.ActionMode mode) {
            }
        });
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                //startSupportActionMode(mActionModeCallback);
                view.setSelected(true);
                return true;
            }
        });
        processReceivedData();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case PICKFILE_RESULT_CODE:
                if (resultCode == RESULT_OK && data != null) {
                    try {
                        ContentResolver cr = ExplorerActivity.this.getContentResolver();
                        Uri uri = data.getData();
                        String type = cr.getType(uri);
                        if (type.startsWith("image")) {
                            copyFile(mView.getPresenter().getmModel().getmCurrentDir().getPath(), getFilePath(ExplorerActivity.this, uri));
                        } else if (type.startsWith("video")) {
                            copyFile(mView.getPresenter().getmModel().getmCurrentDir().getPath(), getVideoFilePath(ExplorerActivity.this, uri));
                        } else if (type.startsWith("audio")) {
                            copyFile(mView.getPresenter().getmModel().getmCurrentDir().getPath(), getAudioFilePath(ExplorerActivity.this, uri));
                        }
                    } catch (NullPointerException exception) {
                        String path = data.getData().toString();
                        try {
                            copyFile(mView.getPresenter().getmModel().getmCurrentDir().getPath(), new File(new URI(path)).getPath());
                        } catch (URISyntaxException e) {
                            e.printStackTrace();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    //Content Changed so reload.
                    mView.getPresenter().getLoader().forceLoad();
                }
                break;
            case 101:
            case CAPTURE_IMAGE_ACTIVITY_REQUEST_CODE:
                if (resultCode == RESULT_OK) {
                    //Content Changed so reload.
                    mView.getPresenter().getLoader().forceLoad();
                    Toast.makeText(ExplorerActivity.this, "Image saved successfully.", Toast.LENGTH_SHORT).show();
                }
                break;
        }
    }

    private void processReceivedData() {
        if (Intent.ACTION_SEND.equals(action) && type != null) {
            if (type.startsWith("image/") || type.startsWith("video/") || type.startsWith("audio/")) {
                Uri fileUri = receivedIntent.getParcelableExtra(Intent.EXTRA_STREAM);
                copyFile(new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath(), "/SalesSupport").getPath(), getRealPathFromURI(fileUri));
            } else if (type.startsWith("application/")) {
                handleFile();
            }
        } else if (Intent.ACTION_SEND_MULTIPLE.equals(action) && type != null) {
            if (type.startsWith("image/") || type.startsWith("application/")
                    || type.startsWith("audio/") || type.startsWith("video/")) {
                handleMultipleFiles();
            }
        }
    }

    private String getRealPathFromURI(Uri contentUri) {
        String[] proj = {MediaStore.Images.Media.DATA};
        CursorLoader loader = new CursorLoader(ExplorerActivity.this, contentUri, proj, null, null, null);
        Cursor cursor = loader.loadInBackground();
        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        String result = cursor.getString(column_index);
        cursor.close();
        return result;
    }

    private void handleMultipleFiles() {
        ArrayList<Uri> multipleFiles = receivedIntent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
        if (multipleFiles != null) {
            for (Uri file : multipleFiles) {
                copyFile(new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath(), "/SalesSupport").getPath(), file.getPath());
            }
        }
    }

    private void handleFile() {
        Uri fileUri = receivedIntent.getParcelableExtra(Intent.EXTRA_STREAM);
        if (fileUri != null) {
            File myFile = new File(fileUri.getPath());
            copyFile(new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath(), "/SalesSupport").getPath(), myFile.getPath());
        }
    }

    @Override
    public void onBackPressed() {
        if (!mView.getPresenter().homePressed()) {
            super.onBackPressed();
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

    private void copyFile(String fileDirectory, String filePath) {
        if (filePath != null) {
            //Log.v("File Path", filePath);
            ProgressDialogManager dialogManager = new ProgressDialogManager(ExplorerActivity.this);
            dialogManager.showDialog();
            //File rootFolder = Environment.getExternalStorageDirectory();
            //File directory = new File(mView.getPresenter().getmModel().getmCurrentDir().getPath());
            File directory = new File(fileDirectory);
            File sourceFile = new File(filePath);
            String newName = sourceFile.getName();
            File destinationFile = new File(directory, newName);
            if (sourceFile.getPath().equals(destinationFile.getPath())) {
                dialogManager.hideDialog();
                showInfoDialog("Error", "File already exist.");
                return;
            }
            if (!directory.isDirectory()) {
                directory.mkdirs();
            }
            FileChannel source = null;
            FileChannel destination = null;
            try {
                source = new FileInputStream(sourceFile).getChannel();
                destination = new FileOutputStream(destinationFile).getChannel();
                destination.transferFrom(source, 0, source.size());
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                dialogManager.hideDialog();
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
    }

    private void showEditDialog() {
        FragmentManager fm = getSupportFragmentManager();
        EditNameDialog editNameDialog = new EditNameDialog();
        editNameDialog.show(fm, "fragment_edit_name");
    }

    @Override
    public void onFinishEditDialog(String inputText) {
        renameFile(inputText);
    }

    private void renameFile(String inputText) {
        File rootDirectory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath()
                , "/SalesSupport");
        File oldFileName = mView.getPresenter().getAdapter().getItem(positions.get(0));
        String extension = getExtension(oldFileName.getName());
        //New file object with the extension extracted from old file.
        File newFileName = new File(rootDirectory, inputText + "." + extension);
        //Rename the old file to new file.
        oldFileName.renameTo(newFileName);
        //Content Changed so reload.
        mView.getPresenter().getLoader().onContentChanged();
    }

    private String getExtension(String name) {
        String extension = "";
        int i = name.lastIndexOf('.');
        if (i > 0) {
            extension = name.substring(i + 1);
        }
        return extension;
    }

    private void confirmDelete() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete files");
        builder.setMessage("Are you sure?");
        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (delete()) {
                    mView.getPresenter().getLoader().onContentChanged();
                    positions.clear();
                }
            }
        });
        builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        });
        builder.show();
    }

    private void share() {
        ArrayList<Uri> fileUris = new ArrayList<>();
        for (int position : positions) {
            fileUris.add(Uri.fromFile(mView.getPresenter().getAdapter().getItem(position)));
        }
        sendIntent(fileUris);
    }

    private void sendIntent(ArrayList<Uri> fileUris) {
        Intent shareIntent = new Intent();
        shareIntent.setAction(Intent.ACTION_SEND_MULTIPLE);
        shareIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, fileUris);
        shareIntent.setType("*/*");
        startActivity(Intent.createChooser(shareIntent, "Share file.."));
    }

    private boolean delete() {
        boolean deleted = false;
        for (int position : positions) {
            deleted = mView.getPresenter().getAdapter().getItem(position).delete();
        }
        return deleted;
    }
//    private ActionMode.Callback mActionModeCallback = new ActionMode.Callback() {
//
//        // Called when the action mode is created; startActionMode() was called
//        @Override
//        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
//            // Inflate a menu resource providing context menu items
//            MenuInflater inflater = mode.getMenuInflater();
//            inflater.inflate(R.menu.menu_entry_list, menu);
//            return true;
//        }
//
//        // Called each time the action mode is shown. Always called after onCreateActionMode, but
//        // may be called multiple times if the mode is invalidated.
//        @Override
//        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
//            return false; // Return false if nothing is done
//        }
//
//        // Called when the user selects a contextual menu item
//        @Override
//        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
//            return false;
//        }
//
//        // Called when the user exits the action mode
//        @Override
//        public void onDestroyActionMode(ActionMode mode) {
//            //mActionMode = null;
//        }
//    };

    private void initializeViews() {
        if (isDefaultfileLoaded) {
        } else {
            copyAssets();
        }
        receivedIntent = getIntent();
        action = receivedIntent.getAction();
        type = receivedIntent.getType();
        fab = (FloatingActionButton) findViewById(R.id.fabExplorer);
        toolbar = (Toolbar) findViewById(R.id.toolbarExplorer);
        toolbar.setTitle("Digital Locker");
        setSupportActionBar(toolbar);
        mView = (UiView) getSupportFragmentManager().findFragmentById(R.id.file_list);
        listView = mView.getListView();
//        List<File> mData=new ArrayList<>();
//        File file = new File(getFilesDir(), "abc.pdf");
//        mData.add(0,file);
//
//
//        FileArrayAdapter  mFileArrayAdapter = new FileArrayAdapter(mView.getActivity(),
//                R.layout.list_row, mData);
//
//        mView.setListAdapter(mFileArrayAdapter);
//        listView.setAdapter(mFileArrayAdapter);
        listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE_MODAL);
    }

    @TargetApi(Build.VERSION_CODES.KITKAT)
    public String getFilePath(Context context, Uri uri) {
        int currentApiVersion;
        try {
            currentApiVersion = Build.VERSION.SDK_INT;
        } catch (NumberFormatException e) {
            //API 3 will crash if SDK_INT is called
            currentApiVersion = 3;
        }
        if (currentApiVersion >= Build.VERSION_CODES.KITKAT) {
            String filePath = "";
            String wholeID;
            try {
                wholeID = DocumentsContract.getDocumentId(uri);
            } catch (IllegalArgumentException exception) {
                return getRealPathFromURI(uri);
            }
            // Split at colon, use second item in the array
            String id = wholeID.split(":")[1];
            String[] column = {MediaStore.Images.Media.DATA};
            // where id is equal to
            String sel = MediaStore.Images.Media._ID + "=?";
            Cursor cursor = context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    column, sel, new String[]{id}, null);
            int columnIndex = cursor.getColumnIndex(column[0]);
            if (cursor.moveToFirst()) {
                filePath = cursor.getString(columnIndex);
            }
            cursor.close();
            return filePath;
        } else if (currentApiVersion <= Build.VERSION_CODES.HONEYCOMB_MR2 && currentApiVersion >= Build.VERSION_CODES.HONEYCOMB) {
            String[] proj = {MediaStore.Images.Media.DATA};
            String result = null;
            CursorLoader cursorLoader = new CursorLoader(
                    context,
                    uri, proj, null, null, null);
            Cursor cursor = cursorLoader.loadInBackground();
            if (cursor != null) {
                int column_index =
                        cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                cursor.moveToFirst();
                result = cursor.getString(column_index);
            }
            return result;
        } else {
            String[] proj = {MediaStore.Images.Media.DATA};
            Cursor cursor = context.getContentResolver().query(uri, proj, null, null, null);
            int column_index = 0;
            if (cursor != null) {
                column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                cursor.moveToFirst();
                String filePath = cursor.getString(column_index);
                cursor.close();
                return filePath;
            }
            return null;
        }
    }

    @TargetApi(Build.VERSION_CODES.KITKAT)
    public String getVideoFilePath(Context context, Uri uri) {
        int currentApiVersion;
        try {
            currentApiVersion = Build.VERSION.SDK_INT;
        } catch (NumberFormatException e) {
            //API 3 will crash if SDK_INT is called
            currentApiVersion = 3;
        }
        if (currentApiVersion >= Build.VERSION_CODES.KITKAT) {
            String filePath = "";
            String wholeID;
            try {
                wholeID = DocumentsContract.getDocumentId(uri);
            } catch (IllegalArgumentException exception) {
                return getRealPathFromURI(uri);
            }
            // Split at colon, use second item in the array
            String id = wholeID.split(":")[1];
            String[] column = {MediaStore.Video.Media.DATA};
            // where id is equal to
            String sel = MediaStore.Video.Media._ID + "=?";
            Cursor cursor = context.getContentResolver().query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    column, sel, new String[]{id}, null);
            int columnIndex = cursor.getColumnIndex(column[0]);
            if (cursor.moveToFirst()) {
                filePath = cursor.getString(columnIndex);
            }
            cursor.close();
            return filePath;
        } else if (currentApiVersion <= Build.VERSION_CODES.HONEYCOMB_MR2 && currentApiVersion >= Build.VERSION_CODES.HONEYCOMB) {
            String[] proj = {MediaStore.Video.Media.DATA};
            String result = null;
            CursorLoader cursorLoader = new CursorLoader(
                    context,
                    uri, proj, null, null, null);
            Cursor cursor = cursorLoader.loadInBackground();
            if (cursor != null) {
                int column_index =
                        cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA);
                cursor.moveToFirst();
                result = cursor.getString(column_index);
            }
            return result;
        } else {
            String[] proj = {MediaStore.Video.Media.DATA};
            Cursor cursor = context.getContentResolver().query(uri, proj, null, null, null);
            int column_index = 0;
            if (cursor != null) {
                column_index = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA);
                cursor.moveToFirst();
                String filePath = cursor.getString(column_index);
                cursor.close();
                return filePath;
            }
            return null;
        }
    }

    @TargetApi(Build.VERSION_CODES.KITKAT)
    public String getAudioFilePath(Context context, Uri uri) {
        int currentApiVersion;
        try {
            currentApiVersion = Build.VERSION.SDK_INT;
        } catch (NumberFormatException e) {
            //API 3 will crash if SDK_INT is called
            currentApiVersion = 3;
        }
        if (currentApiVersion >= Build.VERSION_CODES.KITKAT) {
            String filePath = "";
            String wholeID;
            try {
                wholeID = DocumentsContract.getDocumentId(uri);
            } catch (IllegalArgumentException exception) {
                return getRealPathFromURI(uri);
            }
            // Split at colon, use second item in the array
            String id = wholeID.split(":")[1];
            String[] column = {MediaStore.Audio.Media.DATA};
            // where id is equal to
            String sel = MediaStore.Audio.Media._ID + "=?";
            Cursor cursor = context.getContentResolver().query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    column, sel, new String[]{id}, null);
            int columnIndex = cursor.getColumnIndex(column[0]);
            if (cursor.moveToFirst()) {
                filePath = cursor.getString(columnIndex);
            }
            cursor.close();
            return filePath;
        } else if (currentApiVersion <= Build.VERSION_CODES.HONEYCOMB_MR2 && currentApiVersion >= Build.VERSION_CODES.HONEYCOMB) {
            String[] proj = {MediaStore.Audio.Media.DATA};
            String result = null;
            CursorLoader cursorLoader = new CursorLoader(
                    context,
                    uri, proj, null, null, null);
            Cursor cursor = cursorLoader.loadInBackground();
            if (cursor != null) {
                int column_index =
                        cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
                cursor.moveToFirst();
                result = cursor.getString(column_index);
            }
            return result;
        } else {
            String[] proj = {MediaStore.Audio.Media.DATA};
            Cursor cursor = context.getContentResolver().query(uri, proj, null, null, null);
            int column_index = 0;
            if (cursor != null) {
                column_index = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
                cursor.moveToFirst();
                String filePath = cursor.getString(column_index);
                cursor.close();
                return filePath;
            }
            return null;
        }
    }
}
