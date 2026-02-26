package com.example.payment_service.event;



import lombok.Data;
 
@Data
public class OrderPlacedEvent {
    private Long orderId;
    private Long userId;
    private Double totalAmount;
 
    // add this if you update producer (recommended)
//    private String userEmail;
 
    // optional fields if you want them
    private String status;
    private String paymentStatus;
    private String phoneNumber;
    private String address;
}
 