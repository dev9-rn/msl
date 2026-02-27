package com.scube.msl.network;

import android.content.Context;
import android.widget.Toast;

import com.scube.msl.sessions.ProductsSessionManager;
import com.scube.msl.sessions.SyncSessionManager;
import com.scube.msl.utils.ProgressDialogManager;

/**
 * Created by scube on 10/02/16.
 */
public class DatabaseSynchronizer {
    Context context;
    SyncSessionManager syncSessionManager;

    public DatabaseSynchronizer(Context context, SyncSessionManager syncSessionManager) {
        this.context = context;
        this.syncSessionManager = syncSessionManager;
    }

    public DatabaseSynchronizer(Context context) {
        this.context = context;
    }

    /**
     * synchronize database
     */
    public void synchronizeDatabase() {
        final ProgressDialogManager dialogManager = new ProgressDialogManager(context);
        final ProductsSessionManager sessionManager = new ProductsSessionManager(context);
        if (!sessionManager.isFirstTImeSynchronized()) {
            final ProductSynchronizer synchronizer = new ProductSynchronizer(context);
            dialogManager.showDialog();
            synchronizer.startSynchronization();
            synchronizer.setSyncCompleteListener(new ProductSynchronizer.OnSyncCompleteListener() {
                @Override
                public void onSyncSuccess() {
                    sessionManager.markFirstTimeSynchronized();
                    if (syncSessionManager != null) syncSessionManager.markFirstLogin();
                    dialogManager.hideDialog();
                }

                @Override
                public void onSyncFailure() {
                    dialogManager.hideDialog();
                    Toast.makeText(context, "There was a problem syncing database.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
