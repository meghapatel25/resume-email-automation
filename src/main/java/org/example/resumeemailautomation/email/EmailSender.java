package org.example.resumeemailautomation.email;

import org.example.resumeemailautomation.config.EmailConfig;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import jakarta.activation.*;

import java.io.File;
import java.util.Properties;

public class EmailSender {

    private final EmailConfig config;

    public EmailSender() {
        this.config = new EmailConfig();
    }

    // Overloaded method so existing calls without replyTo still work
    public void sendEmailWithAttachment(String to,
            String subject,
            String body,
            File attachment,
            boolean isHtml) throws Exception {
        sendEmailWithAttachment(to, subject, body, attachment, isHtml, null);
    }

    public void sendEmailWithAttachment(String to,
            String subject,
            String body,
            File attachment,
            boolean isHtml,
            String replyToEmail) throws Exception {

        String username = config.getUsername();
        String password = config.getPassword();

        Properties props = new Properties();
        props.put("mail.smtp.auth", config.getAuth());
        props.put("mail.smtp.starttls.enable", config.getStartTls());
        props.put("mail.smtp.host", config.getHost());
        props.put("mail.smtp.port", config.getPort());

        Session session = Session.getInstance(props,
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(username));
        message.setRecipients(Message.RecipientType.TO,
                InternetAddress.parse(to));

        // Set Reply-To to the candidate's email from the resume / manual profile
        if (replyToEmail != null && !replyToEmail.isBlank()) {
            message.setReplyTo(InternetAddress.parse(replyToEmail.trim()));
        }

        message.setSubject(subject, "UTF-8");

        // -------- TEXT / HTML PART --------
        MimeBodyPart bodyPart = new MimeBodyPart();

        if (isHtml) {
            bodyPart.setContent(body, "text/html; charset=UTF-8");
        } else {
            bodyPart.setText(body, "UTF-8");
        }

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(bodyPart);

        // -------- ATTACHMENT PART --------
        if (attachment != null && attachment.exists()) {

            MimeBodyPart attachPart = new MimeBodyPart();

            DataSource source = new FileDataSource(attachment);
            attachPart.setDataHandler(new DataHandler(source));
            attachPart.setFileName(attachment.getName());

            multipart.addBodyPart(attachPart);
        }

        message.setContent(multipart);

        Transport.send(message);
    }
}