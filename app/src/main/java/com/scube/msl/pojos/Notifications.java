package com.scube.msl.pojos;
public class Notifications {
    String id,title,message,payload,imagUrl,timestamp,isRead,activity;
    public String getActivity() {
        return activity;
    }
    public void setActivity(String activity) {
        this.activity = activity;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public String getPayload() {
        return payload;
    }
    public void setPayload(String payload) {
        this.payload = payload;
    }
    public String getImagUrl() {
        return imagUrl;
    }
    public void setImagUrl(String imagUrl) {
        this.imagUrl = imagUrl;
    }
    public String getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
    public String isRead() {
        return isRead;
    }
    public void setRead(String read) {
        isRead = read;
    }
}
