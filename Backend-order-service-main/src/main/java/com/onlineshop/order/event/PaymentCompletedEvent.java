package com.onlineshop.order.event;


import lombok.*;
 
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCompletedEvent {
    private Long orderId;
    private String paymentStatus; // SUCCESS / FAILED
}
 