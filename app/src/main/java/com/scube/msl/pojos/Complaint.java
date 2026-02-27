package com.scube.msl.pojos;

import java.util.Date;

/**
 * Created by Sc01 on 22-Jun-17.
 */
public class Complaint {
    private Integer dbId;
    private String complaintId;
    private Integer customerId;
    private String customerName;
    private String productName;
    private String productBatchNo;
    private Date productBatchDate;
    private String complaintNature;
    private String complaintDetails;
    private String imageUrl;
    private Boolean sampleCollected;
    private String recommendedAction;
    private String priority;
    private String remarks;
    private Integer complaintStatus;
    private String actionTaken;
    private String attachment;
    private Date dateCreated;
    private Date dateUpdated;
    private String technocalPerson;
    public String getTechnocalPerson() {
        return technocalPerson;
    }
    public void setTechnocalPerson(String technocalPerson) {
        this.technocalPerson = technocalPerson;
    }
    public String getRecommendedAction() {
        return recommendedAction;
    }

    public void setRecommendedAction(String recommendedAction) {
        this.recommendedAction = recommendedAction;
    }

    public Integer getDbId() {
        return dbId;
    }

    public void setDbId(Integer dbId) {
        this.dbId = dbId;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }

   /* public Date getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(Date entryDate) {
        this.entryDate = entryDate;
    }*/

    /*public String getSalesPersonName() {
        return salesPersonName;
    }

    public void setSalesPersonName(String salesPersonName) {
        this.salesPersonName = salesPersonName;
    }

    public Integer getSalesPersonId() {
        return salesPersonId;
    }

    public void setSalesPersonId(Integer salesPersonId) {
        this.salesPersonId = salesPersonId;
    }*/
    public Integer getCustId() {
        return customerId;
    }

    public void setCustId(Integer custId) {
        this.customerId = custId;
    }

    public String getCustName() {
        return customerName;
    }

    public void setCustName(String custName) {
        this.customerName = custName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductBatchNo() {
        return productBatchNo;
    }

    public void setProductBatchNo(String productBatchNo) {
        this.productBatchNo = productBatchNo;
    }

    public Date getProductBatchDate() {
        return productBatchDate;
    }

    public void setProductBatchDate(Date productBatchDate) {
        this.productBatchDate = productBatchDate;
    }

    public String getComplaintNature() {
        return complaintNature;
    }

    public void setComplaintNature(String complaintNature) {
        this.complaintNature = complaintNature;
    }

    public String getComplaintDetails() {
        return complaintDetails;
    }

    public void setComplaintDetails(String complaintDetails) {
        this.complaintDetails = complaintDetails;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Boolean getSampleCollected() {
        return sampleCollected;
    }

    public void setSampleCollected(Integer sampleCollected) {
        this.sampleCollected = (sampleCollected == 1);
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Integer getComplaintStatus() {
        return complaintStatus;
    }

    public void setComplaintStatus(Integer complaintStatus) {
        this.complaintStatus = complaintStatus;
    }

    public String getActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(String actionTaken) {
        this.actionTaken = actionTaken;
    }

    public String getAttachment() {
        return attachment;
    }

    public void setAttachment(String attachment) {
        this.attachment = attachment;
    }

    public Date getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(Date dateCreated) {
        this.dateCreated = dateCreated;
    }

    public Date getDateUpdated() {
        return dateUpdated;
    }

    public void setDateUpdated(Date dateUpdated) {
        this.dateUpdated = dateUpdated;
    }
}
