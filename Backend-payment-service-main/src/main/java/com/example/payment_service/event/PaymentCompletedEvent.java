package com.example.payment_service.event;

import lombok.*;
 
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCompletedEvent {
    private Long orderId;
    private String paymentStatus; // SUCCESS / FAILED (or PAID / FAILED)
}
 
