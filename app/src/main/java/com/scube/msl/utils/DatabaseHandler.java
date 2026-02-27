package com.scube.msl.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import com.scube.msl.pojos.Complaint;
import com.scube.msl.pojos.DailyExpense;
import com.scube.msl.pojos.Email;
import com.scube.msl.pojos.location;
import com.scube.msl.pojos.Notifications;
import com.scube.msl.pojos.OrderBookingEntity;
import com.scube.msl.pojos.OutdoorEntry;
import com.scube.msl.pojos.ProductAttributes;
import com.scube.msl.pojos.ProductQuery;
import com.scube.msl.pojos.Products;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

/**
 * Created by scube on 10/12/15.
 */
public class DatabaseHandler extends SQLiteOpenHelper {
    public static final String IMAGE_ID = "id";
    public static final String IMAGE = "image";
    private static final int DATABASE_VERSION = 21;
    private static final String KEY_QUERY_ID = "query_id";
    private static final String KEY_QUERY_DETAILS = "query_details";
    private static final String KEY_QUERY_DATE = "query_date";
    private static final String KEY_PRODUCT_APPLICATION = "product_application";
    private static final String KEY_REQUIREMENT = "requirement";
    private static final String KEY_PRESENT_SUPPLIER = "present_supplier";
    private static final String KEY_QUERY_REMARK = "query_remark";
    private static final String KEY_QUERY_STATUS = "query_status";
    private static final String KEY_QUERY_ACTION_TAKEN = "action_taken";
    private static final String KEY_QUERY_ATTACHMENT = "attachment";
    private static final String KEY_QUERY_UPDATE_DATE = "update_date";
    private static final String KEY_QUERY_PRIORITY = "priority";
    private static final String DATABASE_NAME = "sales";
    //  Image table
    private static final String IMAGES_TABLE = "ImagesTable";
    private static final String LOCATION_TABLE = "LocationTable";
    //    location table
    private static final String KEY_LOCATION_ID = "key";
    private static final String KEY_LATITUDE = "latitude";
    private static final String KEY_LONGITUDE = "longitude";
    private static final String KEY_OFFLINE_LOCATION_ID = "key_offline_location";
    private static final String KEY_OFFLINE_LATITUDE = "latitude_offline";
    private static final String KEY_OFFLINE_LONGITUDE = "longitude_offline";
    private static final String KEY_OFFLINE_DATETIME = "datetime_offline";
    public static DatabaseHandler db;
    private final String OFFLINE_LOCATION_CACHE_TABLE = "offline_location_caches";
    private final String TABLE_PRODUCTS = "ss_products";
    private final String TABLE_OUTDOOR_ENTRY = "ss_outdoor_entry";
    private final String TABLE_PRODUCT_QUERY = "query_table";
    private final String TABLE_DAILY_EXPENSES = "daily_expenses_table";
    private final String TABLE_ORDER_ENTRY = "ss_order_entry";
    private final String TABLE_PRODUCT_ATTRIBUTES = "ss_product_attributes";
    private final String TABLE_COMPANY_DOCUMENT = "company_document";
    private final String TABLE_FAIL_ORDER_BOOKING = "ss_fail_order_booking";
    private final String TABLE_EMAILS = "emails";
    private final String TABLE_PRODUCT_MASTER = "product_master";
    private final String TABLE_ORDER_ENRTY_PRODUCTS = "order_entry_products";
    private final String TABLE_NOTIFICATION = "notification";
    private final String KEY_PRODUCT_TYPE = "product_type";
    //    private final String KEY_SS_PRODUCT_ID = "ss_product_id";
    private final String KEY_PRODUCT_NAME = "product_name";
    private final String KEY_IS_VERSION_UPDATED = "isUpdated";
    private final String KEY_PRODUCT_RATE = "product_rate";
    private final String KEY_PRODUCT_QUANTITY = "product_quantity";
    private final String KEY_PRODUCT_DESCRIPTION = "product_description";
    private final String KEY_PRODUCT_SUBJECT = "quotation_subject";
    private final String KEY_PRODUCT_ID = "product_id";
    private final String KEY_DEFAULT_EMAIL_SUBJECT = "default_email_subject";
    private final String KEY_DEFAULT_EMAIL_BODY = "default_email_body";
    private final String KEY_REF_ID = "reference_id";
    private final String KEY_LAST_SYNC_DATE_TIME = "lastSync";
    private final String KEY_TO_NAME = "to_name";
    private final String KEY_PA_DATE = "date";
    private final String KEY_FILE_PATH = "file_path";
    private final String KEY_EMAIL = "email";
    private final String TABLE_COMPLAINTS = "complaints";
    //Complaints table columns
    private final String KEY_CUSTOMER_EMAIL = "customer_email";
    private final String KEY_CUSTOMER_PHONE = "customer_phone";
    private final String KEY_CUSTOMER_NAME = "customer_name";
    private final String KEY_COMPLAINT_ID = "complaint_id";
    private final String KEY_CUSTOMER_ID = "customer_id";
    private final String KEY_IMAGES_UPLOADED = "images";
    private final String KEY_BATCH_NUMBER = "batch_no";
    private final String KEY_BATCH_DATE = "batch_date";
    private final String KEY_NATURE_OF_COMPLAINT = "nature_of_complaint";
    private final String KEY_COMPLAINT_DETAILS = "complaint_details";
    private final String KEY_SAMPLE_COLLECTED = "sample_collected";
    private final String KEY_RECOMMENDED_ACTION = "recommended_action";
    private final String KEY_COMPLAINT_PRIORITY = "priority";
    private final String KEY_COMPLAINT_REMARKS = "remarks";
    private final String KEY_COMPLAINT_DATE = "complaint_date";
    private final String KEY_COMPLAINT_STATUS = "complaint_status";
    private final String KEY_COMPLAINT_UPDATE_DATE = "update_date";
    private final String KEY_COMPLAINT_ACTION_TAKEN = "action_taken";
    private final String KEY_COMPLAINT_ATTACHMENT = "attachment";
    private final String TABLE_OUTBOX = "outbox";
    private final String KEY_BODY = "body";
    private final String KEY_SUBJECT = "subject";
    private final String KEY_TO = "to_recipients";
    private final String KEY_CC = "cc_recipients";
    private final String KEY_ATTACHMENT_PATH = "attachment_path";
    private final String KEY_FILE_NAME = "fileName";
    private final String KEY_QUOTATION_ID = "quotation_id";
    private final String KEY_PRODUCT_MASTER_ID = "master_id";
    private final String KEY_PRODUCT_MASTER_NAME = "product_name";
    private final String KEY_PRODUCT_MASTER_DATE = "date_created";
    private final String KEY_PRODUCT_STATUS = "status";
    private final String KEY_ENTRY_ID = "entry_id";
    private final String KEY_COMPANY_NAME = "company_name";
    private final String KEY_LOCATION = "location";
    private final String KEY_CONTACT_PERSON = "contact_person";
    private final String KEY_CP_EMAIL = "cp_email";
    private final String KEY_DESIGNATION = "designation";
    private final String KEY_CP_NUMBER = "cp_number";
    private final String KEY_PRODUCT = "product_recommended";
    private final String KEY_E_VOLUME = "expected_volume";
    private final String KEY_P_VOLUME = "potential_volume";
    private final String KEY_MOM = "mom";
    private final String KEY_CATEGORY = "category";
    private final String KEY_PAYMENT_CATEGORY = "payment_category";
    private final String KEY_TYPE = "type_of_business";
    private final String KEY_DATE = "date";
    private final String KEY_ENTRY_STATUS = "entry_status";
    private final String KEY_CLIENT_NAME = "client_name";
    private final String KEY_BILLING_ADDRESS = "billing_address";
    private final String KEY_DELIVERY_ADDRESS = "delivery_address";
    private final String KEY_ITEM_NAME = "item_name";
    private final String KEY_PACKATE_SIZE = "packate_size";
    private final String KEY_DELIVERY_MODE = "delivery_mode";
    private final String KEY_DELIVERY_SCHEDULE = "delivery_schedule";
    private final String KEY_ORDER_PRODUCT_TYPE = "order_product_type";
    private final String KEY_ORDER_PRODUCT_NAME = "order_product_name";
    private final String KEY_ORDER_PACKET_SIZE = "order_packet_size";
    private final String KEY_ORDER_QUANTITY = "order_quantity";
    private final String KEY_ORDER_CONTAINER = "order_container";
    private final String KEY_ORDER_RATE = "order_rate";
    private final String KEY_ORDER_DESCRIPTION = "order_description";
    private final String KEY_IS_EXCIES = "is_excies";
    private final String KEY_EXCIES = "excies";
    private final String KEY_IS_VAT = "is_vat";
    private final String KEY_IS_CST = "is_cst";
    private final String KEY_NOTE = "note";
    //    Daily Expenses Table
    private final String KEY_SERIAL_NUMBER = "sr_no";
    private final String KEY_USER_ID = "user_id";
    private final String KEY_USER_NAME = "user_name";
    private final String KEY_VISITED_LOCATION = "visited_locaion";
    private final String KEY_EXPENSES_DATE = "date";
    private final String KEY_CONVEYANCE_AMOUNT = "conveyance_amount";
    private final String KEY_CONVEYANCE_AMOUNT2 = "conveyance2_amount";
    private final String KEY_CONVEYANCE_POE = "conveyance_poe";
    private final String KEY_TRAVELLING_AMOUNT = "travelling_amount";
    private final String KEY_TRAVELLING_POE = "travelling_poe";
    private final String KEY_PETROL_AMOUNT = "petrol_amount";
    private final String KEY_PETROL_POE = "petrol_poe";
    private final String KEY_LB_AMOUNT = "lb_amount";
    private final String KEY_LB_POE = "lb_poe";
    private final String KEY_MOBILE_AMOUNT = "mobile_amount";
    private final String KEY_MOBILE_POE = "mobile_poe";
    private final String KEY_FOOD_AMOUNT = "food_amount";
    private final String KEY_FOOD_POE = "food_poe";
    private final String KEY_MISC_AMOUNT = "misc_amount";
    private final String KEY_MISC_POE = "misc_poe";
    private final String KEY_OTHER_AMOUNT = "other_amount";
    private final String KEY_OTHER_POE = "other_poe";
    private final String KEY_OTHER_EXPENSES = "other_expense";
    private final String KEY_ADVANCE = "advance";
    private final String KEY_TOTAL = "total";
    private final String KEY_REMARK = "remark";
    private final String KEY_TIMESTAMP = "timestamp";
    private final String KEY_CONVEYANCE_BUS_POE_IMAGE = "bus";
    private final String KEY_CONVEYANCE_AUTO_POE_IMAGE = "auto";
    private final String KEY_PETROL_POE_IMAGE = "petrol";
    private final String KEY_TRAVELLING_POE_IMAGE = "travelling";
    private final String KEY_LB_POE_IMAGE = "lb";
    private final String KEY_MOBILE_POE_IMAGE = "mobile";
    private final String KEY_FOOD_POE_IMAGE = "food";
    private final String KEY_MISC_POE_IMAGE = "misc";
    private final String KEY_OTHER_POE_IMAGE = "other";
    //digital locker table
    private final String KEY_DOCUMENT_PATH = "path";
    DateFormat iso8601Format;
    //  Notification Table
    private final String KEY_ID = "ID";
    private final String KEY_TITLE = "TITLE";
    private final String KEY_MESSAGE = "MESSAGE";
    private final String KEY_PAYLOAD = "PAYLOAD";
    private final String KEY_IMAGE_URL = "IMAGE_URL";
    private final String KEY_NOTIFICATION_TIMESTAMP = "NOTIFICATION_TIMESTAMP";
    private final String KEY_IS_READ = "IS_READ";
    private final String KEY_ACTIVITY = "ACTIVITY";

