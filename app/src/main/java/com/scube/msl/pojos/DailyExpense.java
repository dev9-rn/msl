package com.scube.msl.pojos;

import java.io.File;

/**
 * Created by scube on 19/01/16.
 */
public class DailyExpense {
    String serailNumber;
    String userId;
    String userName;
    String visitedLocation;
    String date;
    String otherExpenses;
    String advanced;
    String total;
    String conveyanceAmount;
    boolean conveyancePoe;
    String conveyanceAmountA;
    boolean conveyancePoeAUTO;
    String remark;
    String travellingAmount;
    boolean travellingPoe;
    String petrolAmount;
    boolean petrolPoe;
    String lbAmount;
    boolean lbPoe;
    String mobileAmount;
    boolean mobilePoe;
    String foodAmount;
    boolean foodPoe;
    String miscAmount;
    boolean miscPoe;
    String otherAmount;
    boolean otherPoe;
    String timeStamp;
    File conveyance_poe_imageBUS, conveyance_poe_imageAUTO,travelling_poe_image,petrol_Poe_image,
            lb_poe_image,mobile_poe_image,food_poe_image,misc_poe_image,other_poe_img;

    public boolean isConveyancePoe() {
        return conveyancePoe;
    }

    public File getConveyance_poe_imageBUS() {
        return conveyance_poe_imageBUS;
    }

    public void setConveyance_poe_imageBUS(File conveyance_poe_imageBUS) {
        this.conveyance_poe_imageBUS = conveyance_poe_imageBUS;
    }

    public File getConveyance_poe_imageAUTO() {
        return conveyance_poe_imageAUTO;
    }

    public void setConveyance_poe_imageAUTO(File conveyance_poe_imageAUTO) {
        this.conveyance_poe_imageAUTO = conveyance_poe_imageAUTO;
    }

    public File getTravelling_poe_image() {
        return travelling_poe_image;
    }

    public void setTravelling_poe_image(File travelling_poe_image) {
        this.travelling_poe_image = travelling_poe_image;
    }

    public File getPetrol_Poe_image() {
        return petrol_Poe_image;
    }

    public void setPetrol_Poe_image(File petrol_Poe_image) {
        this.petrol_Poe_image = petrol_Poe_image;
    }

    public File getLb_poe_image() {
        return lb_poe_image;
    }

    public void setLb_poe_image(File lb_poe_image) {
        this.lb_poe_image = lb_poe_image;
    }

    public File getMobile_poe_image() {
        return mobile_poe_image;
    }

    public void setMobile_poe_image(File mobile_poe_image) {
        this.mobile_poe_image = mobile_poe_image;
    }

    public File getFood_poe_image() {
        return food_poe_image;
    }

    public void setFood_poe_image(File food_poe_image) {
        this.food_poe_image = food_poe_image;
    }

    public File getMisc_poe_image() {
        return misc_poe_image;
    }

    public void setMisc_poe_image(File misc_poe_image) {
        this.misc_poe_image = misc_poe_image;
    }

    public File getOther_poe_img() {
        return other_poe_img;
    }

    public void setOther_poe_img(File other_poe_img) {
        this.other_poe_img = other_poe_img;
    }

    public String getConveyanceAmountA() {
        return conveyanceAmountA;
    }

    public void setConveyanceAmountA(String conveyanceAmountA) {
        this.conveyanceAmountA = conveyanceAmountA;
    }

    public String getConveyanceAmount2() {
        return conveyanceAmountA;
    }

    public void setConveyanceAmount2(String conveyanceAmountA) {
        this.conveyanceAmountA = conveyanceAmountA;
    }

    public boolean isConveyancePoeAUTO() {
        return conveyancePoeAUTO;
    }

    public void setConveyancePoeAUTO(boolean conveyancePoeAUTO) {
        this.conveyancePoeAUTO = conveyancePoeAUTO;
    }

    public String getSerailNumber() {
        return serailNumber;
    }

    public void setSerailNumber(String serailNumber) {
        this.serailNumber = serailNumber;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }

    public String getConveyanceAmount() {
        return conveyanceAmount;
    }

    public void setConveyanceAmount(String conveyanceAmount) {
        this.conveyanceAmount = conveyanceAmount;
    }

    public boolean isConveyancePoeBUS() {
        return conveyancePoe;
    }

    public void setConveyancePoe(boolean conveyancePoe) {
        this.conveyancePoe = conveyancePoe;
    }

    public String getTravellingAmount() {
        return travellingAmount;
    }

    public void setTravellingAmount(String travellingAmount) {
        this.travellingAmount = travellingAmount;
    }

    public boolean isTravellingPoe() {
        return travellingPoe;
    }

    public void setTravellingPoe(boolean travellingPoe) {
        this.travellingPoe = travellingPoe;
    }

    public String getPetrolAmount() {
        return petrolAmount;
    }

    public void setPetrolAmount(String petrolAmount) {
        this.petrolAmount = petrolAmount;
    }

    public boolean isPetrolPoe() {
        return petrolPoe;
    }

    public void setPetrolPoe(boolean petrolPoe) {
        this.petrolPoe = petrolPoe;
    }

    public String getLbAmount() {
        return lbAmount;
    }

    public void setLbAmount(String lbAmount) {
        this.lbAmount = lbAmount;
    }

    public boolean isLbPoe() {
        return lbPoe;
    }

    public void setLbPoe(boolean lbPoe) {
        this.lbPoe = lbPoe;
    }

    public String getMobileAmount() {
        return mobileAmount;
    }

    public void setMobileAmount(String mobileAmount) {
        this.mobileAmount = mobileAmount;
    }

    public boolean isMobilePoe() {
        return mobilePoe;
    }

    public void setMobilePoe(boolean mobilePoe) {
        this.mobilePoe = mobilePoe;
    }

    public String getFoodAmount() {
        return foodAmount;
    }

    public void setFoodAmount(String foodAmount) {
        this.foodAmount = foodAmount;
    }

    public boolean isFoodPoe() {
        return foodPoe;
    }

    public void setFoodPoe(boolean foodPoe) {
        this.foodPoe = foodPoe;
    }

    public String getMiscAmount() {
        return miscAmount;
    }

    public void setMiscAmount(String miscAmount) {
        this.miscAmount = miscAmount;
    }

    public boolean isMiscPoe() {
        return miscPoe;
    }

    public void setMiscPoe(boolean miscPoe) {
        this.miscPoe = miscPoe;
    }

    public String getOtherAmount() {
        return otherAmount;
    }

    public void setOtherAmount(String otherAmount) {
        this.otherAmount = otherAmount;
    }

    public boolean isOtherPoe() {
        return otherPoe;
    }

    public void setOtherPoe(boolean otherPoe) {
        this.otherPoe = otherPoe;
    }

    public String getVisitedLocation() {
        return visitedLocation;
    }

    public void setVisitedLocation(String visitedLocation) {
        this.visitedLocation = visitedLocation;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getOtherExpenses() {
        return otherExpenses;
    }

    public void setOtherExpenses(String otherExpenses) {
        this.otherExpenses = otherExpenses;
    }

    public String getAdvanced() {
        return advanced;
    }

    public void setAdvanced(String advanced) {
        this.advanced = advanced;
    }

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
