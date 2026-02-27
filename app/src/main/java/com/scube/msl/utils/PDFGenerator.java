package com.scube.msl.utils;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;

import com.itextpdf.text.BadElementException;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;
import com.scube.msl.R;
import com.scube.msl.activities.OrderBookingActivity;
import com.scube.msl.activities.PDFViewer;
import com.scube.msl.pojos.OrderBookingEntity;
import com.scube.msl.pojos.ProductAttributes;
import com.scube.msl.pojos.SubProductAttributes;
import com.scube.msl.sessions.LoginSessionManager;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
/**
 * PDF Generator Class
 */
public class PDFGenerator {
    public static File file;
    ArrayList<SubProductAttributes> attributesArrayList;
    ProductAttributes attributes;
    Context context;
    AppCompatActivity activity;
    String product, payment;
    LoginSessionManager loginSessionManager;
    boolean newPageAdded = false;
    ArrayList<OrderBookingEntity> product_list;
    int PRODUCT_CELL_SIZE = 5;

    /**
     *
     * @param context current state of the application/object
     * @param attributes ProductAttributes
     * @param attributesArrayList SubProduct attributes ArrayList
     * @param product name of product
     * @param payment payment method
     * @param product_list list of products to be order
     */
    public PDFGenerator(Context context,
                        ProductAttributes attributes,
                        ArrayList<SubProductAttributes> attributesArrayList,
                        String product,
                        String payment,
                        ArrayList<OrderBookingEntity> product_list) {
        this.context = context;
        activity = (AppCompatActivity) context;
        this.attributesArrayList = attributesArrayList;
        this.attributes = attributes;
        this.product = product;
        this.payment = payment;
        this.product_list = product_list;
        loginSessionManager = new LoginSessionManager(context);
        try {
            createPDF();
        } catch (FileNotFoundException | DocumentException e) {
            e.printStackTrace();
        }
    }

    /**
     * Create pdf as per as per timestamp
     * @throws FileNotFoundException This exception will be thrown when a file with the specified pathname does not exist.
     * @throws DocumentException Signals that an error has occurred in a Document.
     */

