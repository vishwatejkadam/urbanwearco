package com.example.payment_service.dto;

import lombok.Data;
import java.util.UUID;
 
@Data
public class PaymentStatusRequest {
	
	private UUID orderId;
	private String status;
 
}
