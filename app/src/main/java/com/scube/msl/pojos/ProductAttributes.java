package com.scube.msl.pojos;

public class ProductAttributes {
    String entryId;
    String filePath;
    int productIndex;
    String packatesize;
    private String referenceNumber;
    private String delivery;
    private String payment;
    private String paymentMode;
    private String date;
    private String address;
    private String deliveryAddress;
    private String subject;
    private String taxes;
    private String excise;
    private String isExcies;
    private String vat;
    private String note;
    private String diliveryOn;
    private String rate;
    private String toName;
    private String strForm;
    private String dates;
    private String transportername;
    private String boxCapacity;

    public String getBoxCapacity() {
        return boxCapacity;
    }

    public void setBoxCapacity(String boxCapacity) {
        this.boxCapacity = boxCapacity;
    }

    /* public String getEntryId() {
                 return entryId;
             }

             public void setEntryId(String entryId) {
                 this.entryId = entryId;
             }*/
    private String freight_charges;
    private String ctsPercent;
    private String gstPercent;

    public String getTransportername() {
        return transportername;
    }

    public void setTransportername(String transportername) {
        this.transportername = transportername;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    //NGS added to set GST

    public String getCst() {
        return taxes;
    }

    public void setCst(String taxes) {
        this.taxes = taxes;
    }

    public void setGST(String taxes) {
        this.taxes = taxes;
    }

    public String getIsExcies() {
        return isExcies;
    }

    public void setIsExcies(String isExcies) {
        this.isExcies = isExcies;
    }

    public String getExcise() {
        return excise;
    }

    public void setExcise(String excise) {
        this.excise = excise;
    }

    public int getProductIndex() {
        return productIndex;
    }

    public void setProductIndex(int productIndex) {
        this.productIndex = productIndex;
    }

    public String getPackateSize() {
        return packatesize;
    }

    public void setPackateSize(String attn) {
        this.packatesize = attn;
    }

    public String getDeliveryMode() {
        return delivery;
    }

    public void setDeliveryMode(String delivery) {
        this.delivery = delivery;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String pay) {
        this.paymentMode = pay;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getToName() {
        return toName;
    }

    public void setToName(String toName) {
        this.toName = toName;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getItem() {
        return subject;
    }

    public void setItem(String subject) {
        this.subject = subject;
    }

    public String getVat() {
        return vat;
    }

    public void setVat(String vat) {
        this.vat = vat;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getDeliveryOn() {
        return diliveryOn;
    }

    public void setDeliveryOn(String diliveryOn) {
        this.diliveryOn = diliveryOn;
    }

    public String getRate() {
        return rate;
    }

    public void setRate(String rate) {
        this.rate = rate;
    }

    public String getFormType() {
        return strForm;
    }

    public void setFormType(String strForm) {
        this.strForm = strForm;
    }

    public String getDates() {
        return dates;
    }

    public void setDates(String date) {
        this.dates = date;
    }

    public String getPayment() {
        return payment;
    }

    public void setPayment(String payment) {
        this.payment = payment;
    }

    public String getFreightCharges() {
        return freight_charges;
    }

    public void setFreightCharges(String freigh) {
        this.freight_charges = freigh;
    }

    public void setCstPercent(String cts) {
        this.ctsPercent = cts;
    }

    public String getCtsPercent() {
        return ctsPercent;
    }

    public String getGSTPercent() {
        //return gstPercent;
        return "18%";
    }

    //NGS Added below 2 methods to get GST
    public void setGSTPercent(String cts) {
        this.gstPercent = cts;
    }
}