    private void createPDF() throws FileNotFoundException, DocumentException {
        //Create time stamp
        Date date = new Date();
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(date);
        SimpleDateFormat format2 = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss");
        Date date2 = new Date();
        //Log.e("timeStamp", "" + timeStamp);
        try {
            file = File.createTempFile("Sales Support" + timeStamp, ".pdf", null);
        } catch (IOException e) {
            e.printStackTrace();
        }

        //Log.e("file", "" + file.toString());
        OutputStream output = new FileOutputStream(file);
        //Step 1
        Document document = new Document(PageSize.A4, 30f, 30f, 15f, 15f);
        //Step 2
        PdfWriter writer = PdfWriter.getInstance(document, output);
        //-------------------------
        PdfPTable tableFooter = new PdfPTable(1);
        tableFooter.setTotalWidth(523);
        tableFooter.setWidths(new int[]{8});
        Font footerFont = new Font(Font.FontFamily.HELVETICA, 8);
        footerFont.setColor(new BaseColor(51, 122, 183));
        tableFooter.setPaddingTop(150);
        Font font4 = new Font(Font.FontFamily.HELVETICA, 8);
        font4.setColor(new BaseColor(255, 255, 255));

        PdfPCell pdfPCellempty = new PdfPCell(new Paragraph("               "));
        pdfPCellempty.setBorder(Rectangle.NO_BORDER);
        pdfPCellempty.setHorizontalAlignment(Element.ALIGN_LEFT);
        pdfPCellempty.setVerticalAlignment(Element.ALIGN_BOTTOM);
        pdfPCellempty.setPaddingTop(10);
        pdfPCellempty.setPaddingBottom(10);
        tableFooter.addCell(pdfPCellempty);
       /* Paragraph paragraph21 = new Paragraph("", font4);
        paragraph21.setExtraParagraphSpace(155);*/

        PdfPCell footerCell3 = new PdfPCell(new Paragraph(context.getResources().getString(R.string.big_footer), font4));
        footerCell3.setBackgroundColor(BaseColor.RED);
        footerCell3.setBorder(Rectangle.NO_BORDER);
        footerCell3.setHorizontalAlignment(Element.ALIGN_LEFT);
        footerCell3.setVerticalAlignment(Element.ALIGN_BOTTOM);
        footerCell3.setPaddingTop(10);
        footerCell3.setPaddingBottom(10);
        //tableFooter.addCell(footerCell2);
//        tableFooter.setSpacingBefore(50);

        tableFooter.addCell(footerCell3);
        if (!newPageAdded) {
            FooterTable event = new FooterTable(tableFooter);
            writer.setPageEvent(event);
        }
        //-------------------------
        //Step 3
        document.open();
        //Step 4 Add content
        Font font = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        Font font1 = new Font(Font.FontFamily.HELVETICA, 15, Font.BOLD | Font.UNDERLINE);
//        document.add(new Paragraph(" "));
//        document.add(new Paragraph(" "));
        Drawable d = ContextCompat.getDrawable(context, R.drawable.mark_speciality_letterhead);
        BitmapDrawable bitDw = ((BitmapDrawable) d);
        Bitmap bmp = bitDw.getBitmap();
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 75, stream);
        Image image = null;
        try {
            try {
                image = Image.getInstance(stream.toByteArray());
                //image.setAbsolutePosition(10f,10f);
                image.scaleToFit(550f, 300f);
            } catch (BadElementException e) {
                e.printStackTrace();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        document.add(image);
        document.add(new Paragraph(" "));
        Paragraph paragraph = new Paragraph(context.getResources().getString(R.string.toolbar_title), font1);
        paragraph.setSpacingAfter(15);
        paragraph.setAlignment(Element.ALIGN_CENTER);
        document.add(paragraph);
        document.add(new Paragraph(" "));
        document.add(new Phrase(attributes.getReferenceNumber(), font));
        document.add(new Paragraph(""));
        document.add(new Phrase("Date : " + attributes.getDate()));
        Paragraph paragraph2 = new Paragraph("", font1);
        paragraph2.setExtraParagraphSpace(155);
        paragraph2.setAlignment(Element.ALIGN_RIGHT);
        document.add(paragraph2);
        document.add(new Phrase("Name : " + loginSessionManager.getFullName()));
        document.add(new Paragraph(""));
        document.add(new Phrase("Submit Date : " + format2.format(date2)));
        ////////////////////
        PdfPTable table = addTableHeaders(font);
        DatabaseHandler databaseHandler = new DatabaseHandler(context);
        Cursor c = databaseHandler.getorderbookingproducts();
        for (int i = 0; i < c.getCount(); i++) {
//            if (i > 2 && !newPageAdded) {
//                document.add(table);
//                document.newPage();
//                document.add(new Paragraph(" "));
//                document.add(new Paragraph(" "));
//                document.add(new Paragraph(" "));
//
//                document.add(new Paragraph(Chunk.NEWLINE));
//                document.add(new Paragraph(Chunk.NEWLINE));
//                document.add(new Paragraph(Chunk.NEWLINE));
//                table = addTableHeaders(font);
//                newPageAdded = true;
//            }
            PdfPCell cell4 = new PdfPCell(new Paragraph("" + (i + 1)));
            cell4.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell4.setVerticalAlignment(Element.ALIGN_CENTER);
            cell4.setPadding(5);
            //  pffTableSecond("" + (i + 1), table);
            //  PdfPCell cell5 = new PdfPCell(new Paragraph(product_list.get(i).getProductname() + " \n " + product_list.get(i).getDescription()));
            PdfPCell cell5 = new PdfPCell(new Paragraph(c.getString(1) + " \n " + c.getString(6)));
            cell5.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell5.setVerticalAlignment(Element.ALIGN_CENTER);
            cell5.setPadding(5);
            PdfPCell cell6;
            if (c.getString(0).contains("Automotive")) {
//if (product_list.get(i).getIsautomotive()) {
                //  cell6 = new PdfPCell(new Paragraph(product_list.get(i).getQuantity()+ " \n " + product_list.get(i).getContainer()+" Containers"));
                cell6 = new PdfPCell(new Paragraph(c.getString(4) + " \n " + c.getString(3) + " Containers"));
                cell6.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell6.setVerticalAlignment(Element.ALIGN_CENTER);
                cell6.setPadding(5);
            } else {
                //sagar
                // cell6 = new PdfPCell(new Paragraph(product_list.get(i).getQuantity()));
                String size = c.getString(2);
                String qty = c.getString(4);
                //double totalQuentity = productSizeMap.get(size) * Double.parseDouble("" + qty);
//                double totalQuentity = Double.parseDouble(size.split(" ")[0]) * Double.parseDouble("" + qty);
                cell6 = new PdfPCell(new Paragraph(c.getString(4) + " \n " + c.getString(3) + " Containers"));
                //cell6 = new PdfPCell(new Paragraph(totalQuentity + "\n" + c.getString(4) + " Containers"));
                //cell6 = new PdfPCell(new Paragraph(c.getString(4)));
                cell6.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell6.setVerticalAlignment(Element.ALIGN_CENTER);
                cell6.setPadding(5);
            }
            // PdfPCell cellpack = new PdfPCell(new Paragraph(product_list.get(i).getPacketsize()));
            PdfPCell cellpack = new PdfPCell(new Paragraph(c.getString(2)));
            cellpack.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellpack.setVerticalAlignment(Element.ALIGN_CENTER);
            cellpack.setPadding(5);
            //PdfPCell cell7 = new PdfPCell(new Paragraph(product_list.get(i).getRate()));
            PdfPCell cell7 = new PdfPCell(new Paragraph(c.getString(5)));
            cell7.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell7.setVerticalAlignment(Element.ALIGN_CENTER);
            cell7.setPadding(5);
            table.addCell(cell4);
            table.addCell(cell5);
            table.addCell(cell6);
            table.addCell(cellpack);
            table.addCell(cell7);
            c.moveToNext();
        }
        document.add(table);
        document.add(new Paragraph(" "));
//////////////////
        PdfPTable mainTb = new PdfPTable(2);
        try {
            mainTb.setWidths(new int[]{5, 5});
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        mainTb.setWidthPercentage(100);
        pdfRowColoumn("Client Name", mainTb);
        pdfRowColoumn(attributes.getToName(), mainTb);
        pdfRowColoumn("Billing Address", mainTb);
        pdfRowColoumn(attributes.getAddress(), mainTb);
        pdfRowColoumn("Delivery Address", mainTb);
        pdfRowColoumn(attributes.getDeliveryAddress(), mainTb);
       /* pdfRowColoumn("Packate Size", mainTb);
        pdfRowColoumn(attributes.getPackateSize(), mainTb);*/
        /*pdfRowColoumn("Rate", mainTb);
        pdfRowColoumn(attributes.getRate(), mainTb);*/
        pdfRowColoumn("Delivery Schedule On", mainTb);
        pdfRowColoumn(attributes.getDeliveryOn(), mainTb);
        pdfRowColoumn("Payment", mainTb);
        pdfRowColoumn(attributes.getPayment(), mainTb);
        pdfRowColoumn("Freight Charges", mainTb);
        pdfRowColoumn(attributes.getFreightCharges(), mainTb);
        pdfRowColoumn("Transporter name",mainTb);
        pdfRowColoumn(attributes.getTransportername(),mainTb);

        /* NGS Commented only GST Required.
        pdfRowColoumn("Excise", mainTb);
        pdfRowColoumn(attributes.getIsExcies() + "\n" + "\n" + attributes.getExcise(), mainTb);
        pdfRowColoumn("VAT", mainTb);
        pdfRowColoumn(attributes.getVat(), mainTb);
        pdfRowColoumn("CST", mainTb);
        pdfRowColoumn(attributes.getCst() + "\n\n" + attributes.getCtsPercent(), mainTb);
        pdfRowColoumn("Form", mainTb);
        pdfRowColoumn(attributes.getFormType(), mainTb);
        */
        pdfRowColoumn("GST", mainTb);
        pdfRowColoumn(attributes.getGSTPercent(), mainTb);
        if (c.getCount() > 1) {
            document.add(mainTb);
            document.add(new Paragraph(" "));
            PdfPTable mainTb2 = new PdfPTable(2);
            try {
                mainTb2.setWidths(new int[]{5, 5});
            } catch (DocumentException e) {
                e.printStackTrace();
            }
            mainTb2.setWidthPercentage(100);
            document.newPage();
            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));
            pdfRowColoumn("Delivery Mode", mainTb2);
            pdfRowColoumn(attributes.getDeliveryMode(), mainTb2);
            pdfRowColoumn("Validity", mainTb2);
            pdfRowColoumn("30 days validity", mainTb2);
            pdfRowColoumn("Note ", mainTb2);
            pdfRowColoumn(attributes.getNote(), mainTb2);
            pdfRowColoumn("", mainTb2);
            document.add(mainTb2);
            document.add(new Paragraph(" "));
        } else {
            pdfRowColoumn("Delivery Mode", mainTb);
            pdfRowColoumn(attributes.getDeliveryMode(), mainTb);
       /* pdfRowColoumn("Payment", mainTb);
        pdfRowColoumn(attributes.getPaymentMode(), mainTb);*/
            /*pdfRowColoumn("Validity", mainTb);
            pdfRowColoumn("30 days validity", mainTb);*/
            pdfRowColoumn("Note ", mainTb);
            pdfRowColoumn(attributes.getNote(), mainTb);
            mainTb.setHeaderRows(1);
            pdfRowColoumn("", mainTb);
            document.add(mainTb);
            document.add(new Paragraph(" "));
        }
        // if (attributesArrayList.size() > 3 && !newPageAdded) {
//        if (c.getCount() > 2 && !newPageAdded) {
//            document.newPage();
//            document.add(new Paragraph(" "));
//            document.add(new Paragraph(" "));
//            document.add(new Paragraph(" "));
//            document.add(new Paragraph(" "));
//            document.add(new Paragraph(Chunk.NEWLINE));
//            document.add(new Paragraph(Chunk.NEWLINE));
//            document.add(new Paragraph(Chunk.NEWLINE));
//
//
//        }
        //addTerms(document);
        //Step 5: Close the document
        document.close();
        Bundle bundle = new Bundle();
        bundle.putString("ref_no", attributes.getReferenceNumber());
        bundle.putString("name", attributes.getToName());
        bundle.putString("date", attributes.getDate());
        bundle.putString("product", product);
        bundle.putString("payment", payment);
        activity.startActivityForResult(new Intent(context, PDFViewer.class)
                .putExtras(bundle), OrderBookingActivity.PDF_VIWER_RESULT);
        product_list.clear();
        //databaseHandler.deleteorderbookingproducts();
    }
    private void pdfRowColoumn(String name1, PdfPTable mainTb) {
        PdfPCell c1 = new PdfPCell(new Phrase(name1));
        c1.setHorizontalAlignment(Element.ALIGN_CENTER);
        c1.setVerticalAlignment(Element.ALIGN_CENTER);
        c1.setPadding(10);
        mainTb.addCell(c1);
    }

