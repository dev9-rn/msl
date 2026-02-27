package com.scube.msl.utils;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.ContactsContract;

import java.io.ByteArrayOutputStream;

/**
 * fetching email id from given Uri
 */
public class ContactsUtil {
    public static String getEmailFromUri(Context context, Uri uri) {
        String contactID = null;
        String contactEmail = null;
        Cursor cursorID = context.getContentResolver().query(
                uri,
                new String[]{ContactsContract.Contacts._ID},
                null, null, null);
        if (cursorID != null)
            if (cursorID.moveToFirst()) {
                contactID = cursorID.getString(cursorID.getColumnIndex(ContactsContract.Contacts._ID));
            }
        if (cursorID != null) {
            cursorID.close();
        }
        Cursor cursorEmail = context.getContentResolver().query(ContactsContract.CommonDataKinds.Email.CONTENT_URI,
                new String[]{ContactsContract.CommonDataKinds.Email.ADDRESS},
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID + "= ?",
                new String[]{contactID},
                null);
        if (cursorEmail != null && cursorEmail.moveToFirst()) {
            contactEmail = cursorEmail.getString(cursorEmail.getColumnIndex(ContactsContract.CommonDataKinds.Email.ADDRESS));
        }
        if (cursorEmail != null) {
            cursorEmail.close();
        }
        return contactEmail;
    }
}
