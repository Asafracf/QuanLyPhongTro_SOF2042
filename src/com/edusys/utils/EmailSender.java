/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.edusys.utils;

import javax.mail.*;
import javax.mail.internet.*;
import java.io.File;
import java.io.IOException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmailSender {

    private static final Logger LOGGER = Logger.getLogger(EmailSender.class.getName());

    // Cấu hình SMTP có thể thay đổi
    private String smtpHost;
    private int smtpPort;
    private String username;
    private String password;
    private boolean enableTLS;

    // Constructor với cấu hình mặc định
    public EmailSender() {
        this("smtp.gmail.com", 587, "quannhmts01396@fpt.edu.vn", "zinj bfta mccg hmiw", true);
    }

    // Constructor cho phép tùy chỉnh cấu hình
    public EmailSender(String smtpHost, int smtpPort, String username, String password, boolean enableTLS) {
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
        this.username = username;
        this.password = password;
        this.enableTLS = enableTLS;
    }

    /**
     * Gửi email với file đính kèm
     *
     * @param toEmail Địa chỉ email người nhận
     * @param subject Tiêu đề email
     * @param body Nội dung email
     * @param attachmentPath Đường dẫn file đính kèm
     * @throws EmailException Khi có lỗi xảy ra
     */
    public void sendEmailWithAttachment(String toEmail, String subject,
            String body, String attachmentPath) throws EmailException {

        validateInput(toEmail, subject, attachmentPath);

        File attachmentFile = new File(attachmentPath);
        if (!attachmentFile.exists()) {
            throw new EmailException("File đính kèm không tồn tại: " + attachmentPath);
        }

        try {
            // 1. Cấu hình SMTP
            Properties props = createSmtpProperties();

            // 2. Tạo session với xác thực
            Session session = createMailSession(props);

            // 3. Tạo và gửi message
            Message message = createEmailMessage(session, toEmail, subject, body, attachmentFile);
            Transport.send(message);

            LOGGER.log(Level.INFO, "Email sent successfully to: {0}", toEmail);

        } catch (MessagingException e) {
            LOGGER.log(Level.SEVERE, "Failed to send email to: " + toEmail, e);
            throw new EmailException("Lỗi gửi email: " + e.getMessage(), e);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error while sending email", e);
            throw new EmailException("Lỗi không xác định: " + e.getMessage(), e);
        }
    }

    public Properties createSmtpProperties() {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        // Timeout settings
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");

        return props;
    }

    public Session createMailSession(Properties props) {
        props.put("mail.debug", "true");  // Add this line for debugging
        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    public Message createEmailMessage(Session session, String toEmail,
            String subject, String body, File attachmentFile) throws MessagingException, IOException {

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(username));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        message.setSubject(subject);

        // Tạo phần nội dung
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(body, "UTF-8", "plain");

        // Tạo phần đính kèm
        MimeBodyPart attachmentPart = new MimeBodyPart();
        attachmentPart.attachFile(attachmentFile);

        // Kết hợp các phần
        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(textPart);
        multipart.addBodyPart(attachmentPart);

        message.setContent(multipart);
        return message;
    }

    public void validateInput(String toEmail, String subject, String attachmentPath) throws EmailException {
        if (toEmail == null || toEmail.trim().isEmpty()) {
            throw new EmailException("Địa chỉ email người nhận không được để trống");
        }

        if (subject == null || subject.trim().isEmpty()) {
            throw new EmailException("Tiêu đề email không được để trống");
        }

        if (attachmentPath == null || attachmentPath.trim().isEmpty()) {
            throw new EmailException("Đường dẫn file đính kèm không được để trống");
        }
    }

    /**
     * Custom exception cho xử lý lỗi email
     */
    public static class EmailException extends Exception {

        public EmailException(String message) {
            super(message);
        }

        public EmailException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