    public DatabaseHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static byte[] retriveImageFromDB(DatabaseHandler handler) {
        SQLiteDatabase db = handler.getWritableDatabase();
        Cursor cursor = db.query(true, IMAGES_TABLE, new String[]{IMAGE,},
                null, null, null, null,
                IMAGE_ID + " DESC", "1");
        if (cursor.moveToFirst()) {
            byte[] blob = cursor.getBlob(cursor.getColumnIndex(IMAGE));
            cursor.close();
            return blob;
        }
        cursor.close();
        return null;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_PRODUCTS_TABLE = "CREATE TABLE " + TABLE_PRODUCTS + " ("
                /*  + KEY_SS_PRODUCT_ID + " VARCHAR(100),"*/
                + KEY_PRODUCT_TYPE + " VARCHAR(100),"
                + KEY_PRODUCT_NAME + " VARCHAR(100),"
                + KEY_PRODUCT_RATE + " VARCHAR(100),"
                + KEY_PRODUCT_QUANTITY + " VARCHAR(100),"
                + KEY_PRODUCT_DESCRIPTION + " VARCHAR(100),"
                + KEY_PRODUCT_SUBJECT + " VARCHAR(300),"
                + KEY_DEFAULT_EMAIL_SUBJECT + " VARCHAR(200),"
                + KEY_DEFAULT_EMAIL_BODY + " VARCHAR(300),"
                + KEY_LAST_SYNC_DATE_TIME + " VARCHAR(300),"
                + KEY_IS_VERSION_UPDATED + " VARCHAR(100)" + ")";
        String CREATE_OUTDOOR_ENTRY_TABLE = "CREATE TABLE " + TABLE_OUTDOOR_ENTRY + " ("
                + KEY_ENTRY_ID + " VARCHAR(200),"
                + KEY_COMPANY_NAME + " VARCHAR(200),"
                + KEY_LOCATION + " VARCHAR(200),"
                + KEY_CONTACT_PERSON + " VARCHAR(200),"
                + KEY_CP_EMAIL + " VARCHAR(200),"
                + KEY_DESIGNATION + " VARCHAR(200),"
                + KEY_CP_NUMBER + " VARCHAR(200),"
                + KEY_PRODUCT + " VARCHAR(200),"
                + KEY_E_VOLUME + " VARCHAR(200),"
                + KEY_P_VOLUME + " VARCHAR(200),"
                + KEY_MOM + " VARCHAR(300),"
                + KEY_CATEGORY + " VARCHAR(200),"
                + KEY_PAYMENT_CATEGORY + " VARCHAR(200),"
                + KEY_TYPE + " VARCHAR(200),"
                + KEY_DATE + " VARCHAR(200),"
                + KEY_FILE_PATH + " VARCHAR(200),"
                + KEY_ENTRY_STATUS + " VARCHAR(200)" + ")";
        //sagar
        String CREATE_ORDER_ENTRY_TABLE = "CREATE TABLE " + TABLE_ORDER_ENTRY + " ("
                + KEY_ENTRY_ID + " VARCHAR(200),"
                + KEY_CLIENT_NAME + " VARCHAR(200),"
                + KEY_BILLING_ADDRESS + " VARCHAR(200),"
                + KEY_DELIVERY_ADDRESS + " VARCHAR(200),"
                + KEY_ITEM_NAME + " VARCHAR(200),"
                + KEY_PACKATE_SIZE + " VARCHAR(200),"
                + KEY_DELIVERY_MODE + " VARCHAR(200),"
                + KEY_DELIVERY_SCHEDULE + " VARCHAR(200),"
                + KEY_IS_EXCIES + " VARCHAR(200),"
                + KEY_EXCIES + " VARCHAR(200),"
                + KEY_IS_VAT + " VARCHAR(200),"
                + KEY_IS_CST + " VARCHAR(300),"
                + KEY_NOTE + " VARCHAR(200)"
                + ")";
        String CREATE_TABLE_PRODUCT_ATTRIBUTES = "CREATE TABLE " + TABLE_PRODUCT_ATTRIBUTES + " ("
                + KEY_REF_ID + " VARCHAR(50),"
                + KEY_TO_NAME + " VARCHAR(100),"
                + KEY_PA_DATE + " VARCHAR(50),"
                + KEY_FILE_PATH + " VARCHAR(200)"
                + ")";
        String CREATE_TABLE_COMPANY_DOCUMENT = "CREATE TABLE " + TABLE_COMPANY_DOCUMENT + " ("
                + KEY_DOCUMENT_PATH + " VARCHAR(50)"
                + ")";
        String CREATE_TABLE_COMPLAINTS = "CREATE TABLE " + TABLE_COMPLAINTS + " ("
                + KEY_COMPLAINT_ID + " VARCHAR(100),"
                + KEY_CUSTOMER_NAME + " VARCHAR(100),"
                + KEY_CUSTOMER_ID + " INTEGER,"
                + KEY_PRODUCT_ID + " INTEGER,"
                + KEY_PRODUCT_NAME + " VARCHAR(100),"
                + KEY_BATCH_NUMBER + " VARCHAR(100),"
                + KEY_BATCH_DATE + " DATE,"
                + KEY_NATURE_OF_COMPLAINT + " VARCHAR(100),"
                + KEY_COMPLAINT_DETAILS + " VARCHAR(100),"
                + KEY_SAMPLE_COLLECTED + " INTEGER DEFAULT 0,"
                + KEY_IMAGES_UPLOADED + " VARCHAR(100),"
                + KEY_RECOMMENDED_ACTION + " VARCHAR(100),"
                + KEY_COMPLAINT_PRIORITY + " VARCHAR(100),"
                + KEY_COMPLAINT_REMARKS + " VARCHAR(100),"
                + KEY_COMPLAINT_STATUS + " INTEGER DEFAULT 0,"
                + KEY_COMPLAINT_ACTION_TAKEN + " VARCHAR(100),"
                + KEY_COMPLAINT_ATTACHMENT + " VARCHAR(100),"
                + KEY_COMPLAINT_DATE + " VARCHAR(100),"
                + KEY_COMPLAINT_UPDATE_DATE + " VARCHAR(100)"
                + ")";
        String CREATE_TABLE_QUERY = "CREATE TABLE " + TABLE_PRODUCT_QUERY + " ("
                + KEY_QUERY_ID + " VARCHAR(100),"
                + KEY_CUSTOMER_NAME + " VARCHAR(100),"
                + KEY_CUSTOMER_EMAIL + " VARCHAR(100),"
                + KEY_CUSTOMER_PHONE + " VARCHAR(100),"
                + KEY_CUSTOMER_ID + " INTEGER,"
                + KEY_QUERY_DETAILS + " VARCHAR(2000),"
                + KEY_QUERY_DATE + " VARCHAR(100),"
                + KEY_PRODUCT_APPLICATION + " VARCHAR(2000),"
                + KEY_IMAGES_UPLOADED + " VARCHAR(100),"
                + KEY_SAMPLE_COLLECTED + " INTEGER DEFAULT 0,"
                + KEY_REQUIREMENT + " INTEGER DEFAULT 0,"
                + KEY_PRESENT_SUPPLIER + " VARCHAR(100),"
                + KEY_QUERY_REMARK + " VARCHAR(2000),"
                + KEY_RECOMMENDED_ACTION + " VARCHAR(100),"
                + KEY_QUERY_PRIORITY + " VARCHAR(100),"
                + KEY_QUERY_STATUS + " INTEGER DEFAULT 0,"
                + KEY_QUERY_ACTION_TAKEN + " VARCHAR(100),"
                + KEY_QUERY_ATTACHMENT + " VARCHAR(100),"
                + KEY_QUERY_UPDATE_DATE + " VARCHAR(100)"
                + ")";
        String CREATE_TABLE_FAIL_ORDER_BOOKING = "CREATE TABLE " + TABLE_FAIL_ORDER_BOOKING + " ("
                + KEY_TO_NAME + " VARCHAR(100),"
                + KEY_FILE_PATH + " VARCHAR(200),"
                + KEY_PRODUCT + " VARCHAR(200)"
                + ")";
        String CREATE_TABLE_EMAILS = "CREATE TABLE " + TABLE_EMAILS + " ("
                + KEY_EMAIL + " VARCHAR(50)" + ")";
        String CREATE_TABLE_OUTBOX = "CREATE TABLE " + TABLE_OUTBOX + " ("
                + KEY_BODY + " VARCHAR(500),"
                + KEY_SUBJECT + " VARCHAR(100),"
                + KEY_TO + " VARCHAR(200),"
                + KEY_CC + " VARCHAR(200),"
                + KEY_ATTACHMENT_PATH + " VARCHAR(500),"
                + KEY_FILE_NAME + " VARCHAR(100),"
                + KEY_QUOTATION_ID + " VARCHAR(100)" + ")";
        String CREATE_TABLE_PRODUCT_MASTER = "CREATE TABLE " + TABLE_PRODUCT_MASTER + " ("
                + KEY_PRODUCT_MASTER_ID + " INTEGER,"
                + KEY_PRODUCT_MASTER_NAME + " VARCHAR(100),"
                + KEY_PRODUCT_MASTER_DATE + " VARCHAR(50),"
                + KEY_PRODUCT_STATUS + " VARCHAR(50)" + ")";
        String CREATE_TABLE_ORDER_ENRTY_PRODUCTS = "CREATE TABLE " + TABLE_ORDER_ENRTY_PRODUCTS + " ("
                + KEY_ORDER_PRODUCT_TYPE + " text ,"//0
                + KEY_ORDER_PRODUCT_NAME + " text ,"//1
                + KEY_ORDER_PACKET_SIZE + " text ,"//2
                + KEY_ORDER_CONTAINER + " text ,"//3
                + KEY_ORDER_QUANTITY + " text ,"//4
                + KEY_ORDER_RATE + " text ,"//5
                + KEY_ORDER_DESCRIPTION + " text )";//6
        String CRATE_TABLE_DAILY_EXPENSES = "CREATE TABLE " + TABLE_DAILY_EXPENSES + " ( "
                + KEY_SERIAL_NUMBER + " text ,"
                + KEY_USER_ID + " text ,"
                + KEY_USER_NAME + " text ,"
                + KEY_VISITED_LOCATION + " text ,"
                + KEY_EXPENSES_DATE + " DATE,"
                + KEY_CONVEYANCE_AMOUNT + " text ,"
                + KEY_CONVEYANCE_AMOUNT2 + " text ,"
                + KEY_CONVEYANCE_POE + " text ,"
                + KEY_TRAVELLING_AMOUNT + " text ,"
                + KEY_TRAVELLING_POE + " text ,"
                + KEY_PETROL_AMOUNT + " text ,"
                + KEY_PETROL_POE + " text ,"
                + KEY_LB_AMOUNT + " text ,"
                + KEY_LB_POE + " text ,"
                + KEY_OTHER_POE + " text ,"
                + KEY_MOBILE_AMOUNT + " text ,"
                + KEY_MOBILE_POE + " text ,"
                + KEY_FOOD_AMOUNT + " text ,"
                + KEY_FOOD_POE + " text ,"
                + KEY_MISC_AMOUNT + " text ,"
                + KEY_MISC_POE + " text ,"
                + KEY_OTHER_AMOUNT + " text ,"
                + KEY_OTHER_EXPENSES + " text ,"
                + KEY_ADVANCE + " text ,"
                + KEY_TOTAL + " text ,"
                + KEY_REMARK + " text ,"
                + KEY_TIMESTAMP + " text )";
        String CREATE_IMAGES_TABLE =
                "CREATE TABLE " + IMAGES_TABLE + " (" +
                        IMAGE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + IMAGE + " BLOB NOT NULL );";
        String CREATE_LOCATION_DETAILS_TABLE = "CREATE TABLE " + LOCATION_TABLE + " ("
                + KEY_LOCATION_ID + " text ,"
                + KEY_LATITUDE + " text ,"
                + KEY_LONGITUDE + " text )";
        String CREATE_OFFLINE_LOCATION_CACHE_TABLE = "CREATE TABLE " + OFFLINE_LOCATION_CACHE_TABLE + " ("
                + KEY_OFFLINE_LOCATION_ID + " INTEGER primary key AUTOINCREMENT, "
                + KEY_OFFLINE_DATETIME + " text ,"
                + KEY_OFFLINE_LATITUDE + " text ,"
                + KEY_OFFLINE_LONGITUDE + " text )";
        db.execSQL(CREATE_OFFLINE_LOCATION_CACHE_TABLE);
        db.execSQL(CREATE_PRODUCTS_TABLE);
        db.execSQL(CREATE_OUTDOOR_ENTRY_TABLE);
        db.execSQL(CREATE_ORDER_ENTRY_TABLE);
        db.execSQL(CREATE_TABLE_PRODUCT_ATTRIBUTES);
        db.execSQL(CREATE_TABLE_FAIL_ORDER_BOOKING);
        db.execSQL(CREATE_TABLE_EMAILS);
        db.execSQL(CREATE_TABLE_COMPLAINTS);
        db.execSQL(CREATE_TABLE_OUTBOX);
        db.execSQL(CREATE_TABLE_PRODUCT_MASTER);
        db.execSQL(CREATE_TABLE_ORDER_ENRTY_PRODUCTS);
        db.execSQL(CREATE_TABLE_QUERY);
        db.execSQL(CRATE_TABLE_DAILY_EXPENSES);
        db.execSQL(CREATE_TABLE_COMPANY_DOCUMENT);
        db.execSQL(CREATE_IMAGES_TABLE);
        db.execSQL(CREATE_LOCATION_DETAILS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        //if (newVersion == DATABASE_VERSION) {
        String dropTable = "DROP TABLE IF EXISTS ";
        db.execSQL(dropTable + TABLE_COMPLAINTS);
        db.execSQL(dropTable + TABLE_PRODUCT_QUERY);
        db.execSQL(dropTable + TABLE_DAILY_EXPENSES);
        db.execSQL(dropTable + OFFLINE_LOCATION_CACHE_TABLE);
        String CREATE_TABLE_QUERY = "CREATE TABLE " + TABLE_PRODUCT_QUERY + " ("
                + KEY_QUERY_ID + " VARCHAR(100),"
                + KEY_CUSTOMER_NAME + " VARCHAR(100),"
                + KEY_CUSTOMER_EMAIL + " VARCHAR(100),"
                + KEY_CUSTOMER_PHONE + " VARCHAR(100),"
                + KEY_CUSTOMER_ID + " INTEGER,"
                + KEY_QUERY_DETAILS + " VARCHAR(2000),"
                + KEY_QUERY_DATE + " VARCHAR(100),"
                + KEY_PRODUCT_APPLICATION + " VARCHAR(2000),"
                + KEY_IMAGES_UPLOADED + " VARCHAR(100),"
                + KEY_SAMPLE_COLLECTED + " INTEGER DEFAULT 0,"
                + KEY_REQUIREMENT + " INTEGER DEFAULT 0,"
                + KEY_PRESENT_SUPPLIER + " VARCHAR(100),"
                + KEY_QUERY_REMARK + " VARCHAR(2000),"
                + KEY_RECOMMENDED_ACTION + " VARCHAR(100),"
                + KEY_QUERY_PRIORITY + " VARCHAR(100),"
                + KEY_QUERY_STATUS + " INTEGER DEFAULT 0,"
                + KEY_QUERY_ACTION_TAKEN + " VARCHAR(100),"
                + KEY_QUERY_ATTACHMENT + " VARCHAR(100),"
                + KEY_QUERY_UPDATE_DATE + " VARCHAR(100)"
                + ")";
        String CREATE_TABLE_COMPLAINTS = "CREATE TABLE " + TABLE_COMPLAINTS + " ("
                + KEY_COMPLAINT_ID + " VARCHAR(100),"
                + KEY_CUSTOMER_NAME + " VARCHAR(100),"
                + KEY_CUSTOMER_ID + " INTEGER,"
                + KEY_PRODUCT_ID + " INTEGER,"
                + KEY_PRODUCT_NAME + " VARCHAR(100),"
                + KEY_BATCH_NUMBER + " VARCHAR(100),"
                + KEY_BATCH_DATE + " DATE,"
                + KEY_NATURE_OF_COMPLAINT + " VARCHAR(100),"
                + KEY_COMPLAINT_DETAILS + " VARCHAR(100),"
                + KEY_SAMPLE_COLLECTED + " INTEGER DEFAULT 0,"
                + KEY_IMAGES_UPLOADED + " VARCHAR(100),"
                + KEY_RECOMMENDED_ACTION + " VARCHAR(100),"
                + KEY_COMPLAINT_PRIORITY + " VARCHAR(100),"
                + KEY_COMPLAINT_REMARKS + " VARCHAR(100),"
                + KEY_COMPLAINT_STATUS + " INTEGER DEFAULT 0,"
                + KEY_COMPLAINT_ACTION_TAKEN + " VARCHAR(100),"
                + KEY_COMPLAINT_ATTACHMENT + " VARCHAR(100),"
                + KEY_COMPLAINT_DATE + " VARCHAR(100),"
                + KEY_COMPLAINT_UPDATE_DATE + " VARCHAR(100)"
                + ")";
        String CRATE_TABLE_DAILY_EXPENSES = "CREATE TABLE " + TABLE_DAILY_EXPENSES + " ( "
                + KEY_SERIAL_NUMBER + " text ,"
                + KEY_USER_ID + " text ,"
                + KEY_USER_NAME + " text ,"
                + KEY_VISITED_LOCATION + " text ,"
                + KEY_EXPENSES_DATE + " DATE,"
                + KEY_CONVEYANCE_AMOUNT + " text ,"
                + KEY_CONVEYANCE_AMOUNT2 + " text ,"
                + KEY_CONVEYANCE_POE + " text ,"
                + KEY_TRAVELLING_AMOUNT + " text ,"
                + KEY_TRAVELLING_POE + " text ,"
                + KEY_PETROL_AMOUNT + " text ,"
                + KEY_PETROL_POE + " text ,"
                + KEY_LB_AMOUNT + " text ,"
                + KEY_LB_POE + " text ,"
                + KEY_MOBILE_AMOUNT + " text ,"
                + KEY_MOBILE_POE + " text ,"
                + KEY_FOOD_AMOUNT + " text ,"
                + KEY_FOOD_POE + " text ,"
                + KEY_MISC_AMOUNT + " text ,"
                + KEY_MISC_POE + " text ,"
                + KEY_OTHER_AMOUNT + " text ,"
                + KEY_OTHER_POE + " text ,"
                + KEY_OTHER_EXPENSES + " text ,"
                + KEY_ADVANCE + " text ,"
                + KEY_TOTAL + " text ,"
                + KEY_REMARK + " text ,"
                + KEY_TIMESTAMP + " text )";
        String CREATE_OFFLINE_LOCATION_CACHE_TABLE = "CREATE TABLE " + OFFLINE_LOCATION_CACHE_TABLE + " ("
                + KEY_OFFLINE_LOCATION_ID + " INTEGER primary key AUTOINCREMENT, "
                + KEY_OFFLINE_DATETIME + " text ,"
                + KEY_OFFLINE_LATITUDE + " text ,"
                + KEY_OFFLINE_LONGITUDE + " text )";
        db.execSQL(CREATE_TABLE_QUERY);
        db.execSQL(CREATE_TABLE_COMPLAINTS);
        db.execSQL(CRATE_TABLE_DAILY_EXPENSES);
        db.execSQL(CREATE_OFFLINE_LOCATION_CACHE_TABLE);
    }

    /**
     * Database method to add products in DB
     *
     * @param products
     */
    public void insertProducts(ArrayList<Products> products) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values;
        for (int i = 0; i < products.size(); i++) {
            try {
                values = new ContentValues();
                values.put(KEY_PRODUCT_TYPE, products.get(i).getProductType());
                values.put(KEY_PRODUCT_NAME, products.get(i).getProductName());
                values.put(KEY_PRODUCT_RATE, products.get(i).getProductRate());
                values.put(KEY_PRODUCT_QUANTITY, products.get(i).getProductQuantity());
                values.put(KEY_PRODUCT_DESCRIPTION, products.get(i).getProductDescription());
                values.put(KEY_PRODUCT_SUBJECT, products.get(i).getProductSubject());
                values.put(KEY_DEFAULT_EMAIL_SUBJECT, products.get(i).getDefaultEmailSubject());
                values.put(KEY_DEFAULT_EMAIL_BODY, products.get(i).getDefaultEmailBody());
                values.put(KEY_LAST_SYNC_DATE_TIME, products.get(i).getLastUpdatedDatetime());
                db.insert(TABLE_PRODUCTS, null, values);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        db.close();
    }

    /**
     * @return ArrayList Of Queries
     */
    public ArrayList<ProductQuery> getAllQueries() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<ProductQuery> queryList = new ArrayList<>();
        try {
            String query = "SELECT * FROM " + TABLE_PRODUCT_QUERY;
            Cursor cursor = db.rawQuery(query, null);
            iso8601Format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            while (cursor.moveToNext()) {
                queryList.add(convertToQueryPOJO(cursor));
            }
            cursor.close();
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Collections.reverse(queryList);
        return queryList;
    }

    public void insertLocationupdates(ArrayList<location> locationArrayList) {
        SQLiteDatabase database = this.getWritableDatabase();
        ContentValues values;
        for (int i = 0; i < locationArrayList.size(); i++) {
            try {
                values = new ContentValues();
                values.put(KEY_LOCATION_ID, locationArrayList.get(i).getId());
                values.put(KEY_LONGITUDE, locationArrayList.get(i).getLatitude());
                values.put(KEY_LONGITUDE, locationArrayList.get(i).getLongitude());
                database.insert(LOCATION_TABLE, null, values);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        database.close();
    }

    /**
     * get query as per request on productQueryId
     *
     * @param productQueryId
     * @return
     */
    public ProductQuery getParticularQuery(String productQueryId) {
        ProductQuery productQuery = null;
        String query = "SELECT * FROM " + TABLE_PRODUCT_QUERY + " WHERE " + KEY_QUERY_ID + " = '" + productQueryId + "'";
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        try {
            if (cursor.moveToFirst()) {
                do {
                    productQuery = new ProductQuery();
                    productQuery.setQueryId(cursor.getString(cursor.getColumnIndex(KEY_QUERY_ID)));
                    productQuery.setCustomerId(Integer.valueOf(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_ID))));
                    productQuery.setCustomerName(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_NAME)));
                    productQuery.setCustomerEmail(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_EMAIL)));
                    productQuery.setCustomerPhone(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_PHONE)));
                    productQuery.setQueryDetails(cursor.getString(cursor.getColumnIndex(KEY_QUERY_DETAILS)));
                    productQuery.setProductApplication(cursor.getString(cursor.getColumnIndex(KEY_PRODUCT_APPLICATION)));
                    productQuery.setRequirement(cursor.getString(cursor.getColumnIndex(KEY_REQUIREMENT)));
                    productQuery.setPresentSupplier(cursor.getString(cursor.getColumnIndex(KEY_PRESENT_SUPPLIER)));
                    productQuery.setImageUrl(cursor.getString(cursor.getColumnIndex(KEY_IMAGES_UPLOADED)));
                    productQuery.setSampleCollected(cursor.getInt(cursor.getColumnIndex(KEY_SAMPLE_COLLECTED)));
                    productQuery.setRecommendedAction(cursor.getString(cursor.getColumnIndex(KEY_RECOMMENDED_ACTION)));
                    productQuery.setPriority(cursor.getString(cursor.getColumnIndex(KEY_QUERY_PRIORITY)));
                    productQuery.setRemarks(cursor.getString(cursor.getColumnIndex(KEY_QUERY_REMARK)));
                    productQuery.setQueryStatus(cursor.getInt(cursor.getColumnIndex(KEY_QUERY_STATUS)));
                    productQuery.setActionTaken(cursor.getString(cursor.getColumnIndex(KEY_QUERY_ACTION_TAKEN)));
                    productQuery.setAttachment(cursor.getString(cursor.getColumnIndex(KEY_QUERY_ATTACHMENT)));
                    try {
                        iso8601Format = new SimpleDateFormat("yyyy-MM-dd");
                        productQuery.setDateCreated(iso8601Format.parse(cursor.getString(cursor.getColumnIndex(KEY_QUERY_DATE))));
                        productQuery.setDateUpdated(iso8601Format.parse(cursor.getString(cursor.getColumnIndex(KEY_QUERY_UPDATE_DATE))));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }
        return productQuery;
    }

    /**
     * DB method to retrieve all expenses
     *
     * @return
     */
    public ArrayList<DailyExpense> getAllExpenses() {
        SQLiteDatabase sqLiteDatabase = this.getReadableDatabase();
        ArrayList<DailyExpense> dailyExpenseArrayList = new ArrayList<>();
        DailyExpense dailyExpense;
        String query = "SELECT * FROM " + TABLE_DAILY_EXPENSES;
        Cursor cursor = sqLiteDatabase.rawQuery(query, null);
        while (cursor.moveToNext()) {
            dailyExpense = new DailyExpense();
            dailyExpense.setSerailNumber(cursor.getString(cursor.getColumnIndex(KEY_SERIAL_NUMBER)));
            dailyExpense.setUserId(cursor.getString(cursor.getColumnIndex(KEY_USER_ID)));
            dailyExpense.setUserName(cursor.getString(cursor.getColumnIndex(KEY_USER_NAME)));
            dailyExpense.setVisitedLocation(cursor.getString(cursor.getColumnIndex(KEY_VISITED_LOCATION)));
            dailyExpense.setDate(cursor.getString(cursor.getColumnIndex(KEY_EXPENSES_DATE)));
            dailyExpense.setConveyanceAmount(cursor.getString(cursor.getColumnIndex(KEY_CONVEYANCE_AMOUNT)));
            dailyExpense.setConveyanceAmount2(cursor.getString(cursor.getColumnIndex(KEY_CONVEYANCE_AMOUNT2)));
            dailyExpense.setConveyancePoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_CONVEYANCE_POE))));
            dailyExpense.setTravellingAmount(cursor.getString(cursor.getColumnIndex(KEY_TRAVELLING_AMOUNT)));
            dailyExpense.setTravellingPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_TRAVELLING_POE))));
            dailyExpense.setPetrolAmount(cursor.getString(cursor.getColumnIndex(KEY_PETROL_AMOUNT)));
            dailyExpense.setPetrolPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_PETROL_POE))));
            dailyExpense.setLbAmount(cursor.getString(cursor.getColumnIndex(KEY_LB_AMOUNT)));
            dailyExpense.setLbPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_LB_POE))));
            dailyExpense.setMobileAmount(cursor.getString(cursor.getColumnIndex(KEY_MOBILE_AMOUNT)));
            dailyExpense.setMobilePoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_MOBILE_POE))));
            dailyExpense.setFoodAmount(cursor.getString(cursor.getColumnIndex(KEY_FOOD_AMOUNT)));
            dailyExpense.setFoodPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_FOOD_POE))));
            dailyExpense.setMiscAmount(cursor.getString(cursor.getColumnIndex(KEY_MISC_AMOUNT)));
            dailyExpense.setMiscPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_MISC_POE))));
            dailyExpense.setOtherAmount(cursor.getString(cursor.getColumnIndex(KEY_OTHER_AMOUNT)));
            dailyExpense.setOtherPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_OTHER_POE))));
            dailyExpense.setOtherExpenses(cursor.getString(cursor.getColumnIndex(KEY_OTHER_EXPENSES)));
            dailyExpense.setAdvanced(cursor.getString(cursor.getColumnIndex(KEY_ADVANCE)));
            dailyExpense.setTotal(cursor.getString(cursor.getColumnIndex(KEY_TOTAL)));
            dailyExpense.setRemark(cursor.getString(cursor.getColumnIndex(KEY_REMARK)));
            dailyExpense.setTimeStamp(cursor.getString(cursor.getColumnIndex(KEY_TIMESTAMP)));
           /* dailyExpense.setOther_poe_img(new File(cursor.getString(cursor.getColumnIndex(KEY_OTHER_POE_IMAGE))));
            dailyExpense.setMisc_poe_image(new File(cursor.getString(cursor.getColumnIndex(KEY_MISC_POE_IMAGE))));
            dailyExpense.setFood_poe_image(new File(cursor.getString(cursor.getColumnIndex(KEY_FOOD_POE_IMAGE))));
            dailyExpense.setMobile_poe_image(new File(cursor.getString(cursor.getColumnIndex(KEY_MOBILE_POE_IMAGE))));
            dailyExpense.setLb_poe_image(new File(cursor.getString(cursor.getColumnIndex(KEY_LB_POE_IMAGE))));
            dailyExpense.setTravelling_poe_image(new File(cursor.getString(cursor.getColumnIndex(KEY_TRAVELLING_POE_IMAGE))));
            dailyExpense.setConveyance_poe_imageAUTO(new File(cursor.getString(cursor.getColumnIndex(KEY_CONVEYANCE_AUTO_POE_IMAGE))));
            dailyExpense.setConveyance_poe_imageBUS(new File(cursor.getString(cursor.getColumnIndex(KEY_CONVEYANCE_BUS_POE_IMAGE))));*/
            dailyExpenseArrayList.add(dailyExpense);
        }
        cursor.close();
        sqLiteDatabase.close();
