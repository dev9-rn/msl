package com.scube.msl.pojos;

/**
 * Created by Sc01 on 25-Oct-17.
 */
public class DigitalLocker {
    String imgUrl, name;
    int bitmapImg;

    public DigitalLocker() {
    }

    public DigitalLocker(String imgUrl, String name, int bitmapImg) {
        this.imgUrl = imgUrl;
        this.name = name;
        this.bitmapImg = bitmapImg;
    }

    public int getBitmapImg() {
        return bitmapImg;
    }

    public void setBitmapImg(int bitmapImg) {
        this.bitmapImg = bitmapImg;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }
}
