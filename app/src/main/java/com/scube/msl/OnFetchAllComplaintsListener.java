package com.scube.msl;

/**
 * OnFetchAllComplaintsListener interface called at complaints and query processing
 */
public interface OnFetchAllComplaintsListener {
    void onAllComplaintsFetched();

    void onAllQueriesFetched();

    void onAllNotificationsFetched();

    void onFailure();
}