//        Collections.reverse(dailyExpenseArrayList);
        return dailyExpenseArrayList;
    }

    /**
     * DB method to insert expenses
     * @param
     */
    public void insertDailyExpenses(DailyExpense expense) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        try {
            values.put(KEY_SERIAL_NUMBER,expense.getSerailNumber());
            values.put(KEY_USER_ID, expense.getUserId());
            values.put(KEY_USER_NAME, expense.getUserName());
            values.put(KEY_VISITED_LOCATION, expense.getVisitedLocation());
            values.put(KEY_EXPENSES_DATE, expense.getDate());
            values.put(KEY_CONVEYANCE_AMOUNT, expense.getConveyanceAmount());
            values.put(KEY_CONVEYANCE_AMOUNT2, expense.getConveyanceAmount2());
            values.put(KEY_CONVEYANCE_POE, expense.isConveyancePoeBUS());
            values.put(KEY_TRAVELLING_AMOUNT, expense.getTravellingAmount());
            values.put(KEY_TRAVELLING_POE, expense.isTravellingPoe());
            values.put(KEY_PETROL_AMOUNT, expense.getPetrolAmount());
            values.put(KEY_PETROL_POE, expense.isPetrolPoe());
            values.put(KEY_LB_AMOUNT, expense.getLbAmount());
            values.put(KEY_LB_POE, expense.isLbPoe());
            values.put(KEY_MOBILE_AMOUNT, expense.getMobileAmount());
            values.put(KEY_MOBILE_POE, expense.isMobilePoe());
            values.put(KEY_FOOD_AMOUNT, expense.getFoodAmount());
            values.put(KEY_FOOD_POE, expense.isFoodPoe());
            values.put(KEY_MISC_AMOUNT, expense.getMiscAmount());
            values.put(KEY_MISC_POE, expense.isMiscPoe());
            values.put(KEY_OTHER_AMOUNT, expense.getOtherAmount());
            values.put(KEY_OTHER_POE, expense.isOtherPoe());
            values.put(KEY_OTHER_EXPENSES, expense.getOtherExpenses());
            values.put(KEY_ADVANCE, expense.getAdvanced());
            values.put(KEY_TOTAL, expense.getTotal());
            values.put(KEY_REMARK, expense.getRemark());
            values.put(KEY_TIMESTAMP, expense.getTimeStamp());
            /*values.put(KEY_CONVEYANCE_BUS_POE_IMAGE, String.valueOf(expense.getConveyance_poe_imageBUS()));
            values.put(KEY_CONVEYANCE_AUTO_POE_IMAGE, String.valueOf(expense.getConveyance_poe_imageAUTO()));
            values.put(KEY_TRAVELLING_POE_IMAGE, String.valueOf(expense.getTravelling_poe_image()));
            values.put(KEY_PETROL_POE_IMAGE,String.valueOf(expense.getPetrol_Poe_image()));
            values.put(KEY_FOOD_POE_IMAGE,String.valueOf(expense.getFood_poe_image()));
            values.put(KEY_LB_POE_IMAGE,String.valueOf(expense.getLb_poe_image()));
            values.put(KEY_MISC_POE_IMAGE,String.valueOf(expense.getMisc_poe_image()));
            values.put(KEY_MOBILE_POE_IMAGE,String.valueOf(expense.getMobile_poe_image()));
            values.put(KEY_OTHER_POE_IMAGE,String.valueOf(expense.getOther_poe_img()));*/
            db.insert(TABLE_DAILY_EXPENSES, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    private ProductQuery convertToQueryPOJO(Cursor cursor) {
        ProductQuery productQuery = new ProductQuery();
        productQuery.setQueryId(cursor.getString(cursor.getColumnIndex(KEY_QUERY_ID)));
        productQuery.setCustomerName(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_NAME)));
        productQuery.setCustomerEmail(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_EMAIL)));
        productQuery.setCustomerPhone(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_PHONE)));
        productQuery.setCustomerId(cursor.getInt(cursor.getColumnIndex(KEY_CUSTOMER_ID)));
        productQuery.setQueryDetails(cursor.getString(cursor.getColumnIndex(KEY_QUERY_DETAILS)));
        productQuery.setProductApplication(cursor.getString(cursor.getColumnIndex(KEY_PRODUCT_APPLICATION)));
        productQuery.setRequirement(cursor.getString(cursor.getColumnIndex(KEY_REQUIREMENT)));
        productQuery.setPresentSupplier(cursor.getString(cursor.getColumnIndex(KEY_PRESENT_SUPPLIER)));
        productQuery.setImageUrl(cursor.getString(cursor.getColumnIndex(KEY_IMAGES_UPLOADED)));
        productQuery.setSampleCollected(cursor.getInt(cursor.getColumnIndex(KEY_SAMPLE_COLLECTED)));
        productQuery.setRecommendedAction(cursor.getString(cursor.getColumnIndex(KEY_RECOMMENDED_ACTION)));
        productQuery.setPriority(cursor.getString(cursor.getColumnIndex(KEY_QUERY_PRIORITY)));
        productQuery.setRemarks(cursor.getString(cursor.getColumnIndex(KEY_QUERY_REMARK)));
        productQuery.setQueryStatus(cursor.getInt(cursor.getColumnIndex(KEY_QUERY_STATUS)));
        productQuery.setActionTaken(cursor.getString(cursor.getColumnIndex(KEY_QUERY_ACTION_TAKEN)));
        productQuery.setAttachment(cursor.getString(cursor.getColumnIndex(KEY_QUERY_ATTACHMENT)));
        try {
            iso8601Format = new SimpleDateFormat("yyyy-MM-dd");
            productQuery.setDateCreated(iso8601Format.parse(cursor.getString(cursor.getColumnIndex(KEY_QUERY_DATE))));
            productQuery.setDateUpdated(iso8601Format.parse(cursor.getString(cursor.getColumnIndex(KEY_QUERY_UPDATE_DATE))));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return productQuery;
    }

    /**
     * DB method to insert order entry products
     *
     * @param products
     */
    public void insertorderentryProducts(ArrayList<OrderBookingEntity> products) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values;
        for (int i = 0; i < products.size(); i++) {
            try {
                values = new ContentValues();
                values.put(KEY_ORDER_PRODUCT_TYPE, products.get(i).getProducttype());
                values.put(KEY_ORDER_PRODUCT_NAME, products.get(i).getProductname());
                values.put(KEY_ORDER_RATE, products.get(i).getRate());
                values.put(KEY_ORDER_QUANTITY, products.get(i).getQuantity());
                values.put(KEY_ORDER_DESCRIPTION, products.get(i).getDescription());
                values.put(KEY_ORDER_PACKET_SIZE, products.get(i).getPacketsize());
                values.put(KEY_ORDER_CONTAINER, products.get(i).getContainer());
                db.insert(TABLE_ORDER_ENRTY_PRODUCTS, null, values);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        db.close();
    }

    /**
     * insert master products onto DB
     *
     * @param products
     */
    public void insertMasterProducts(ArrayList<Products> products) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values;
        for (int i = 0; i < products.size(); i++) {
            try {
                values = new ContentValues();
                values.put(KEY_PRODUCT_MASTER_ID, products.get(i).getMasterProductId());
                values.put(KEY_PRODUCT_MASTER_NAME, products.get(i).getMasterProductName());
                values.put(KEY_PRODUCT_MASTER_DATE, products.get(i).getMasterProductDate());
                values.put(KEY_PRODUCT_STATUS, products.get(i).getStatus());
                db.insert(TABLE_PRODUCT_MASTER, null, values);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        db.close();
    }

    public ArrayList<Notifications> getAllNotification() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Notifications> notifications = new ArrayList<>();
        Notifications notifications1;
        String query = "SELECT * FROM " + TABLE_NOTIFICATION;
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            notifications1 = new Notifications();
            notifications1.setId(cursor.getString(cursor.getColumnIndex(KEY_ID)));
            notifications1.setTitle(cursor.getString(cursor.getColumnIndex(KEY_TITLE)));
            notifications1.setMessage(cursor.getString(cursor.getColumnIndex(KEY_MESSAGE)));
            notifications1.setImagUrl(cursor.getString(cursor.getColumnIndex(KEY_IMAGE_URL)));
            notifications1.setPayload(cursor.getString(cursor.getColumnIndex(KEY_PAYLOAD)));
            notifications1.setTimestamp(cursor.getString(cursor.getColumnIndex(KEY_NOTIFICATION_TIMESTAMP)));
            notifications1.setRead(cursor.getString(cursor.getColumnIndex(KEY_IS_READ)));
            notifications1.setActivity(cursor.getString(cursor.getColumnIndex(KEY_ACTIVITY)));
            notifications.add(notifications1);
        }
        cursor.close();
        db.close();
        Collections.reverse(notifications);
        return notifications;
    }

    /**
     * get products by its Type
     *
     * @param productType
     * @return
     */
    public Cursor getProductsByType(String productType) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + KEY_PRODUCT_TYPE + " like " + "'" + productType.trim() + "'";
        //Log.e("select string",""+query);
        Cursor cursor = db.rawQuery(query, null);
        cursor.moveToFirst();
        return cursor;
    }


    /* public ArrayList<Products> getLastSyncDatAndTime(*//*String lastSync*//*){
        ArrayList<Products> productsArrayList = new ArrayList<>();
        SQLiteDatabase database = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_PRODUCTS; *//*+ " WHERE " + KEY_LAST_SYNC_DATE_TIME + " = '" + lastSync;*//*
        Cursor cursor = database.rawQuery(query,null);
        try {
            if (cursor != null){
                cursor.moveToFirst();
                for (int i = 0;i<cursor.getCount();i++){
                    Products products = new Products();
                    products.setLastUpdatedDatetime(String.valueOf(cursor.getString(cursor.getColumnIndex(KEY_LAST_SYNC_DATE_TIME))));
                    productsArrayList.add(products);
                    cursor.moveToNext();
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            if (database != null) {
                database.close();
                cursor.close();
            }
        }
        return productsArrayList;
    }*/

    public Cursor getClientsNameByType(String clientname) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_ORDER_ENTRY + " WHERE " + KEY_CLIENT_NAME + " like " + "'" + clientname.trim() + "'";
        Cursor cursor = db.rawQuery(query, null);
        cursor.moveToFirst();
        return cursor;
    }

    /**
     * return orderbooking products
     *
     * @return
     */
    public Cursor getorderbookingproducts() {
        SQLiteDatabase db = this.getReadableDatabase();
        //  String query = "SELECT * FROM " + TABLE_ORDER_ENRTY_PRODUCTS ;
        //   Cursor cursor = db.rawQuery(query, null);
        Cursor cursor = db.query(TABLE_ORDER_ENRTY_PRODUCTS, null, null, null, null, null, null);
        cursor.moveToFirst();
        return cursor;
    }

    /**
     * fetching default subject and body for composing mail
     *
     * @param productType
     * @return
     */
    public Products getDefaultSubjectAndBody(String productType) {
        SQLiteDatabase db = this.getReadableDatabase();
        Products products = new Products();
        String query = "SELECT default_email_subject,default_email_body FROM " + TABLE_PRODUCTS + " WHERE " + KEY_PRODUCT_TYPE + " like " + "'" + productType.trim() + "'";
        Cursor cursor = db.rawQuery(query, null);
        cursor.moveToFirst();
        products.setDefaultEmailSubject(cursor.getString(cursor.getColumnIndex("default_email_subject")));
        products.setDefaultEmailBody(cursor.getString(cursor.getColumnIndex("default_email_body")));
        return products;
    }

    /**
     * @param type
     * @return get products by its type active or inactive
     */
    public ArrayList<String> getProductsMaster(String type) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<String> products = new ArrayList<>();
        String query;
        if (type.equals("readonly"))
            query = "SELECT product_name FROM " + TABLE_PRODUCT_MASTER;
        else
            query = "SELECT product_name FROM " + TABLE_PRODUCT_MASTER + " WHERE status='Active'";
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            products.add(cursor.getString(cursor.getColumnIndex(KEY_PRODUCT_MASTER_NAME)));
        }
        cursor.close();
        return products;
    }

    /**
     * truncate database table
     */
    public void deleteProductsDatabase() {
        SQLiteDatabase database = this.getWritableDatabase();
        database.delete(TABLE_PRODUCTS, null, null);
        database.delete(TABLE_PRODUCT_MASTER, null, null);
        database.close();
    }

    /**
     * DB method to insert complaint
     *
     * @param complaintHashMap
     */
    public void insertComplaintToLocalDB(HashMap<String, Object> complaintHashMap) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues complaint = new ContentValues();
        iso8601Format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            complaint.put(KEY_COMPLAINT_ID, (String) complaintHashMap.get("complaint_id"));
            complaint.put(KEY_COMPLAINT_DETAILS, (String) complaintHashMap.get("complaint_details"));
            complaint.put(KEY_RECOMMENDED_ACTION, (String) complaintHashMap.get("recommended_action"));
            complaint.put(KEY_CUSTOMER_NAME, (String) complaintHashMap.get("customer_name"));
            complaint.put(KEY_PRODUCT_NAME, (String) complaintHashMap.get("product_name"));
            complaint.put(KEY_BATCH_NUMBER, (String) complaintHashMap.get("product_batch_no"));
            complaint.put(KEY_NATURE_OF_COMPLAINT, (String) complaintHashMap.get("complaint_nature"));
            complaint.put(KEY_IMAGES_UPLOADED, (String) complaintHashMap.get("image_url"));
            complaint.put(KEY_SAMPLE_COLLECTED, (Integer) complaintHashMap.get("sample_collected"));
            complaint.put(KEY_COMPLAINT_PRIORITY, (String) complaintHashMap.get("priority"));
            complaint.put(KEY_COMPLAINT_REMARKS, (String) complaintHashMap.get("remarks"));
            complaint.put(KEY_BATCH_DATE, (String) complaintHashMap.get("product_batch_date"));
            complaint.put(KEY_CUSTOMER_ID, complaintHashMap.get("customer_id") != "null" ? Integer.parseInt((String) complaintHashMap.get("customer_id")) : 0);
            complaint.put(KEY_COMPLAINT_DATE, (String) complaintHashMap.get("date_created"));
            complaint.put(KEY_COMPLAINT_UPDATE_DATE, (String) complaintHashMap.get("date_updated"));
            complaint.put(KEY_COMPLAINT_STATUS, Integer.parseInt((String) complaintHashMap.get("status")));
            complaint.put(KEY_COMPLAINT_ACTION_TAKEN, (String) complaintHashMap.get("action_taken"));
            complaint.put(KEY_COMPLAINT_ATTACHMENT, (String) complaintHashMap.get("attachment"));
            db.insert(TABLE_COMPLAINTS, null, complaint);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    /**
     * @param complaintId
     * @return complaint as per requested complaint id
     */
    public Complaint getParticularComplaint(String complaintId) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Complaint> complaintList = new ArrayList<>();
        try {
            String query = "SELECT * FROM " + TABLE_COMPLAINTS + " where " + KEY_COMPLAINT_ID + " = '" + complaintId + "'";
            Cursor cursor = db.rawQuery(query, null);
            iso8601Format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            while (cursor.moveToNext()) {
                return convertToComplaintPOJO(cursor);
            }
            cursor.close();
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return null;
    }

    public void deleteDatabase() {
        SQLiteDatabase database = this.getWritableDatabase();
        database.delete(TABLE_PRODUCTS, null, null);
        database.delete(TABLE_PRODUCT_MASTER, null, null);
        database.delete(TABLE_PRODUCT_ATTRIBUTES, null, null);
        database.delete(TABLE_OUTDOOR_ENTRY, null, null);
        database.delete(TABLE_ORDER_ENTRY, null, null);
        database.delete(TABLE_COMPLAINTS, null, null);
        database.delete(TABLE_DAILY_EXPENSES, null, null);
        database.delete(TABLE_PRODUCT_QUERY, null, null);
        database.close();
    }

    /**
     * truncate outbox
     */
    public void deleteOutbox() {
        SQLiteDatabase database = this.getWritableDatabase();
        database.delete(TABLE_OUTBOX, null, null);
        database.close();
    }

    /**
     * method to delete all complaints
     */
    public void deleteAllComplaints() {
        SQLiteDatabase database = this.getWritableDatabase();
        database.delete(TABLE_COMPLAINTS, null, null);
        database.close();
    }

    //NGS Introducted this method
    public void deleteAllQueries() {
        SQLiteDatabase database = this.getWritableDatabase();
        database.delete(TABLE_PRODUCT_QUERY, null, null);
        database.close();
    }

    public void deleteOrderbookingproduct(String productname) {
        SQLiteDatabase database = this.getWritableDatabase();
        database.delete(TABLE_ORDER_ENRTY_PRODUCTS, KEY_ORDER_PRODUCT_NAME + "=?", new String[]{productname});
        database.close();
    }

    public void deleteorderbookingproducts() {
        SQLiteDatabase database = this.getWritableDatabase();
        database.delete(TABLE_ORDER_ENRTY_PRODUCTS, null, null);
        database.close();
    }

    /**
     * insert outdoor entry to DB
     *
     * @param entry
     */
    public void insertOutdoorEntry(OutdoorEntry entry) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
     
        try {
            values.put(KEY_ENTRY_ID, entry.getEntryId());
            values.put(KEY_COMPANY_NAME, entry.getCustomerCompanyName());
            values.put(KEY_LOCATION, entry.getLocation());
            values.put(KEY_CONTACT_PERSON, entry.getContactPerson());
            values.put(KEY_CP_EMAIL, entry.getEmailId());
            values.put(KEY_DESIGNATION, entry.getDesignation());
            values.put(KEY_CP_NUMBER, entry.getContactNumber());
            values.put(KEY_PRODUCT, entry.getProduct());
            values.put(KEY_E_VOLUME, entry.getVolume());
            values.put(KEY_P_VOLUME, entry.getPotentialVolume());
            values.put(KEY_MOM, entry.getMom());
            values.put(KEY_CATEGORY, entry.getQuantityCategory());
            values.put(KEY_TYPE, entry.getTypeOfBusiness());
            values.put(KEY_DATE, entry.getDate());
            values.put(KEY_ENTRY_STATUS, entry.getEntryStatus());
            values.put(KEY_PAYMENT_CATEGORY, entry.getPaymentCategory());
            values.put(KEY_FILE_PATH, entry.getFilePath());
            db.insert(TABLE_OUTDOOR_ENTRY, null, values);
            //sagar
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    public void insertBoxCapacityIntoDB() {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        try {
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void insertQuotationAttributes(ProductAttributes attributes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        try {
            values.put(KEY_REF_ID, attributes.getReferenceNumber());
            values.put(KEY_PA_DATE, attributes.getDate());
            values.put(KEY_TO_NAME, attributes.getToName());
            values.put(KEY_FILE_PATH, attributes.getFilePath());
            db.insert(TABLE_PRODUCT_ATTRIBUTES, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    public void insertBitmap(Bitmap bm) {
        // Convert the image into byte array
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bm.compress(Bitmap.CompressFormat.PNG, 100, out);
        byte[] buffer = out.toByteArray();
        // Open the database for writing
        SQLiteDatabase db = this.getWritableDatabase();
        // Start the transaction.
        db.beginTransaction();
        ContentValues values;
        try {
            values = new ContentValues();
            values.put("img", buffer);
//            values.put("description", "Image description");
            // Insert Row
            long i = db.insert(TABLE_COMPANY_DOCUMENT, null, values);
            Log.i("Insert", i + "");
            // Insert into database successfully.
            db.setTransactionSuccessful();
        } catch (SQLiteException e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
            // End the transaction.
            db.close();
            // Close database
        }
    }

    public Bitmap getBitmap(/*int id*/) {
        Bitmap bitmap = null;
        // Open the database for reading
        SQLiteDatabase db = this.getReadableDatabase();
        // Start the transaction.
        db.beginTransaction();
        try {
            String selectQuery = "SELECT * FROM " + TABLE_COMPANY_DOCUMENT/*+" WHERE id = " + id*/;
            Cursor cursor = db.rawQuery(selectQuery, null);
            if (cursor.getCount() > 0) {
                while (cursor.moveToNext()) {
                    // Convert blob data to byte array
                    byte[] blob = cursor.getBlob(cursor.getColumnIndex("img"));
                    // Convert the byte array to Bitmap
                    bitmap = BitmapFactory.decodeByteArray(blob, 0, blob.length);
                }
            }
            db.setTransactionSuccessful();
        } catch (SQLiteException e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
            // End the transaction.
            db.close();
            // Close database
        }
        return bitmap;
    }

    /**
     * @return get all outdoor entries from DB
     */
    public ArrayList<String> getAllOutdoorEntriesDates() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<String> outdoorEntryArrayList = new ArrayList<>();
        OutdoorEntry entry;
        String query = "SELECT * FROM " + TABLE_OUTDOOR_ENTRY;//+" ORDER BY " +KEY_ENTRY_ID +" DESC";
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            if (!outdoorEntryArrayList.contains(cursor.getString(cursor.getColumnIndex(KEY_DATE)))) {
                outdoorEntryArrayList.add(cursor.getString(cursor.getColumnIndex(KEY_DATE)));
            }
        }
        cursor.close();
        db.close();
        Collections.reverse(outdoorEntryArrayList);
        return outdoorEntryArrayList;
    }

    public boolean checkIfEmpty() {
        SQLiteDatabase database = this.getWritableDatabase();
        String count = "SELECT count(*) FROM " + TABLE_OUTDOOR_ENTRY;
        Cursor mcursor = database.rawQuery(count, null);
        mcursor.moveToFirst();
        int icount = mcursor.getInt(0);
        if (icount > 0) {
            Log.e("table", "table not empty");
            return false;
        } else {
            Log.e("table", "table empty");
            return true;
        }
    }

    public ArrayList<Date> getAllOutdoorEntriesDatesOnly() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Date> outdoorEntryArrayList = new ArrayList<>();
        OutdoorEntry entry;
        String query = "SELECT * FROM " + TABLE_OUTDOOR_ENTRY;//+" ORDER BY " +KEY_ENTRY_ID +" DESC";
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            try {
                if (!outdoorEntryArrayList.contains(cursor.getString(cursor.getColumnIndex(KEY_DATE)))) {
                    Date date = stringToDate(cursor.getString(cursor.getColumnIndex(KEY_DATE)));
                    outdoorEntryArrayList.add(date);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        cursor.close();
        db.close();
        Collections.reverse(outdoorEntryArrayList);
        return outdoorEntryArrayList;
    }

    private Date stringToDate(String date) {
        String year = date.substring(0, 4);
        String month = date.substring(5, 7);
        Integer temp = Integer.valueOf(month);
        temp = temp - 1;
        month = temp.toString();
        String day = date.substring(8);
        //Log.e("Year", (year + " " + month + " " + day));
        Date date1 = new Date();
        date1.setYear(Integer.valueOf(year));
        date1.setMonth(Integer.valueOf(month));
        date1.setDate(Integer.valueOf(day));
        //Log.e("Year",date1.toString());
        return date1;
    }
    /*public void insertCompanyDocument(DigitalLocker digitalLocker){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        try {
            values.put(KEY_COMPANY_FILES, digitalLocker.getImgUrl());
            db.insert(TABLE_COMPANY_DOCUMENT, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }
*/
   /* public ArrayList<DigitalLocker> getAllDocuments(){
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<DigitalLocker> digitalLockerArrayList = new ArrayList<>();
        DigitalLocker locker;

        String query = "SELECT * FROM " + TABLE_COMPANY_DOCUMENT;
        Cursor cursor = db.rawQuery(query, null);

        while (cursor.moveToNext()) {
            locker = new DigitalLocker();
            locker.setImgUrl(cursor.getString(cursor.getColumnIndex(KEY_COMPANY_FILES)));
            digitalLockerArrayList.add(locker);
        }
        cursor.close();
        db.close();
        return digitalLockerArrayList;
    }
*/

    /**
     * get all products attributes
     *
     * @return
     */
    public ArrayList<ProductAttributes> getAllProductAttributes() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<ProductAttributes> attributesArrayList = new ArrayList<>();
        ProductAttributes attributes;
        String query = "SELECT * FROM " + TABLE_PRODUCT_ATTRIBUTES;
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            attributes = new ProductAttributes();
            attributes.setReferenceNumber(cursor.getString(cursor.getColumnIndex(KEY_REF_ID)));
            attributes.setDate(cursor.getString(cursor.getColumnIndex(KEY_PA_DATE)));
            attributes.setToName(cursor.getString(cursor.getColumnIndex(KEY_TO_NAME)));
            attributes.setFilePath(cursor.getString(cursor.getColumnIndex(KEY_FILE_PATH)));
            attributesArrayList.add(attributes);
        }
        cursor.close();
        db.close();
        return attributesArrayList;
    }

    /**
     * @return get all outdoor entries from DB
     */
    public ArrayList<OutdoorEntry> getAllOutdoorEntries() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<OutdoorEntry> outdoorEntryArrayList = new ArrayList<>();
        OutdoorEntry entry;
        String query = "SELECT * FROM " + TABLE_OUTDOOR_ENTRY;//+" ORDER BY " +KEY_ENTRY_ID +" DESC";
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            entry = new OutdoorEntry();
            entry.setEntryId(cursor.getString(cursor.getColumnIndex(KEY_ENTRY_ID)));
            entry.setCustomerCompanyName(cursor.getString(cursor.getColumnIndex(KEY_COMPANY_NAME)));
            entry.setLocation(cursor.getString(cursor.getColumnIndex(KEY_LOCATION)));
            entry.setDate(cursor.getString(cursor.getColumnIndex(KEY_DATE)));
            entry.setContactPerson(cursor.getString(cursor.getColumnIndex(KEY_CONTACT_PERSON)));
            entry.setContactNumber(cursor.getString(cursor.getColumnIndex(KEY_CP_NUMBER)));
            entry.setEmailId(cursor.getString(cursor.getColumnIndex(KEY_CP_EMAIL)));
            entry.setDesignation(cursor.getString(cursor.getColumnIndex(KEY_DESIGNATION)));
            entry.setVolume(cursor.getString(cursor.getColumnIndex(KEY_E_VOLUME)));
            entry.setPotentialVolume(cursor.getString(cursor.getColumnIndex(KEY_P_VOLUME)));
            entry.setProduct(cursor.getString(cursor.getColumnIndex(KEY_PRODUCT)));
            entry.setMom(cursor.getString(cursor.getColumnIndex(KEY_MOM)));
            entry.setQuantityCategory(cursor.getString(cursor.getColumnIndex(KEY_CATEGORY)));
            entry.setTypeOfBusiness(cursor.getString(cursor.getColumnIndex(KEY_TYPE)));
            entry.setEntryStatus(cursor.getString(cursor.getColumnIndex(KEY_ENTRY_STATUS)));
            entry.setPaymentCategory(cursor.getString(cursor.getColumnIndex(KEY_PAYMENT_CATEGORY)));
//            entry.setLastUpdatedDatetime(cursor.getString(cursor.getColumnIndex(KEY_LAST_SYNC_DATE_TIME)));
            //sagar
            entry.setFilePath(cursor.getString(cursor.getColumnIndex(KEY_FILE_PATH)));
            outdoorEntryArrayList.add(entry);
        }
        cursor.close();
        db.close();
        Collections.reverse(outdoorEntryArrayList);
        return outdoorEntryArrayList;
    }

    public void insertNotifications(Notifications notifications) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        try {
            contentValues.put(KEY_ID, notifications.getId());
            contentValues.put(KEY_TITLE, notifications.getTitle());
            contentValues.put(KEY_MESSAGE, notifications.getMessage());
            contentValues.put(KEY_PAYLOAD, notifications.getPayload());
            contentValues.put(KEY_IMAGE_URL, notifications.getImagUrl());
            contentValues.put(KEY_ACTIVITY, notifications.getActivity());
            contentValues.put(KEY_IS_READ, "UnRead");
            contentValues.put(KEY_NOTIFICATION_TIMESTAMP, notifications.getTimestamp());
            db.insert(TABLE_NOTIFICATION, null, contentValues);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * add emails arraylist to DB
     *
     * @param emails
     */
    public void addEmails(ArrayList<String> emails) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values;
        try {
            for (String email : emails) {
                values = new ContentValues();
                values.put(KEY_EMAIL, email);
                db.insert(TABLE_EMAILS, null, values);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    /**
     * get List of all mails
     *
     * @return
     */
    public ArrayList<String> getEmails() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<String> emails = new ArrayList<>();
        String query = "SELECT DISTINCT " + KEY_EMAIL + " FROM " + TABLE_EMAILS;
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            emails.add(cursor.getString(0));
        }
        cursor.close();
        db.close();
        return emails;
    }

    /**
     * add email with body and all params to DB
     *
     * @param email
     */
    public void addEmail(Email email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        try {
            values.put(KEY_BODY, email.getBody());
            values.put(KEY_SUBJECT, email.getSubject());
            values.put(KEY_TO, email.getTo());
            values.put(KEY_CC, email.getCc());
            values.put(KEY_ATTACHMENT_PATH, email.getAttachmentPath());
            values.put(KEY_FILE_NAME, email.getFileName());
            values.put(KEY_QUOTATION_ID, email.getQuotationId());
            db.insert(TABLE_OUTBOX, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    /**
     * @return List of all mails
     */
    public ArrayList<Email> getAllEmails() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Email> emails = new ArrayList<>();
        Email email;
        try {
            Cursor cursor = db.query(TABLE_OUTBOX, null, null, null, null, null, null);
            while (cursor.moveToNext()) {
                email = new Email();
                email.setBody(cursor.getString(cursor.getColumnIndex(KEY_BODY)));
                email.setSubject(cursor.getString(cursor.getColumnIndex(KEY_SUBJECT)));
                email.setTo(cursor.getString(cursor.getColumnIndex(KEY_TO)));
                email.setCc(cursor.getString(cursor.getColumnIndex(KEY_CC)));
                email.setAttachmentPath(cursor.getString(cursor.getColumnIndex(KEY_ATTACHMENT_PATH)));
                email.setFileName(cursor.getString(cursor.getColumnIndex(KEY_FILE_NAME)));
                email.setQuotationId(cursor.getString(cursor.getColumnIndex(KEY_QUOTATION_ID)));
                emails.add(email);
            }
            cursor.close();
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return emails;
    }

    /**
     * method for getting all complaints
     *
     * @return
     */
    public ArrayList<Complaint> getAllComplaints() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Complaint> complaintList = new ArrayList<>();
        try {
            String query = "SELECT * FROM " + TABLE_COMPLAINTS;
            Cursor cursor = db.rawQuery(query, null);
            iso8601Format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            while (cursor.moveToNext()) {
                complaintList.add(convertToComplaintPOJO(cursor));
            }
            cursor.close();
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Collections.reverse(complaintList);
        return complaintList;
    }

    private Complaint convertToComplaintPOJO(Cursor cursor) {
        Complaint complaint = new Complaint();
        complaint.setActionTaken(cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_ACTION_TAKEN)));
        complaint.setAttachment(cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_ATTACHMENT)));
        complaint.setComplaintId(cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_ID)));
        complaint.setComplaintDetails(cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_DETAILS)));
        complaint.setRecommendedAction(cursor.getString(cursor.getColumnIndex(KEY_RECOMMENDED_ACTION)));
