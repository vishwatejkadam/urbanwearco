

package com.onlineshop.user.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
  
    @Autowired
    private JavaMailSender mailSender;
  
    public void sendEmail(String toEmail, String subject, String body) {

        try {
        	MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom("no-reply@urbanwearco.com");
            helper.setReplyTo("no-reply@urbanwearco.com"); // set your no-reply email
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(body, true); // enable HTML content
            mailSender.send(message);
            System.out.print("Email sent successfully to:"+ toEmail);
        } catch (Exception e) {
            System.out.print("Failed to send email" + toEmail + ": " + e.getMessage());
        }
    }
}