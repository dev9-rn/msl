package com.scube.msl.pojos;

/**
 * Created by scube on 10/12/15.
 */
public class Products {
    String productType;
    String defaultEmailSubject;
    String defaultEmailBody;
    String status;
    String masterProductId, masterProductName, masterProductDate;
    String productRate;
    String productQuantity;
    String productDescription;
    String productName;
    String isVersionUpdated;
    String lastUpdatedDatetime;
    String ssProductId;
    String productSubject;

    public String getSsProductId() {
        return ssProductId;
    }

    public void setSsProductId(String ssProductId) {
        this.ssProductId = ssProductId;
    }

    public String getLastUpdatedDatetime() {
        return lastUpdatedDatetime;
    }

    public void setLastUpdatedDatetime(String lastUpdatedDatetime) {
        this.lastUpdatedDatetime = lastUpdatedDatetime;
    }

    public String getIsVersionUpdated() {
        return isVersionUpdated;
    }

    public void setIsVersionUpdated(String isVersionUpdated) {
        this.isVersionUpdated = isVersionUpdated;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDefaultEmailBody() {
        return defaultEmailBody;
    }

    public void setDefaultEmailBody(String defaultEmailBody) {
        this.defaultEmailBody = defaultEmailBody;
    }

    public String getDefaultEmailSubject() {
        return defaultEmailSubject;
    }

    public void setDefaultEmailSubject(String defaultEmailSubject) {
        this.defaultEmailSubject = defaultEmailSubject;
    }

    public String getMasterProductName() {
        return masterProductName;
    }

    public void setMasterProductName(String masterProductName) {
        this.masterProductName = masterProductName;
    }

    public String getMasterProductId() {
        return masterProductId;
    }

    public void setMasterProductId(String masterProductId) {
        this.masterProductId = masterProductId;
    }

    public String getMasterProductDate() {
        return masterProductDate;
    }

    public void setMasterProductDate(String masterProductDate) {
        this.masterProductDate = masterProductDate;
    }

    public String getProductSubject() {
        return productSubject;
    }

    public void setProductSubject(String productSubject) {
        this.productSubject = productSubject;
    }

    public String getProductQuantity() {
        return productQuantity;
    }

    public void setProductQuantity(String productQuantity) {
        this.productQuantity = productQuantity;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public String getProductRate() {
        return productRate;
    }

    public void setProductRate(String productRate) {
        this.productRate = productRate;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }
}