//        complaint.setDbId(cursor.getInt(cursor.getColumnIndex("rowId")));
        complaint.setCustId(cursor.getInt(cursor.getColumnIndex(KEY_CUSTOMER_ID)));
        complaint.setCustName(cursor.getString(cursor.getColumnIndex(KEY_CUSTOMER_NAME)));
        complaint.setProductName(cursor.getString(cursor.getColumnIndex(KEY_PRODUCT_NAME)));
        complaint.setProductBatchNo(cursor.getString(cursor.getColumnIndex(KEY_BATCH_NUMBER)));
        complaint.setComplaintNature(cursor.getString(cursor.getColumnIndex(KEY_NATURE_OF_COMPLAINT)));
        complaint.setImageUrl(cursor.getString(cursor.getColumnIndex(KEY_IMAGES_UPLOADED)));
        complaint.setSampleCollected(cursor.getInt(cursor.getColumnIndex(KEY_SAMPLE_COLLECTED)));
        complaint.setPriority(cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_PRIORITY)));
        complaint.setRemarks(cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_REMARKS)));
        complaint.setComplaintStatus(cursor.getInt(cursor.getColumnIndex(KEY_COMPLAINT_STATUS)));
        try {
            iso8601Format = new SimpleDateFormat("yyyy-MM-dd");
            complaint.setDateCreated(iso8601Format.parse(cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_DATE))));
