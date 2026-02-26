package com.example.payment_service.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.payment_service.entity.Payment;
import com.example.payment_service.event.OrderPlacedEvent;
import com.example.payment_service.repository.PaymentRepository;

import java.time.LocalDateTime;
 
@Component
@RequiredArgsConstructor
public class PaymentConsumer {
 
    private final PaymentRepository paymentRepository;
 
    @KafkaListener(topics = "order.placed", groupId = "payment-service-group")
    public void consumeOrderPlaced(OrderPlacedEvent event) {
    	
    	System.out.println("🔥 PAYMENT SERVICE CONSUMER WORKING 🔥");
        System.out.println("Order received in payment-service: " + event.getOrderId());
     
        System.out.println("✅ Consumed order event: " + event.getOrderId());
 
        // avoid duplicate insert
        paymentRepository.findByOrderId(event.getOrderId()).ifPresent(p -> {
            System.out.println("⚠️ Payment entry already exists for orderId=" + event.getOrderId());
            return;
        });
 
        Payment payment = Payment.builder()
                .orderId(event.getOrderId())
                .userId(event.getUserId())
                .amount(event.getTotalAmount())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
 
        paymentRepository.save(payment);
 
        // DO NOT send "payment successful" email here (payment is not done yet)
        // Email should be sent after verifyPayment() when status becomes SUCCESS
    }
}

 
