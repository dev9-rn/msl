package com.scube.msl.utils;

import android.content.Context;

import com.scube.msl.pojos.Email;

import java.util.ArrayList;

/**
 * UnSend Emails will listed out in outbox
 */
public class Outbox {
    Context context;
    DatabaseHandler handler;

    public Outbox(Context context) {
        this.context = context;
        handler = new DatabaseHandler(context);
    }

    public void add(Email email) {
        handler.addEmail(email);
    }

    public ArrayList<Email> getOutboxEmails() {
        return handler.getAllEmails();
    }

    public void deleteOutbox() {
        handler.deleteOutbox();
    }
}
