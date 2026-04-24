package com.showroom.util;

import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.mail.util.ByteArrayDataSource;
import java.util.Properties;

public class EmailService {

    public static boolean sendInvoiceEmail(String toEmail, String customerName, byte[] pdfBytes, int billId) {
        String host = System.getenv("SMTP_HOST");
        String port = System.getenv("SMTP_PORT");
        final String username = System.getenv("SMTP_USER");
        final String password = System.getenv("SMTP_PASS");

        if (host == null || username == null || password == null) {
            System.err.println("Email configuration missing in environment variables.");
            return false;
        }

        if (port == null) port = "587";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        int maxRetries = 3;
        int attempt = 0;
        while (attempt < maxRetries) {
            try {
                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(username, "Tillu Gadgets"));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                message.setSubject("Your Purchase Bill - #" + billId);

                // Create the message body part
                BodyPart messageBodyPart = new MimeBodyPart();
                String bodyHtml = "<html><body style='font-family: Arial, sans-serif; background-color: #0f172a; margin: 0; padding: 40px 20px; text-align: center;'>" +
                        "<div style='max-width: 600px; margin: 0 auto; background: #1e293b; border: 1px solid #334155; border-radius: 16px; padding: 40px; box-shadow: 0 10px 40px rgba(0,0,0,0.5);'>" +
                        "<h1 style='background: linear-gradient(135deg, #6366f1, #ec4899); -webkit-background-clip: text; -webkit-text-fill-color: transparent; font-size: 32px; font-weight: 800; margin: 0 0 10px 0; letter-spacing: 1px;'>TILLU GADGETS</h1>" +
                        "<h2 style='color: #f8fafc; font-size: 24px; margin-bottom: 25px; line-height: 1.3;'>Thank You For Your Purchase, " + customerName + "!</h2>" +
                        "<p style='color: #94a3b8; line-height: 1.6; font-size: 16px; margin-bottom: 35px;'>" +
                        "We hope you are thrilled with your new purchase. A copy of your official digital invoice has been attached to this email securely as a PDF.<br><br>" +
                        "If you need any support or accessories, we're always here to help!</p>" +
                        "<a href='http://localhost:8085/MobileShowroom/' style='display: inline-block; padding: 14px 30px; background: linear-gradient(135deg, #6366f1, #ec4899); color: #ffffff; text-decoration: none; border-radius: 12px; font-weight: bold; font-size: 16px; letter-spacing: 0.5px;'>Explore New Inventory</a>" +
                        "<div style='margin-top: 40px; padding-top: 20px; border-top: 1px solid #334155;'>" +
                        "<p style='color: #64748b; font-size: 12px; margin: 0;'>" +
                        "&copy; " + java.time.Year.now().getValue() + " Tillu Gadgets. Smart Deals, Smart Gadgets.</p>" +
                        "</div>" +
                        "</div>" +
                        "</body></html>";
                messageBodyPart.setContent(bodyHtml, "text/html; charset=utf-8");

                // Create the multipart message
                Multipart multipart = new MimeMultipart();
                multipart.addBodyPart(messageBodyPart);

                // Add the PDF attachment
                MimeBodyPart attachmentPart = new MimeBodyPart();
                DataSource source = new ByteArrayDataSource(pdfBytes, "application/pdf");
                attachmentPart.setDataHandler(new DataHandler(source));
                attachmentPart.setFileName("Invoice_" + billId + ".pdf");
                multipart.addBodyPart(attachmentPart);

                // Set the multipart message to the email message
                message.setContent(multipart);

                // Send message
                Transport.send(message);
                System.out.println("Email sent successfully to " + toEmail);
                return true;

            } catch (Exception e) {
                attempt++;
                System.err.println("Failed to send email. Attempt " + attempt + " of " + maxRetries);
                e.printStackTrace();
                if (attempt >= maxRetries) {
                    return false;
                }
                try {
                    Thread.sleep(2000); // Wait 2s before retry
                } catch (InterruptedException ignored) {}
            }
        }
        return false;
    }
}
