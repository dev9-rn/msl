package com.scube.msl.activities;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.scube.msl.R;
import com.scube.msl.pojos.Module;

import java.util.ArrayList;

/** class Contains Required Information about Application Flow and Usage
 */
public class ExpandableFAQActivity extends Activity {
    public static final int INT_END = 4050;
    boolean isFirstViewClick = false;
    boolean isSecondViewClick = false;
    private ArrayList<Module> pProductArrayList;
    private ArrayList<Module.Questions> pSubItemArrayList;
    private ArrayList<Module.Questions> pSubItemArrayList2;
    private ArrayList<Module.Questions> pSubItemArrayList3;
    private ArrayList<Module.Questions> pSubItemArrayList4;
    private ArrayList<Module.Questions> pSubItemArrayList5;
    private ArrayList<Module.Questions> pSubItemArrayList6;
    private ArrayList<Module.Questions> pSubItemArrayList7;
    private LinearLayout mLinearListView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faq);
        mLinearListView = (LinearLayout) findViewById(R.id.linear_listview);
        ArrayList<Module.Questions.Answers> mItemListArray = new ArrayList<Module.Questions.Answers>();
        mItemListArray.add(new Module.Questions.Answers("A: " + " Download it directly from your Google Play store or iPhone App Store. Visit your app store & search for APL Sales App."));
        ArrayList<Module.Questions.Answers> mItemListArray11 = new ArrayList<Module.Questions.Answers>();
        mItemListArray11.add(new Module.Questions.Answers("A: " + " After downloading the App, sign in into the Sales App with your unique User/Login ID and Pre-registered Password."));
        ArrayList<Module.Questions.Answers> mItemListArray12 = new ArrayList<Module.Questions.Answers>();
        mItemListArray12.add(new Module.Questions.Answers("A: " + " Contact your System Administrator. They will assist you and provide your account details. "));
        ArrayList<Module.Questions.Answers> mItemListArray13 = new ArrayList<Module.Questions.Answers>();
        mItemListArray13.add(new Module.Questions.Answers("A: " + " No."));
        ArrayList<Module.Questions.Answers> mItemListArray14 = new ArrayList<Module.Questions.Answers>();
        mItemListArray14.add(new Module.Questions.Answers("A: " + " Contact your System Administrator.\n" +
                "They will reset your account and provide you with new Password.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray15 = new ArrayList<Module.Questions.Answers>();
        mItemListArray15.add(new Module.Questions.Answers("A: " + " The App works well offline also but the entries made will be saved in your Outbox.\n" +
                "The App needs to be connected to the Internet to function properly.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray16 = new ArrayList<Module.Questions.Answers>();
        mItemListArray16.add(new Module.Questions.Answers("A: " + " The App is Mobile based and supports all Android Phones (Android Version 4.2+ and above) and Apple iPhone (iOS Version 7+ and above)"));
        ArrayList<Module.Questions.Answers> mItemListArray17 = new ArrayList<Module.Questions.Answers>();
        mItemListArray17.add(new Module.Questions.Answers("A: " + " Sometimes due to internet connection deviation your entries does not get synchronized in the system.\n" +
                "For the same, you can go to Settings on your Main Menu and click on synchronize.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray18 = new ArrayList<Module.Questions.Answers>();
        mItemListArray18.add(new Module.Questions.Answers("A: " + " Immediately report to your administrator so that they can change the Password of your Account, blocking the use of the App from the lost phone and avoiding any inappropriate communication. "));
        ArrayList<Module.Questions.Answers> mItemListArray2 = new ArrayList<Module.Questions.Answers>();
        mItemListArray2.add(new Module.Questions.Answers("A: " + " Outdoor Entries is to report your daily work.\n" +
                "Also generates a copy in your mobile to review later.\n" +
                "Thus making follow up easier.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray21 = new ArrayList<Module.Questions.Answers>();
        mItemListArray21.add(new Module.Questions.Answers("A: " + " From the Main Menu list of your App.\n" +
                "Click on Outdoor Entries to go to inner page.\n" +
                "Click on the + (Plus sign) on the right hand side lower corner.\n" +
                "You will see a form to be filled for your Outdoor entries. Fill the form and Submit.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray22 = new ArrayList<Module.Questions.Answers>();
        mItemListArray22.add(new Module.Questions.Answers("A: " + " Visited location - Enter the location of " +
                "Visit  \n" +
                "\n" +
                "Date- Enter the date of the Visit \n" +
                "\n" +
                "List of Expenses - From the list tick mark " +
                "the appropriate \n" +
                "\n" +
                "Total - Enter the total Expenses incurred \n" +
                "\n" +
                "Remarks - Enter remarks if any \n"));
        ArrayList<Module.Questions.Answers> mItemListArray23 = new ArrayList<Module.Questions.Answers>();
        mItemListArray23.add(new Module.Questions.Answers("A: " + " You will find Outdoor Entries on the Main Menu list of your App.\n" +
                "Click on it; this will navigate you to the inner page of Outdoor Entries.\n" +
                "This inner page lists down your previous entries. You can click on any entry and view details of the same." + "\n" +
                "Also, from your administrator, you will get an auto generated mail as per below schedule:\n" +
                "\uF0A7\tWeekly Reporting – On every Monday (Previous Week Report)\n" +
                "\uF0A7\tMonthly Report – On Every 1st of Month (Previous Month Report)\n"
        ));
        ArrayList<Module.Questions.Answers> mItemListArray3 = new ArrayList<Module.Questions.Answers>();
        mItemListArray3.add(new Module.Questions.Answers("A: " + " This speeds up the process of order booking of your clients;\n" +
                "as you can send it on spot of receipt of the order and need not visit the office to book the order.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray31 = new ArrayList<Module.Questions.Answers>();
        mItemListArray31.add(new Module.Questions.Answers("A: " + " Order Bookingoption is on the Main Menu of your App.\n" +
                "Click on it; to navigate you to Order Booking Form. After filling the same click on preview to view the PDF of the order.\n" +
                "You can go Back and Edit the details or you can click on Save to save the order.\n" +
                "Next, you will see Email Composer screen.\n" +
                "Enter Email ID’s in To and CC. Enter the Email Subject and Body. Click on Send to send Email to desired persons.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray32 = new ArrayList<Module.Questions.Answers>();
        mItemListArray32.add(new Module.Questions.Answers("A: " + " Select Date - Enter the Date of order\n" +
                "\n" +
                "Client Name - Enter Company Name for " +
                "whom to order \n" +
                "\n" +
                "Billing Address - Enter the Billing Address " +
                "of the Customer\n" +
                "\n" +
                "Delivery Address - Enter the Delivery Address " +
                "of the Customer\n" +
                "\n" +
                "Select Product - From the list select the " +
                "appropriate option\n" +
                "\n" +
                "Add Product - Add all the details- " +
                "Product Name, Quantity, Rate and any description if any\n" +
                "\n" +
                "Payment - From the list select the appropriate option\n" +
                "\n" +
                "Freight Charges - From the list select the " +
                "appropriate option\n" +
                "\n" +
                "Mode of Delivery - From the list select the " +
                "appropriate option\n" +
                "\n" +
                "Delivery Schedule - Enter the desired " +
                "Delivery Schedule\n" +
                "\n" +
                "Excise/ VAT/ CST - Enter the appropriate " +
                "Tax system\n" +
                "\n" +
                "Note - Add any note to be required\n"));
        ArrayList<Module.Questions.Answers> mItemListArray4 = new ArrayList<Module.Questions.Answers>();
        mItemListArray4.add(new Module.Questions.Answers("A: " + " This helps you to claim your expenses on a daily/weekly basis as per your convenience with extreme ease."));
        ArrayList<Module.Questions.Answers> mItemListArray41 = new ArrayList<Module.Questions.Answers>();
        mItemListArray41.add(new Module.Questions.Answers("A: " + " In the Main Menu List click on the Daily Expenses and fill the form mentioning your location of visit and expenditure details.\n" +
                "Submit the entry to register your daily expenses incurred.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray42 = new ArrayList<Module.Questions.Answers>();
        mItemListArray42.add(new Module.Questions.Answers("A: " + " Visited location - Enter the location of Visit   \n" +
                "Date - Enter the date of the Visit\n" +
                "List of Expenses - From the list tick mark the appropriate\n" +
                "Total - Enter the total Expenses incurred\n" +
                "Remarks - Enter remarks if any\n"));
        ArrayList<Module.Questions.Answers> mItemListArray43 = new ArrayList<Module.Questions.Answers>();
        mItemListArray43.add(new Module.Questions.Answers("A: " + " From your administrator, you will get an auto generated mail as per below schedule:\n" +
                "\uF0A7\tWeekly Reporting – On every Monday (Previous Week Report)\n" +
                "\uF0A7\tMonthly Report – On Every 1st of Month (Previous Month Report)\n"));
        ArrayList<Module.Questions.Answers> mItemListArray5 = new ArrayList<Module.Questions.Answers>();
        mItemListArray5.add(new Module.Questions.Answers("A: " + " Complaint Log is to register any complain received from the customer.\n" +
                "It also generates a copy in your mobile to review later. Thus making follow up easier.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray51 = new ArrayList<Module.Questions.Answers>();
        mItemListArray51.add(new Module.Questions.Answers("A: " + " From the Main Menu list of your App.\n" +
                "Click on Complaint to go to inner page.\n" +
                "Click on the + (Plus sign) on the right hand side lower corner.\n" +
                "You will see a form to be filled for your Complaint. Fill the form and Submit.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray52 = new ArrayList<Module.Questions.Answers>();
        mItemListArray52.add(new Module.Questions.Answers("A: " + " Customer Name - Enter Company Name " +
                "of Complaint received\n" +
                "\n" +
                "Product Name - Mention the Product name of which the complaint has been received\n" +
                "\n" +
                "Batch Number - Mention the Batch Number of the Product\n" +
                "\n" +
                "Batch Date - Mention the Batch date as mentioned on the Packaging\n" +
                "\n" +
                "Nature of Complaint - From the list select the appropriate option\n" +
                "\n" +
                "Details of Complaint - Enter details of the complaint\n" +
                "\n" +
                "Sample Collected - Mention yes or no\n" +
                "\n" +
                "Upload Image - Upload if any image is to be attached with the complaint\n" +
                "\n" +
                "Recommended Action - From the list select the appropriate option\n" +
                "\n" +
                "Set Complaint Priority - Select from Normal, High and Urgent\n" +
                "\n" +
                "Remark - Enter if any remarks\n"));
        ArrayList<Module.Questions.Answers> mItemListArray53 = new ArrayList<Module.Questions.Answers>();
        mItemListArray53.add(new Module.Questions.Answers("A: " + " You will find Complaint on the Main Menu list of your App.\n" +
                "Click on it; this will navigate you to the inner page of Complaint Log.\n" +
                "This inner page lists down your previous entries.\n" +
                "You can click on any entry and view details of the same.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray6 = new ArrayList<Module.Questions.Answers>();
        mItemListArray6.add(new Module.Questions.Answers("A: " + " Product Query is to register any query related to products received from the customer.\n" +
                "It also generates a copy in your mobile to review later. Thus making follow up easier.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray61 = new ArrayList<Module.Questions.Answers>();
        mItemListArray61.add(new Module.Questions.Answers("A: " + " From the Main Menu list of your App.\n" +
                "Click on Product Query to go to inner page.\n" +
                "Click on the + (Plus sign) on the right hand side lower corner.\n" +
                "You will see a form to be filled for your query. Fill the form and Submit.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray62 = new ArrayList<Module.Questions.Answers>();
        mItemListArray62.add(new Module.Questions.Answers("A: " + " Customer Name -Enter Company Name of Complaint received \n" +
                "\n" +
                "Customer Email Id - Enter the Email Id of the customer who enquired for the Product \n" +
                "\n" +
                "Customer Phone Number -  Enter the contact number of the client\n" +
                "\n" +
                "Details of Query - Enter details of the query\n" +
                "\n" +
                "Product Application - Mention the application of the product\n" +
                "\n" +
                "Upload Image - Upload if any image\n" +
                "\n" +
                "Sample Collected - Mention yes or no\n" +
                "\n" +
                "Quantity Required - Mention the quantity required\n" +
                "\n" +
                "Current Supplier - Mention the name of current supplier\n" +
                "\n" +
                "Recommended Action - From the list select the appropriate option\n" +
                "\n" +
                "Set Complaint Priority - Select from Normal, High and Urgent\n" +
                "\n" +
                "Remark - Enter if any remarks\n"));
        ArrayList<Module.Questions.Answers> mItemListArray63 = new ArrayList<Module.Questions.Answers>();
        mItemListArray63.add(new Module.Questions.Answers("A: " + " You will find Product Query on the Main Menu list of your App.\n" +
                "Click on it; this will navigate you to the inner page of Product Query.\n" +
                "This inner page lists down your previous all queries.\n" +
                "You can click on any entry and view details of the same.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray7 = new ArrayList<Module.Questions.Answers>();
        mItemListArray7.add(new Module.Questions.Answers("A: " + " A Digital Locker is the space allotted to you to save your images, product list, company brochures, etc. \n" +
                "This can be a word file or an image (.jpg, .png, etc) or a presentation or a .pdf file or an audio file.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray71 = new ArrayList<Module.Questions.Answers>();
        mItemListArray71.add(new Module.Questions.Answers("A: " + " Click on the Digital Locker tag on the Main Menu List and click on the plus sign on the right hand side lower corner; then from the list shown select the type of the file you need to save.\n" +
                "The file can be an Image file (.jpg or .png), PDF file, Word file, PPT file or an Audio file.\n" +
                "This will navigate you to the place you have saved on your phone; then select the file.\n" +
                "This will automatically save the file selected.\n"));
        ArrayList<Module.Questions.Answers> mItemListArray72 = new ArrayList<Module.Questions.Answers>();
        mItemListArray72.add(new Module.Questions.Answers("A: " + " The page on which the Main Menu List navigates you when you select Digital Locker lists down the saved files. You can select on any file to be opened. "));
        ArrayList<Module.Questions.Answers> mItemListArray73 = new ArrayList<Module.Questions.Answers>();
        mItemListArray73.add(new Module.Questions.Answers("A: " + " In the inner page of Digital Locker where you see the List of files saved;\n" +
                "click for a moment on the file to be edit/delete/share, it will highlight your selected file.\n" +
                "Then perform your desired action.\n" +
                "For edit click on the pencil image to your top right corner;\n" +
                "for delete click on the dustbin image and for share click on the connecting link image.\n"));
        pSubItemArrayList = new ArrayList<Module.Questions>();
        pSubItemArrayList2 = new ArrayList<Module.Questions>();
        pSubItemArrayList3 = new ArrayList<Module.Questions>();
        pSubItemArrayList4 = new ArrayList<Module.Questions>();
        pSubItemArrayList5 = new ArrayList<Module.Questions>();
        pSubItemArrayList6 = new ArrayList<Module.Questions>();
        pSubItemArrayList7 = new ArrayList<Module.Questions>();
        pSubItemArrayList.add(new Module.Questions("Q." + " How to get the App?", mItemListArray));
        pSubItemArrayList.add(new Module.Questions("Q." + " How to start using the App?", mItemListArray11));
        pSubItemArrayList.add(new Module.Questions("Q." + " What should I do if I forgot Login ID or Password?", mItemListArray12));
        pSubItemArrayList.add(new Module.Questions("Q." + " Can I use the same User/Login ID and Pre-registered Password if I have changed my Phone?", mItemListArray13));
        pSubItemArrayList.add(new Module.Questions("Q." + " What should I do if I changed my Phone?", mItemListArray14));
        pSubItemArrayList.add(new Module.Questions("Q." + " What is required for the app to function properly?", mItemListArray15));
        pSubItemArrayList.add(new Module.Questions("Q." + " Which devices the App supports?", mItemListArray16));
        pSubItemArrayList.add(new Module.Questions("Q." + " How to Synchronize the App?", mItemListArray17));
        pSubItemArrayList.add(new Module.Questions("Q." + " What should I do if I lost my Phone?", mItemListArray18));
        pSubItemArrayList2.add(new Module.Questions("Q." + " What is the function of Outdoor Entries?", mItemListArray2));
        pSubItemArrayList2.add(new Module.Questions("Q." + " How to make Outdoor Entries?", mItemListArray21));
        pSubItemArrayList2.add(new Module.Questions("Q." + " What are the fields of Outdoor Entries?", mItemListArray22));
        pSubItemArrayList2.add(new Module.Questions("Q." + " How to view the details of your previous Outdoor Entries?", mItemListArray23));
        pSubItemArrayList3.add(new Module.Questions("Q." + " What is the function of Order Booking?", mItemListArray3));
        pSubItemArrayList3.add(new Module.Questions("Q." + " How to Book an Order?", mItemListArray31));
        pSubItemArrayList3.add(new Module.Questions("Q." + " Fields in Order Booking?", mItemListArray32));
        pSubItemArrayList4.add(new Module.Questions("Q." + " What is the use of Daily Expenses?", mItemListArray4));
        pSubItemArrayList4.add(new Module.Questions("Q." + " How to register your Daily Expenses?", mItemListArray41));
        pSubItemArrayList4.add(new Module.Questions("Q." + " What are the fields of Daily Expenses?", mItemListArray42));
        pSubItemArrayList4.add(new Module.Questions("Q." + " How to view the details of your previous Daily Expenses?", mItemListArray43));
        pSubItemArrayList5.add(new Module.Questions("Q." + " What is the function of Complaint Log?", mItemListArray5));
        pSubItemArrayList5.add(new Module.Questions("Q." + " How to make Complaint Log?", mItemListArray51));
        pSubItemArrayList5.add(new Module.Questions("Q." + " What are the fields of Complaint Log?", mItemListArray52));
        pSubItemArrayList5.add(new Module.Questions("Q." + " How to view the details of your previous Complaint Log?", mItemListArray53));
        pSubItemArrayList6.add(new Module.Questions("Q." + " What is the function of Product Query?", mItemListArray6));
        pSubItemArrayList6.add(new Module.Questions("Q." + " How to make Product Query?", mItemListArray61));
        pSubItemArrayList6.add(new Module.Questions("Q." + " What are the fields of Product Query?", mItemListArray62));
        pSubItemArrayList6.add(new Module.Questions("Q." + " How to view the details of your previous Product Query?", mItemListArray63));
        pSubItemArrayList7.add(new Module.Questions("Q." + " What is the use of a Digital Locker?", mItemListArray7));
        pSubItemArrayList7.add(new Module.Questions("Q." + " How to use a Digital Locker?", mItemListArray71));
        pSubItemArrayList7.add(new Module.Questions("Q." + " How can I view files saved on the Digital Locker?", mItemListArray72));
        pSubItemArrayList7.add(new Module.Questions("Q." + " How can I edit/delete/share files from the Digital Locker?", mItemListArray73));
        pProductArrayList = new ArrayList<Module>();
        pProductArrayList.add(new Module("General FAQ’s", pSubItemArrayList));
        pProductArrayList.add(new Module("Outdoor Entries", pSubItemArrayList2));
        pProductArrayList.add(new Module("Order Booking", pSubItemArrayList3));
        pProductArrayList.add(new Module("Daily Expenses", pSubItemArrayList4));
        pProductArrayList.add(new Module("Complaint Log", pSubItemArrayList5));
        pProductArrayList.add(new Module("Product Query", pSubItemArrayList6));
        pProductArrayList.add(new Module("Digital Locker", pSubItemArrayList7));
        /***
         * adding item into listview
         */
        for (int i = 0; i < pProductArrayList.size(); i++) {
            LayoutInflater inflater = null;
            inflater = (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            View mLinearView = inflater.inflate(R.layout.row_first, null);
            final TextView mProductName = (TextView) mLinearView.findViewById(R.id.textViewName);
            final RelativeLayout mLinearFirstArrow = (RelativeLayout) mLinearView.findViewById(R.id.linearFirst);
            final ImageView mImageArrowFirst = (ImageView) mLinearView.findViewById(R.id.imageFirstArrow);
            final LinearLayout mLinearScrollSecond = (LinearLayout) mLinearView.findViewById(R.id.linear_scroll);
            if (isFirstViewClick == false) {
                mLinearScrollSecond.setVisibility(View.GONE);
                mImageArrowFirst.setBackgroundResource(R.drawable.ic_arrow_drop_down);
            } else {
                mLinearScrollSecond.setVisibility(View.VISIBLE);
                mImageArrowFirst.setBackgroundResource(R.drawable.ic_arrow_drop_up);
            }
            /**
             * Parent Expandable View
             */
            mLinearFirstArrow.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (isFirstViewClick == false) {
                        isFirstViewClick = true;
                        mImageArrowFirst.setBackgroundResource(R.drawable.ic_arrow_drop_up);
                        mLinearScrollSecond.setVisibility(View.VISIBLE);
                    } else {
                        isFirstViewClick = false;
                        mImageArrowFirst.setBackgroundResource(R.drawable.ic_arrow_drop_down);
                        mLinearScrollSecond.setVisibility(View.GONE);
                    }
                    return false;
                }
            });
            final String name = pProductArrayList.get(i).getpName();
            mProductName.setText(name);

            for (int j = 0; j < pProductArrayList.get(i).getmSubCategoryList().size(); j++) {
                LayoutInflater inflater2 = null;
                inflater2 = (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                View mLinearView2 = inflater2.inflate(R.layout.row_second, null);
                TextView mSubItemName = (TextView) mLinearView2.findViewById(R.id.textViewTitle);
                final RelativeLayout mLinearSecondArrow = (RelativeLayout) mLinearView2.findViewById(R.id.linearSecond);
                final ImageView mImageArrowSecond = (ImageView) mLinearView2.findViewById(R.id.imageSecondArrow);
                final LinearLayout mLinearScrollThird = (LinearLayout) mLinearView2.findViewById(R.id.linear_scroll_third);
                if (isSecondViewClick == false) {
                    mLinearScrollThird.setVisibility(View.GONE);
                    mImageArrowSecond.setBackgroundResource(R.drawable.ic_arrow_drop_down);
                } else {
                    mLinearScrollThird.setVisibility(View.VISIBLE);
                    mImageArrowSecond.setBackgroundResource(R.drawable.ic_arrow_drop_up);
                }
                /**
                 * Child Expandable View
                 */
                mLinearSecondArrow.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        if (isSecondViewClick == false) {
                            isSecondViewClick = true;
                            mImageArrowSecond.setBackgroundResource(R.drawable.ic_arrow_drop_up);
                            mLinearScrollThird.setVisibility(View.VISIBLE);
                        } else {
                            isSecondViewClick = false;
                            mImageArrowSecond.setBackgroundResource(R.drawable.ic_arrow_drop_down);
                            mLinearScrollThird.setVisibility(View.GONE);
                        }
                        return false;
                    }
                });
                final String catName = String.valueOf(pProductArrayList.get(i).getmSubCategoryList().get(j).getpSubCatName());
                mSubItemName.setText(catName);

                for (int k = 0; k < pProductArrayList.get(i).getmSubCategoryList().get(j).getmItemListArray().size(); k++) {
                    LayoutInflater inflater3 = null;
                    inflater3 = (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                    View mLinearView3 = inflater3.inflate(R.layout.row_third, null);
                    TextView mItemName = (TextView) mLinearView3.findViewById(R.id.textViewItemName);
                    final String itemName = pProductArrayList.get(i).getmSubCategoryList().get(j).getmItemListArray().get(k).getItemName();
                    mItemName.setText(itemName);
                    mLinearScrollThird.addView(mLinearView3);
                }
                mLinearScrollSecond.addView(mLinearView2);
            }
            mLinearListView.addView(mLinearView);
        }
    }
}