//            complaint.setDateUpdated(iso8601Format.parse(cursor.getString(cursor.getColumnIndex(KEY_COMPLAINT_UPDATE_DATE))));
//            complaint.setProductBatchDate(iso8601Format.parse(cursor.getString(cursor.getColumnIndex(KEY_BATCH_DATE))));
            complaint.setProductBatchDate(iso8601Format.parse(cursor.getString(cursor.getColumnIndex(KEY_BATCH_DATE))));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return complaint;
    }

    public Cursor selectFailOrderEntries() {
        SQLiteDatabase db = this.getReadableDatabase();
        try {
            Cursor cursor = db.query(TABLE_FAIL_ORDER_BOOKING, null, null, null, null, null, null);
            return cursor;
        } catch (Exception e) {
            return null;
        }
    }

    public void deleteFailOrderEntries(String filePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("delete from " + TABLE_FAIL_ORDER_BOOKING + " where " + KEY_FILE_PATH + " = '" + filePath + "';");
        db.close();
    }

    /**
     * @param filePath path of file
     * @param userId   user id
     * @param name     name of user
     * @param product  product name
     */
    public void insertFailOutDoorEntries(String filePath, String userId, String name, String product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        try {
            values.put(KEY_TO_NAME, name);
            values.put(KEY_FILE_PATH, filePath);
            values.put(KEY_PRODUCT, product);
            db.insert(TABLE_FAIL_ORDER_BOOKING, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    /**
     * insert product query to DB
     *
     * @param queryHashMap
     */
    public void insertQueryToLocalDB(HashMap<String, Object> queryHashMap) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues complaint = new ContentValues();
        iso8601Format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            complaint.put(KEY_QUERY_ID, (String) queryHashMap.get("query_id"));
            complaint.put(KEY_CUSTOMER_NAME, (String) queryHashMap.get("customer_name"));
            complaint.put(KEY_CUSTOMER_EMAIL, (String) queryHashMap.get("customer_email"));
            complaint.put(KEY_CUSTOMER_PHONE, (String) queryHashMap.get("customer_number"));
            complaint.put(KEY_CUSTOMER_ID, queryHashMap.get("customer_id") != "null" ?
                    Integer.parseInt((String) queryHashMap.get("customer_id")) : 0);
            complaint.put(KEY_QUERY_DETAILS, (String) queryHashMap.get("query_details"));
            complaint.put(KEY_QUERY_DATE, (String) queryHashMap.get("entry_date"));
            complaint.put(KEY_PRODUCT_APPLICATION, (String) queryHashMap.get("product_application"));
            complaint.put(KEY_IMAGES_UPLOADED, queryHashMap.get("image_url") != null ? (String) queryHashMap.get("image_url") : "");
            complaint.put(KEY_SAMPLE_COLLECTED, (Integer) queryHashMap.get("sample_collected"));
            complaint.put(KEY_REQUIREMENT, (String) queryHashMap.get("requirement"));
            complaint.put(KEY_PRESENT_SUPPLIER, (String) queryHashMap.get("present_supplier_name"));
            complaint.put(KEY_QUERY_REMARK, (String) queryHashMap.get("remarks"));
            complaint.put(KEY_RECOMMENDED_ACTION, (String) queryHashMap.get("recommended_action"));
            complaint.put(KEY_QUERY_PRIORITY, (String) queryHashMap.get("priority"));
            complaint.put(KEY_QUERY_STATUS, Integer.parseInt((String) queryHashMap.get("status")));
            complaint.put(KEY_QUERY_ACTION_TAKEN, (String) queryHashMap.get("action_taken"));
            complaint.put(KEY_QUERY_UPDATE_DATE, (String) queryHashMap.get("date_updated"));
            complaint.put(KEY_QUERY_ATTACHMENT, (String) queryHashMap.get("attachment"));
            db.insert(TABLE_PRODUCT_QUERY, null, complaint);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    /**
     * Database method to add offline location
     *
     * @param location
     */
    public void insertOfflineLocation(location location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values;
        try {
            values = new ContentValues();
            values.put(KEY_OFFLINE_LATITUDE, location.getLatitude().toString().trim());
            values.put(KEY_OFFLINE_LONGITUDE, location.getLongitude().toString().trim());
            values.put(KEY_OFFLINE_DATETIME, getDateTime());
            db.insert(OFFLINE_LOCATION_CACHE_TABLE, null, values);
            Log.e("Helper", "DB insert");
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    private String getDateTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        Date date = new Date();
        return dateFormat.format(date);
    }

    /**
     * get offline location and save into Local DB
     *
     * @return
     */
    public ArrayList<location> getAllOfflineLocations() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<location> locations = new ArrayList<>();
        location location;
        try {
            Cursor cursor = db.query(OFFLINE_LOCATION_CACHE_TABLE, null, null, null, null, null, null);
            while (cursor.moveToNext()) {
                location = new location();
                location.setId(cursor.getString(cursor.getColumnIndex(KEY_OFFLINE_LOCATION_ID)));
                location.setLatitude(Double.parseDouble(cursor.getString(cursor.getColumnIndex(KEY_OFFLINE_LATITUDE))));
                location.setLongitude(Double.parseDouble(cursor.getString(cursor.getColumnIndex(KEY_OFFLINE_LONGITUDE))));
                location.setDatetime(cursor.getString(cursor.getColumnIndex(KEY_OFFLINE_DATETIME)));
                locations.add(location);
                Log.e("Helper", String.valueOf(cursor.getString(cursor.getColumnIndex(KEY_OFFLINE_DATETIME))));
            }
            cursor.close();
            db.execSQL("delete from " + OFFLINE_LOCATION_CACHE_TABLE);
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return locations;
    }

    /**
     * @return get Recent Order
     */
    public ArrayList<ProductAttributes> getRecentOrders() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<ProductAttributes> attributesArrayList = new ArrayList<>();
        ProductAttributes attributes;
        String query = "SELECT * FROM " + TABLE_PRODUCT_ATTRIBUTES /*+ " ORDER BY " + KEY_PA_DATE + " DESC " + " LIMIT 1"*/;
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            attributes = new ProductAttributes();
            attributes.setReferenceNumber(cursor.getString(cursor.getColumnIndex(KEY_REF_ID)));
            attributes.setDate(cursor.getString(cursor.getColumnIndex(KEY_PA_DATE)));
            attributes.setToName(cursor.getString(cursor.getColumnIndex(KEY_TO_NAME)));
            attributes.setFilePath(cursor.getString(cursor.getColumnIndex(KEY_FILE_PATH)));
            attributesArrayList.add(attributes);
        }
        cursor.close();
        db.close();
        Collections.reverse(attributesArrayList);
        return attributesArrayList;
    }

    /**
     * get recent expense
     *
     * @return
     */
    public ArrayList<DailyExpense> getRecentExpense() {
        SQLiteDatabase sqLiteDatabase = this.getReadableDatabase();
        ArrayList<DailyExpense> dailyExpenseArrayList = new ArrayList<>();
        DailyExpense dailyExpense;
        String query = "SELECT * FROM " + TABLE_DAILY_EXPENSES /*+ " ORDER BY " + KEY_EXPENSES_DATE +  " DESC " + " LIMIT 1"*/;
        Cursor cursor = sqLiteDatabase.rawQuery(query, null);
        while (cursor.moveToNext()) {
            dailyExpense = new DailyExpense();
            dailyExpense.setSerailNumber(cursor.getString(cursor.getColumnIndex(KEY_SERIAL_NUMBER)));
            dailyExpense.setUserId(cursor.getString(cursor.getColumnIndex(KEY_USER_ID)));
            dailyExpense.setUserName(cursor.getString(cursor.getColumnIndex(KEY_USER_NAME)));
            dailyExpense.setVisitedLocation(cursor.getString(cursor.getColumnIndex(KEY_VISITED_LOCATION)));
            dailyExpense.setDate(cursor.getString(cursor.getColumnIndex(KEY_EXPENSES_DATE)));
            dailyExpense.setConveyanceAmount(cursor.getString(cursor.getColumnIndex(KEY_CONVEYANCE_AMOUNT)));
            dailyExpense.setConveyanceAmount2(cursor.getString(cursor.getColumnIndex(KEY_CONVEYANCE_AMOUNT2)));
            dailyExpense.setConveyancePoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_CONVEYANCE_POE))));
            dailyExpense.setTravellingAmount(cursor.getString(cursor.getColumnIndex(KEY_TRAVELLING_AMOUNT)));
            dailyExpense.setTravellingPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_TRAVELLING_POE))));
            dailyExpense.setPetrolAmount(cursor.getString(cursor.getColumnIndex(KEY_PETROL_AMOUNT)));
            dailyExpense.setPetrolPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_PETROL_POE))));
            dailyExpense.setLbAmount(cursor.getString(cursor.getColumnIndex(KEY_LB_AMOUNT)));
            dailyExpense.setLbPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_LB_POE))));
            dailyExpense.setMobileAmount(cursor.getString(cursor.getColumnIndex(KEY_MOBILE_AMOUNT)));
            dailyExpense.setMobilePoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_MOBILE_POE))));
            dailyExpense.setFoodAmount(cursor.getString(cursor.getColumnIndex(KEY_FOOD_AMOUNT)));
            dailyExpense.setFoodPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_FOOD_POE))));
            dailyExpense.setMiscAmount(cursor.getString(cursor.getColumnIndex(KEY_MISC_AMOUNT)));
            dailyExpense.setMiscPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_MISC_POE))));
            dailyExpense.setOtherAmount(cursor.getString(cursor.getColumnIndex(KEY_OTHER_AMOUNT)));
            dailyExpense.setOtherPoe(Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_OTHER_POE))));
            dailyExpense.setOtherExpenses(cursor.getString(cursor.getColumnIndex(KEY_OTHER_EXPENSES)));
            dailyExpense.setAdvanced(cursor.getString(cursor.getColumnIndex(KEY_ADVANCE)));
            dailyExpense.setTotal(cursor.getString(cursor.getColumnIndex(KEY_TOTAL)));
            dailyExpense.setRemark(cursor.getString(cursor.getColumnIndex(KEY_REMARK)));
            dailyExpense.setTimeStamp(cursor.getString(cursor.getColumnIndex(KEY_TIMESTAMP)));
            /*dailyExpense.setOther_poe_img(new File(cursor.getString(cursor.getColumnIndex(KEY_OTHER_POE_IMAGE))));
            dailyExpense.setMisc_poe_image(new File(cursor.getString(cursor.getColumnIndex(KEY_MISC_POE_IMAGE))));
            dailyExpense.setFood_poe_image(new File(cursor.getString(cursor.getColumnIndex(KEY_FOOD_POE_IMAGE))));
            dailyExpense.setMobile_poe_image(new File(cursor.getString(cursor.getColumnIndex(KEY_MOBILE_POE_IMAGE))));
            dailyExpense.setLb_poe_image(new File(cursor.getString(cursor.getColumnIndex(KEY_LB_POE_IMAGE))));
            dailyExpense.setTravelling_poe_image(new File(cursor.getString(cursor.getColumnIndex(KEY_TRAVELLING_POE_IMAGE))));
            dailyExpense.setConveyance_poe_imageAuto(new File(cursor.getString(cursor.getColumnIndex(KEY_CONVEYANCE_AUTO_POE_IMAGE))));
            dailyExpense.setConveyance_poe_imageBus(new File(cursor.getString(cursor.getColumnIndex(KEY_CONVEYANCE_BUS_POE_IMAGE))));*/
            dailyExpenseArrayList.add(dailyExpense);
        }
        cursor.close();
        sqLiteDatabase.close();
        Collections.reverse(dailyExpenseArrayList);
        return dailyExpenseArrayList;
    }

    /**
     * get recent outdoor entry
     *
     * @return
     */
    public ArrayList<OutdoorEntry> getRecentEntry() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<OutdoorEntry> outdoorEntryArrayList = new ArrayList<>();
        OutdoorEntry entry;
        String query = "SELECT * FROM " + TABLE_OUTDOOR_ENTRY /*+ " ORDER BY " + KEY_DATE + " DESC " + " LIMIT 1"*/;
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            entry = new OutdoorEntry();
            entry.setEntryId(cursor.getString(cursor.getColumnIndex(KEY_ENTRY_ID)));
            entry.setCustomerCompanyName(cursor.getString(cursor.getColumnIndex(KEY_COMPANY_NAME)));
            entry.setLocation(cursor.getString(cursor.getColumnIndex(KEY_LOCATION)));
            entry.setDate(cursor.getString(cursor.getColumnIndex(KEY_DATE)));
            entry.setContactPerson(cursor.getString(cursor.getColumnIndex(KEY_CONTACT_PERSON)));
            entry.setContactNumber(cursor.getString(cursor.getColumnIndex(KEY_CP_NUMBER)));
            entry.setEmailId(cursor.getString(cursor.getColumnIndex(KEY_CP_EMAIL)));
            entry.setDesignation(cursor.getString(cursor.getColumnIndex(KEY_DESIGNATION)));
            entry.setVolume(cursor.getString(cursor.getColumnIndex(KEY_E_VOLUME)));
            entry.setPotentialVolume(cursor.getString(cursor.getColumnIndex(KEY_P_VOLUME)));
            entry.setProduct(cursor.getString(cursor.getColumnIndex(KEY_PRODUCT)));
            entry.setMom(cursor.getString(cursor.getColumnIndex(KEY_MOM)));
            entry.setQuantityCategory(cursor.getString(cursor.getColumnIndex(KEY_CATEGORY)));
            entry.setTypeOfBusiness(cursor.getString(cursor.getColumnIndex(KEY_TYPE)));
            entry.setEntryStatus(cursor.getString(cursor.getColumnIndex(KEY_ENTRY_STATUS)));
            entry.setPaymentCategory(cursor.getString(cursor.getColumnIndex(KEY_PAYMENT_CATEGORY)));
