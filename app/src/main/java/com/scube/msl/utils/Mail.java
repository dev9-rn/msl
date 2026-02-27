package com.scube.msl.utils;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.Properties;

import javax.activation.CommandMap;
import javax.activation.MailcapCommandMap;
import javax.mail.BodyPart;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

/**
 * Mail class for sending OrderBooking Mail along with pdf document
 */
public class Mail extends javax.mail.Authenticator {
    public String mailBody;
    private String _user;
    private String _pass;
    private String[] _to;
    private String[] _cc;
    private String _from;
    private String _port;
    private String _sport;
    private String _host;
    private String _subject;
    private boolean _auth;
    private boolean _debuggable;
    private Multipart _multipart;

    public Mail() {
        // _host = "mail.devharshinfotech.com"; // default smtp server
        _host = "mail.arabianpetroleum.co.in"; // default smtp server
//        _host = "dev6@scube.net.in";
        _port = "587"; // default smtp port
        _sport = "587"; // default socketfactory port
        _user = ""; // username
        _pass = ""; // password
        _from = ""; // email sent from
        _subject = ""; // email subject
        //_body = ""; // email body
        _debuggable = false; // debug mode on or off - default off
        _auth = true; // smtp authentication - default on
        _multipart = new MimeMultipart();
        // There is something wrong with MailCap, javamail can not find a handler for the multipart/mixed part, so this bit needs to be added.
        MailcapCommandMap mc = (MailcapCommandMap) CommandMap.getDefaultCommandMap();
        mc.addMailcap("text/html;; x-java-content-handler=com.sun.mail.handlers.text_html");
        mc.addMailcap("text/xml;; x-java-content-handler=com.sun.mail.handlers.text_xml");
        mc.addMailcap("text/plain;; x-java-content-handler=com.sun.mail.handlers.text_plain");
        mc.addMailcap("multipart/*;; x-java-content-handler=com.sun.mail.handlers.multipart_mixed");
        mc.addMailcap("message/rfc822;; x-java-content-handler=com.sun.mail.handlers.message_rfc822");
        CommandMap.setDefaultCommandMap(mc);
    }

    public Mail(String user, String pass) {
        this();
        _user = user;
        _pass = pass;
    }

    public void setMailBody(String mailBody) {
        this.mailBody = mailBody;
    }

    public boolean send() throws Exception {
        Properties props = _setProperties();
        Session session = Session.getInstance(props, this);
        MimeMessage msg = new MimeMessage(session);
        msg.setFrom(new InternetAddress(_from));
        InternetAddress[] addressTo = new InternetAddress[_to.length];
        for (int i = 0; i < _to.length; i++) {
            addressTo[i] = new InternetAddress(_to[i]);
        }
        msg.setRecipients(MimeMessage.RecipientType.TO, addressTo);
        if (_cc != null) {
            InternetAddress[] addressCC = new InternetAddress[_cc.length];
            for (int i = 0; i < _cc.length; i++) {
                addressCC[i] = new InternetAddress(_cc[i]);
            }
            msg.setRecipients(MimeMessage.RecipientType.CC, addressCC);
        }
        msg.setSubject(_subject);
        msg.setSentDate(new Date());
        BodyPart messageBodyPart1 = new MimeBodyPart();
        messageBodyPart1.setText(mailBody);
        _multipart.addBodyPart(messageBodyPart1);
        msg.setContent(_multipart);
        // send email
        Transport.send(msg);
        //}
        return true;
    }

    /**
     *  add multimedia attachment
     * @param filename
     * @throws MessagingException
     * @throws IOException
     */
    public void addAttachment(String filename) throws MessagingException, IOException {
        MimeBodyPart messageBodyPart = new MimeBodyPart();
        File file = new File(filename);
        messageBodyPart.attachFile(file);
        _multipart.addBodyPart(messageBodyPart);
    }

    /*public void setFileName(String fileName) {
        this.fileName = fileName;
    }*/

    @Override
    public PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(_user, _pass);
    }

    private Properties _setProperties() {
        Properties props = new Properties();
        props.put("mail.smtp.host", _host);
        if (_debuggable) {
            props.put("mail.debug", "true");
        }
        if (_auth) {
            props.put("mail.smtp.auth", "true");
        }
        props.put("mail.smtp.port", _port);
        // props.put("mail.smtp.socketFactory.port", _sport);
        //props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.smtp.starttls.enable", true);
        // props.put("mail.smtp.socketFactory.fallback", "false");
        props.put("mail.smtp.ssl.trust", "*");
        return props;
    }

    // more of the getters and setters …..
    public void setTo(String[] toArr) {
        this._to = toArr;
    }

    public void setCC(String[] ccArr) {
        this._cc = ccArr;
    }

    public void setFrom(String string) {
        this._from = string;
    }

    public void setSubject(String string) {
        this._subject = string;
    }
}