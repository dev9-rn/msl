package com.scube.msl.pojos;

/**
 * Created by scube on 10/02/16.
 */
public class Email {
    String subject;
    String body;
    String to;
    String cc;
    String attachmentPath;
    String fileName;
    String quotationId;

    public Email(String subject, String body, String to, String cc, String attachmentPath, String fileName, String quotationId) {
        this.subject = subject;
        this.body = body;
        this.to = to;
        this.cc = cc;
        this.attachmentPath = attachmentPath;
        this.fileName = fileName;
        this.quotationId = quotationId;
    }

    public Email() {
    }

    public String getQuotationId() {
        return quotationId;
    }

    public void setQuotationId(String quotationId) {
        this.quotationId = quotationId;
    }

    public String getAttachmentPath() {
        return attachmentPath;
    }

    public void setAttachmentPath(String attachmentPath) {
        this.attachmentPath = attachmentPath;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getCc() {
        return cc;
    }

    public void setCc(String cc) {
        this.cc = cc;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
