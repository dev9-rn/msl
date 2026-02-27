package com.scube.msl.pojos;

/**
 * Created by scube on 07/12/15.
 */
public class OutdoorEntry {
    String entryId;
    String customerCompanyName;
    String location;
    String date;
    String quantityCategory;
    String paymentCategory;
    String typeOfBusiness;
    String contactPerson;
    String designation;
    String contactNumber;
    String emailId;
    String product;
    String volume;
    String potentialVolume;
    String mom;
    String callStatus;
    String latitude;
    String entryStatus;
    String currentLat;
    String currentLong;
    String longitude;
    String filePath;
    int id;
    Double cLatitude, cLongitude;

    public OutdoorEntry() {
    }

    public OutdoorEntry(String typeOfBusiness, int id) {
        this.typeOfBusiness = typeOfBusiness;
        this.id = id;
    }

    public Double getcLatitude() {
        return cLatitude;
    }

    public void setcLatitude(Double cLatitude) {
        this.cLatitude = cLatitude;
    }

    public Double getcLongitude() {
        return cLongitude;
    }

    public void setcLongitude(Double cLongitude) {
        this.cLongitude = cLongitude;
    }

    public String getEntryId() {
        return entryId;
    }

    public void setEntryId(String entryId) {
        this.entryId = entryId;
    }

    public String getFilePath() {
        if (filePath == null) {
            return "";
        } else {
            return filePath;
        }
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getQuantityCategory() {
        return quantityCategory;
    }

    public void setQuantityCategory(String quantityCategory) {
        this.quantityCategory = quantityCategory;
    }

    public String getPaymentCategory() {
        return paymentCategory;
    }

    public void setPaymentCategory(String paymentCategory) {
        this.paymentCategory = paymentCategory;
    }

    public String getTypeOfBusiness() {
        return typeOfBusiness;
    }

    public void setTypeOfBusiness(String typeOfBusiness) {
        this.typeOfBusiness = typeOfBusiness;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getVolume() {
        return volume;
    }

    public void setVolume(String volume) {
        this.volume = volume;
    }

    public String getPotentialVolume() {
        return potentialVolume;
    }

    public void setPotentialVolume(String potentialVolume) {
        this.potentialVolume = potentialVolume;
    }

    public String getMom() {
        return mom;
    }

    public void setMom(String mom) {
        this.mom = mom;
    }

    public String getCallStatus() {
        return callStatus;
    }

    public void setCallStatus(String callStatus) {
        this.callStatus = callStatus;
    }

    public String getEntryStatus() {
        return entryStatus;
    }

    public void setEntryStatus(String entryStatus) {
        this.entryStatus = entryStatus;
    }


    public String getCurrentLat() {
        return currentLat;
    }

    public void setCurrentLat(String currentLat) {
        this.currentLat = currentLat;
    }

    public String getCurrentLong() {
        return currentLong;
    }

    public void setCurrentLong(String currentLong) {
        this.currentLong = currentLong;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getCustomerCompanyName() {
        return customerCompanyName;
    }

    public void setCustomerCompanyName(String customerCompanyName) {
        this.customerCompanyName = customerCompanyName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
