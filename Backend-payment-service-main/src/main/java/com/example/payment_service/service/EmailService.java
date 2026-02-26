//package com.example.payment_service.service;
//
//
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.stereotype.Service;
// 
//@Service
//public class EmailService {
// 
//    private final JavaMailSender mailSender;
// 
//    public EmailService(JavaMailSender mailSender) {
//        this.mailSender = mailSender;
//    }
// 
//    public void sendPaymentSuccess(String to, Long orderId, Double amount) {
//        SimpleMailMessage msg = new SimpleMailMessage();
//        msg.setTo(to);
//        msg.setSubject("Payment Successful ✅");
//        msg.setText("Hi,\n\nYour payment is successful.\nOrder ID: " + orderId +
//                "\nAmount: " + amount + "\n\nThanks!");
//        mailSender.send(msg);
//    }
//}
// 
//package com.example.payment_service.service;
// 
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.stereotype.Service;
//
//@Service
//public class EmailService {
//
//    private final JavaMailSender mailSender;
//
//    public EmailService(JavaMailSender mailSender) {
//        this.mailSender = mailSender;
//    }
//
//    public void sendNotificationEmail(String to, String subject, String body) {
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setTo(to);
//        message.setSubject(subject);
//        message.setText(body);
//        mailSender.send(message);
//
//        System.out.println("Email sent to: " + to);
//    }
//}


package com.example.payment_service.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Keep this existing helper
    public void sendNotificationEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        // Optional but recommended with Gmail:
        // message.setFrom("divyasjain9078@gmail.com");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
        System.out.println("Email sent to: " + to);
    }

    // 👉 ADD THIS method so PaymentService compile & works
    public void sendPaymentSuccess(String to, Long orderId, Double amount) {
        String subject = "Payment Successful ✅";
        String body =
                "Hi,\n\n" +
                "Your payment is successful.\n" +
                "Order ID: " + orderId + "\n" +
                "Amount: ₹" + amount + "\n\n" +
                "Thanks!";
        sendNotificationEmail(to, subject, body);
    }
}
