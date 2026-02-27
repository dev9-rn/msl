package com.scube.msl.activities;

import android.app.ExpandableListActivity;
import android.os.Bundle;
import androidx.appcompat.widget.Toolbar;
import android.widget.ExpandableListView;

import com.itextpdf.text.DocumentException;
import com.scube.msl.R;
import com.scube.msl.adapter.FAQAdapter;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
/**
 * Created by Sc01 on 04-Sep-17.
 */
public class FAQActivity extends ExpandableListActivity {
    FAQAdapter listAdapter;
    ExpandableListView expListView;
    List<String> listDataHeader;
    HashMap<String, List<String>> listDataChild;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faq);
        Toolbar toolbar = (Toolbar) findViewById(R.id.faq_toolbar);
        toolbar.setTitle("FAQs");
        // get the listview
        expListView = getExpandableListView();
        // preparing list data
        try {
            prepareListData();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        listAdapter = new FAQAdapter(this, listDataHeader, listDataChild);
        // setting list adapter
        expListView.setAdapter(listAdapter);
    }

    /*
     * Preparing the list data
     */
    private void prepareListData() throws FileNotFoundException, DocumentException {
        listDataHeader = new ArrayList<String>();
        listDataChild = new HashMap<String, List<String>>();
        // Adding child data
        listDataHeader.add("General FAQ’s");
        listDataHeader.add("Outdoor Entries");
        listDataHeader.add("Order Booking");
        listDataHeader.add("Daily Expenses");
        listDataHeader.add("Complaint Log");
        listDataHeader.add("Module Query");
        listDataHeader.add("Digital Locker");
        // Adding child data
        List<String> generalFAQ = new ArrayList<String>();
        generalFAQ.add("How to get the App?\n" +
                "\n" +
                "Download it directly from your Google Play store or iPhone App Store. " +
                "\n" +
                "Visit your app store & search for APL Sales App.\n");
        generalFAQ.add("How to start using the App?\n" +
                "\n" +
                "After downloading the App, sign in into the Sales App with your unique User/Login ID and Pre-registered Password.\n");
        generalFAQ.add("What should I do if I forgot Login ID or Password?\n" +
                "\n" +
                "Contact your System Administrator." +
                "\n" +
                "They will assist you and provide your account details. \n");
        generalFAQ.add("Can I use the same User/Login ID and Pre-registered Password if I have changed my Phone?\n" +
                "\n" +
                "No.\n");
        generalFAQ.add("What should I do if I changed my Phone?\n" +
                "\n" +
                "Contact your System Administrator. " +
                "\n" +
                "They will reset your account and provide you with new Password.\n");
        generalFAQ.add("What is required for the app to function properly?\n" +
                "\n" +
                "The App works well offline also but the entries made will be saved in your Outbox. " +
                "\n" +
                "The App needs to be connected to the Internet to function properly.\n");
        generalFAQ.add("Which devices the App supports?\n" +
                "\n" +
                "The App is Mobile based and supports all Android Phones (Android Version 4.2+ and above) and Apple iPhone (iOS Version 7+ and above)\n");
        generalFAQ.add("How to Synchronize the App?\n" +
                "\n" +
                "Sometimes due to internet connection deviation your entries does not get synchronized in the system." +
                "\n" +
                "For the same, you can go to Settings on your Main Menu and click on synchronize.\n");
        generalFAQ.add("What should I do if I lost my Phone?\n" +
                "\n" +
                "Immediately report to your administrator so that they can change the Password of your Account, blocking the use of the App from the lost phone and avoiding any inappropriate communication. \n");
        List<String> outdoorEntries = new ArrayList<String>();
        outdoorEntries.add("What is the function of Outdoor Entries?\n" +
                "\n" +
                "Outdoor Entries is to report your daily work.\n" +
                "\n" +
                "Also generates a copy in your mobile to review later.\n" +
                "\n" +
                "Thus making follow up easier.\n");
        outdoorEntries.add("How to make Outdoor Entries?\n" +
                "\n" +
                "From the Main Menu list of your App.\n" +
                "\n" +
                "Click on Outdoor Entries to go to inner page. Click on the + (Plus sign) on the right hand side lower corner.\n" +
                "\n" +
                "You will see a form to be filled for your Outdoor entries. Fill the form and Submit.\n");
        outdoorEntries.add("How to view the details of your previous Outdoor Entries?\n" +
                "\n" +
                "You will find Outdoor Entries on the Main Menu list of your App. Click on it; this will navigate you to the inner page of Outdoor Entries.\n" +
                "\n" +
                "This inner page lists down your previous entries. You can click on any entry and view details of the same.\n" +
                "\n" +
                "Also, from your administrator, you will get an auto generated mail as per below schedule:\n" +
                "\n" +
                "\uF0A7\tWeekly Reporting – On every Monday (Previous Week Report)\n" +
                "\n" +
                "\uF0A7\tMonthly Report – On Every 1st of Month (Previous Month Report)\n");
        String myHtmlString = "<html><body>" +
                "<h2>This is a HTML Heading in Android WebView.</h2>\n" +
                "<p>This is a HTML paragraph in android WebView.</p>\n" +
                "\n" +
                "<h4>Following is HTML Table in WebView</h4>\n" +
                "<table border=\"1\" width=\"100%\">\n" +
                "  <tr>\n" +
                "    <td>Android</td>\n" +
                "    <td>WebView</td>\t\t\n" +
                "    <td>100</td>\n" +
                "  </tr>\n" +
                "  <tr>\n" +
                "    <td>Android</td>\n" +
                "    <td>WebView</td>\t\t\n" +
                "    <td>200</td>\n" +
                "  </tr>\n" +
                "  <tr>\n" +
                "    <td>Android</td>\n" +
                "    <td>WebView</td>\t\t\n" +
                "    <td>300</td>\n" +
                "  </tr>\n" +
                "</table>" +
                "</body></html>";
        List<String> orderBooking = new ArrayList<String>();
        orderBooking.add("What is the function of Order Booking?\n" +
                "\n" +
                "This speeds up the process of order booking of your clients;\n" +
                "\n" +
                "as you can send it on spot of receipt of the order and need not visit the office to book the order. \n");
        orderBooking.add("How to Book an Order?\n" +
                "\n" +
                "Order Bookingoption is on the Main Menu of your App.\n" +
                "\n" +
                "Click on it; to navigate you to Order Booking Form.\n" +
                "\n" +
                "After filling the same click on preview to view the PDF of the order.\n" +
                "\n" +
                "You can go Back and Edit the details or you can click on Save to save the order.\n" +
                "\n" +
                "Next, you will see Email Composer screen. Enter Email ID’s in To and CC. Enter the Email Subject and Body.\n" +
                "\n" +
                "Click on Send to send Email to desired persons.\n");
        List<String> dailyExpenses = new ArrayList<>();
        dailyExpenses.add("What is the use of Daily Expenses?\n" +
                "\n" +
                "This helps you to claim your expenses on a daily/weekly basis as per your convenience with extreme ease.\n");
        dailyExpenses.add("How to register your Daily Expenses?\n" +
                "\n" +
                "In the Main Menu List click on the Daily Expenses and fill the form mentioning your location of visit and expenditure details.\n" +
                "\n" +
                "Submit the entry to register your daily expenses incurred. \n");
           /* dailyExpenses.add("•\tWhat are the fields of Daily Expenses?\n" +
                "Visited location\tDate\tList of Expenses \tTotal\tRemarks\n" +
                "Enter the location of Visit\tEnter the date of the Visit\tFrom the list tick mark the appropriate \tEnter the total Expenses incurred\tEnter remarks if any\n" +
                "\n");*/
        dailyExpenses.add("How to view the details of your previous Daily Expenses?\n" +
                "\n" +
                "From your administrator, you will get an auto generated mail as per below schedule:\n" +
                "\n" +
                "\uF0A7\tWeekly Reporting – On every Monday (Previous Week Report)\n" +
                "\n" +
                "\uF0A7\tMonthly Report – On Every 1st of Month (Previous Month Report)\n" +
                "\n");
        List<String> complaintLog = new ArrayList<>();
        complaintLog.add("What is the function of Complaint Log?\n" +
                "\n" +
                "Complaint Log is to register any complain received from the customer. " +
                "\n" +
                "It also generates a copy in your mobile to review later. Thus making follow up easier.\n");
        complaintLog.add("How to make Complaint Log?\n" +
                "\n" +
                "From the Main Menu list of your App.\n" +
                "\n" +
                "Click on Complaint to go to inner page.\n" +
                "\n" +
                "Click on the + (Plus sign) on the right hand side lower corner.\n" +
                "\n" +
                "You will see a form to be filled for your Complaint. Fill the form and Submit.\n");
        complaintLog.add("How to view the details of your previous Complaint Log?\n" +
                "\n" +
                "You will find Complaint on the Main Menu list of your App.\n" +
                "\n" +
                "Click on it; this will navigate you to the inner page of Complaint Log.\n" +
                "\n" +
                "This inner page lists down your previous entries. You can click on any entry and view details of the same.\n");
        List<String> productQuery = new ArrayList<>();
        productQuery.add("•\tWhat is the function of Module Query?\n" +
                "\n" +
                "o\tModule Query is to register any query related to products received from the customer.\n" +
                "\n" +
                "It also generates a copy in your mobile to review later. Thus making follow up easier.\n");
        productQuery.add("\n" +
                "How to make Module Query?\n" +
                "From the Main Menu list of your App.\n" +
                "\n" +
                "Click on Module Query to go to inner page.\n" +
                "\n" +
                "Click on the + (Plus sign) on the right hand side lower corner.\n" +
                "\n" +
                "You will see a form to be filled for your query. Fill the form and Submit.\n");
        productQuery.add("How to view the details of your previous Module Query?\n" +
                "\n" +
                "You will find Module Query on the Main Menu list of your App.\n" +
                "\n" +
                "Click on it; this will navigate you to the inner page of Module Query.\n" +
                "\n" +
                "This inner page lists down your previous all queries. You can click on any entry and view details of the same.\n");
        ArrayList<String> digitalLocker = new ArrayList<>();
        digitalLocker.add("What is the use of a Digital Locker?\n" +
                "\n" +
                "A Digital Locker is the space allotted to you to save your images, product list, company brochures, etc. " +
                "\n" +
                "This can be a word file or an image (.jpg, .png, etc) or a presentation or a .pdf file or an audio file.\n");
        digitalLocker.add("•How to use a Digital Locker?\n" +
                "\n" +
                "Click on the Digital Locker tag on the Main Menu List and click on the plus sign on the right hand side lower corner; then from the list shown select the type of the file you need to save. " +
                "\n" +
                "The file can be an Image file (.jpg or .png), PDF file, Word file, PPT file or an Audio file. " +
                "\n" +
                "This will navigate you to the place you have saved on your phone; then select the file. This will automatically save the file selected. \n");
        digitalLocker.add("How can I view files saved on the Digital Locker?\n" +
                "\n" +
                "The page on which the Main Menu List navigates you when you select Digital Locker lists down the saved files. " +
                "\n" +
                "You can select on any file to be opened. \n");
        digitalLocker.add("How can I edit/delete/share files from the Digital Locker?\n" +
                "\n" +
                "In the inner page of Digital Locker where you see the List of files saved; click for a moment on the file to be edit/delete/share, it will highlight your selected file. " +
                "\n" +
                "Then perform your desired action. " +
                "\n" +
                "For edit click on the pencil image to your top right corner; for delete click on the dustbin image and for share click on the connecting link image.\n");
        listDataChild.put(listDataHeader.get(0), generalFAQ); // Header, Child data
        listDataChild.put(listDataHeader.get(1), outdoorEntries);
        listDataChild.put(listDataHeader.get(2), orderBooking);
        listDataChild.put(listDataHeader.get(3), dailyExpenses);
        listDataChild.put(listDataHeader.get(4), complaintLog);
        listDataChild.put(listDataHeader.get(5), productQuery);
        listDataChild.put(listDataHeader.get(6), digitalLocker);
    }
}

