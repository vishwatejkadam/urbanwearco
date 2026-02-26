package com.spring.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.service.NotificationService;
import com.spring.service.EmailService;
import com.spring.client.UserClient;

@Service
public class NotificationConsumer {

    private final NotificationService notificationService;
    private final EmailService emailService;
    private final UserClient userClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public NotificationConsumer(NotificationService notificationService,
                                EmailService emailService,
                                UserClient userClient) {
        this.notificationService = notificationService;
        this.emailService = emailService;
        this.userClient = userClient;
    }

    @KafkaListener(topics = "order.placed", groupId = "order-group")
    public void consumeOrderEvent(String event) {
        System.out.println("=== Kafka Consumer Listening ===");
        System.out.println("Consumed order event: " + event);

        try {
            JsonNode node = mapper.readTree(event);
            
            // Extract fields matching OrderPlaceEvent structure
            Long orderId = node.get("orderId").asLong();
            Long userId = node.get("userId").asLong();  // Changed from customerId
            Double totalAmount = node.get("totalAmount").asDouble();
            String orderTime = node.get("orderTime").asText();

            System.out.println("Parsed - OrderId: " + orderId + ", UserId: " + userId + ", Amount: " + totalAmount);

            // Create notification in database
            notificationService.addNotification(
                String.valueOf(userId),
                "ORDER",
                "Your order #" + orderId + " has been placed successfully. Total: ₹" + totalAmount
            );
            System.out.println("Notification saved to database for userId: " + userId);

            // Send email notification
            String customerEmail = userClient.getUserEmail(userId);
            if (customerEmail != null) {
                System.out.println("Sending email to: " + customerEmail);
                emailService.sendNotificationEmail(
                    customerEmail,
                    "Order Placed Successfully - Order #" + orderId,
                    "Dear Customer,\n\n" +
                    "Your order #" + orderId + " has been successfully placed.\n" +
                    "Total Amount: ₹" + totalAmount + "\n" +
                    "Order Time: " + orderTime + "\n\n" +
                    "Thank you for shopping with UrbanWear!\n\n" +
                    "Best regards,\nUrbanWear Team"
                );
                System.out.println("Email sent successfully!");
            } else {
                System.out.println("⚠️ No email found for userId: " + userId);
            }
        } catch (Exception e) {
            System.err.println("❌ Error processing order event: " + e.getMessage());
            e.printStackTrace();
        }
    }
}