//            entry.setLastUpdatedDatetime(cursor.getString(cursor.getColumnIndex(KEY_LAST_SYNC_DATE_TIME)));
            //sagar
            entry.setFilePath(cursor.getString(cursor.getColumnIndex(KEY_FILE_PATH)));
            outdoorEntryArrayList.add(entry);
        }
        cursor.close();
        db.close();
        Collections.reverse(outdoorEntryArrayList);
        return outdoorEntryArrayList;
    }

    /**
     * get recent complaint from local DB
     *
     * @return
     */
    public ArrayList<Complaint> getRecentComplaint() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Complaint> complaintList = new ArrayList<>();
        try {
            String query = "SELECT * FROM " + TABLE_COMPLAINTS /*+ " ORDER BY " + KEY_COMPLAINT_DATE + " DESC " + " LIMIT 1"*/;
            Cursor cursor = db.rawQuery(query, null);
            iso8601Format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            while (cursor.moveToNext()) {
                complaintList.add(convertToComplaintPOJO(cursor));
            }
            cursor.close();
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Collections.reverse(complaintList);
        return complaintList;
    }

    /**
     * get recent product query from local DB
     *
     * @return
     */
    public ArrayList<ProductQuery> getRecentQuery() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<ProductQuery> queryList = new ArrayList<>();
        try {
            String query = "SELECT * FROM " + TABLE_PRODUCT_QUERY /*+ " ORDER BY " + KEY_QUERY_DATE + " DESC " + " LIMIT 1"*/;
            Cursor cursor = db.rawQuery(query, null);
            iso8601Format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            while (cursor.moveToNext()) {
                queryList.add(convertToQueryPOJO(cursor));
            }
            cursor.close();
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Collections.reverse(queryList);
        return queryList;
    }

    /**
     * @return size of total entries
     */
    public int getSizeOfOutdoorEntry() {
        ArrayList<OutdoorEntry> outdoorEntries = getAllOutdoorEntries();
        return outdoorEntries.size();
    }

    /**
     * @return size of total complaints
     */
    public int getSizeOfComplaints() {
        ArrayList<Complaint> allComplaints = getAllComplaints();
        return allComplaints.size();
    }

    /**
     * @return size of total query
     */
    public int getSizeOfQuery() {
        ArrayList<ProductQuery> allComplaints = getAllQueries();
        return allComplaints.size();
    }

    public void clearOutDoorEntries() {
        SQLiteDatabase database = this.getWritableDatabase();
        database.delete(TABLE_OUTDOOR_ENTRY, null, null);
        database.close();
    }

    /**
     * @return size of total OrderBooking
     */
    public int getSizeOrderBooking() {
        ArrayList<ProductAttributes> bookingEntities = getAllProductAttributes();
        return bookingEntities.size();
    }

    /**
     * size of total DailyExpenses
     *
     * @return
     */
    public int getSizeOfDailyExpenses() {
        ArrayList<DailyExpense> dailyExpenses = getAllExpenses();
        return dailyExpenses.size();
    }

    /**
     * update notification is read or unread
     *
     * @param id
     * @param isRead
     */
    public void updateIsRead(String id, String isRead) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(KEY_IS_READ, isRead);
        try {
            String query = " UPDATE " + TABLE_NOTIFICATION +
                    " SET " + KEY_IS_READ + " = '"
                    + isRead + " 'WHERE " + KEY_ID + " ='" + id + "'";
            db.execSQL(query);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }
}