    private PdfPTable addTableHeaders(Font font) {
        PdfPTable productTable = new PdfPTable(PRODUCT_CELL_SIZE);
        try {
            productTable.setWidths(new int[]{1, 4, 2, 2, 2});
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        productTable.setWidthPercentage(100);
        PdfPCell cell = new PdfPCell(new Paragraph("SR.No", font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        PdfPCell cell1 = new PdfPCell(new Paragraph("DESCRIPTION", font));
        cell1.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell1.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        PdfPCell cell2 = new PdfPCell(new Paragraph("QTY", font));
        cell2.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell2.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);

        /*PdfPCell cellTotalQuentity = new PdfPCell(new Paragraph("Total QTY", font));
        cellTotalQuentity.setHorizontalAlignment(Element.ALIGN_CENTER);
        cellTotalQuentity.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);*/
        PdfPCell cell4 = new PdfPCell(new Paragraph("Packate Size", font));
        cell4.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell4.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        PdfPCell cell3 = new PdfPCell(new Paragraph("RATE Per Ltr", font));
        cell3.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell3.setVerticalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        productTable.addCell(cell);
        productTable.addCell(cell1);
        productTable.addCell(cell2);
        productTable.addCell(cell4);
        productTable.addCell(cell3);
        return productTable;
    }

    /**
     * footer table class for adding elements to the end of page
     */
    public class FooterTable extends PdfPageEventHelper {
        protected PdfPTable footer;

        public FooterTable(PdfPTable footer) {
            this.footer = footer;
        }

        @Override
        public void onStartPage(PdfWriter writer, Document document) {
            PdfPTable tableHeader = new PdfPTable(1);
            tableHeader.setTotalWidth(523);
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 24, Font.BOLDITALIC | Font.UNDERLINE);
            headerFont.setColor(new BaseColor(51, 122, 183));
            Paragraph paragraph = new Paragraph(context.getResources().getString(R.string.pdf_name), headerFont);
            PdfPCell headerCell = new PdfPCell(paragraph);
            headerCell.setBorder(Rectangle.NO_BORDER);
            headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            PdfPCell headerCell2 = new PdfPCell(new Paragraph(Chunk.NEWLINE));
            headerCell2.setBorder(Rectangle.NO_BORDER);
            headerCell2.setHorizontalAlignment(Element.ALIGN_CENTER);
            tableHeader.addCell(headerCell);
            tableHeader.addCell(headerCell2);
            tableHeader.writeSelectedRows(0, -1, 36, document.bottom(), writer.getDirectContent());
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            footer.writeSelectedRows(0, -1, 36, 80, writer.getDirectContent());
        }
    }
}
