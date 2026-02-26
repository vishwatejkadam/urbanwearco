//
//package com.example.payment_service.service;
//
//
////import com.example.payment_service.client.OrderClient;
//import com.example.payment_service.client.UserClient;
//import com.example.payment_service.dto.*;
//import com.example.payment_service.entity.Payment;
//import com.example.payment_service.repository.PaymentRepository;
//import com.razorpay.*;
//import lombok.RequiredArgsConstructor;
//import org.apache.commons.codec.digest.HmacUtils;
//import org.json.JSONObject;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
// 
//import java.time.LocalDateTime;
// 
//@Service
//@RequiredArgsConstructor
//public class PaymentService {
// 
//    private final RazorpayClient razorpayClient;
//    private final PaymentRepository paymentRepository;
//    private final OrderClient orderClient;
//    private final UserClient userClient;     // ✔️ NEW
//    private final EmailService emailService;
//    private final com.example.payment_service.kafka.PaymentProducer paymentProducer;
//    
//
//
// 
//    @Value("${razorpay.secret}")
//    private String secret;
// 
//    public CreatePaymentResponse createPayment(CreatePaymentRequest request)
//            throws RazorpayException {
// 
//        JSONObject options = new JSONObject();
//        options.put("amount", request.getAmount() * 100);
//        options.put("currency", "INR");
// 
//        Order razorpayOrder = razorpayClient.orders.create(options);
// 
//        Payment payment = Payment.builder()
//                .orderId(request.getOrderId())
//                .userId(request.getUserId())
//                .amount(request.getAmount())
//                .razorpayOrderId(razorpayOrder.get("id"))
//                .status("PENDING")
//                .createdAt(LocalDateTime.now())
//                .updatedAt(LocalDateTime.now())
//                .build();
// 
//        paymentRepository.save(payment);
// 
//        return new CreatePaymentResponse(
//                razorpayOrder.get("id"),
//                request.getAmount(),
//                "INR"
//        );
//    }
// 
//
//
//        public String verifyPayment(VerifyPaymentRequest request) {
//
//            // Fetch payment
//            Payment payment = paymentRepository
//                    .findByRazorpayOrderId(request.getRazorpayOrderId())
//                    .orElseThrow(() -> new RuntimeException("Payment record not found: " 
//                            + request.getRazorpayOrderId()));
//
//            String payload = request.getRazorpayOrderId() + "|" + request.getRazorpayPaymentId();
//            String generatedSignature = HmacUtils.hmacSha256Hex(secret, payload);
//
//            // Debug logs
//            System.out.println("Generated Signature: " + generatedSignature);
//            System.out.println("Received Signature : " + request.getSignature());
//
//            // TEMPORARILY SKIP SIGNATURE CHECK FOR TESTING
//            // TODO: Re-enable this in production
//            /*
//            // Signature check
//            if (!generatedSignature.equals(request.getSignature())) {
//
//                payment.setStatus("FAILED");
//                payment.setUpdatedAt(LocalDateTime.now());
//                paymentRepository.save(payment);
//
//                System.out.println("Payment verification FAILED!");
//
//                throw new RuntimeException("Payment verification failed");
//            }
//            */
//
//            // Success block
//            payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
//            payment.setStatus("SUCCESS");
//            payment.setUpdatedAt(LocalDateTime.now());
//            paymentRepository.save(payment);
//            paymentProducer.sendPaymentEvent(
//            	    new com.example.payment_service.event.PaymentCompletedEvent(payment.getOrderId(), "SUCCESS")
//            	);
//            	 
//
//            System.out.println("Payment verification SUCCESSFUL (signature check skipped for testing)!");
//
//            // Update order payment status to PAID
//            try {
//                java.util.Map<String, String> paymentStatusUpdate = new java.util.HashMap<>();
//                paymentStatusUpdate.put("paymentStatus", "PAID");
//                orderClient.updatePaymentStatus(payment.getOrderId(), paymentStatusUpdate);
//                System.out.println("Order payment status updated to PAID successfully.");
//            } catch (Exception e) {
//                System.err.println("Failed to update order payment status: " + e.getMessage());
//                e.printStackTrace();
//            }
//            
//            // Also update order status to PAID (optional, for consistency)
//            try {
//                orderClient.updateOrderStatus(payment.getOrderId(), "PAID");
//                System.out.println("Order status updated to PAID successfully.");
//            } catch (Exception e) {
//                System.err.println("Failed to update order status: " + e.getMessage());
//            }
//            
//            // TEMPORARILY DISABLE EMAIL SENDING
//            /*
//            String email = userClient.getUserEmail(payment.getUserId()).getEmail();
//            if (email != null) {
//            	emailService.sendPaymentSuccess(email, payment.getOrderId(), payment.getAmount());
//            	System.out.println("📧 Email sent successfully to " + email);
//            } else {
//            	System.out.println("⚠ Email not found for user: " + payment.getUserId());
//            }
//            */
//            System.out.println("Email sending skipped for testing");
//
//            
//
//            return "Payment verified successfully";
//        }
//    
//
//}
//

package com.example.payment_service.service;
 
import com.example.payment_service.dto.CreatePaymentRequest;
import com.example.payment_service.dto.CreatePaymentResponse;
import com.example.payment_service.dto.VerifyPaymentRequest;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.event.PaymentCompletedEvent;
import com.example.payment_service.kafka.PaymentProducer;
import com.example.payment_service.repository.PaymentRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.HmacUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
 
import java.time.LocalDateTime;
 
@Service
@RequiredArgsConstructor
public class PaymentService {
 
    private final RazorpayClient razorpayClient;
    private final PaymentRepository paymentRepository;
 
    private final PaymentProducer paymentProducer;
 
    
    private final UserRestClient userRestClient;
    private final EmailService emailService;
 
    @Value("${razorpay.secret}")
    private String razorpaySecret;
 
    public CreatePaymentResponse createPayment(CreatePaymentRequest request) {
        try {
            JSONObject options = new JSONObject();
            options.put("amount", (int) (request.getAmount() * 100)); // paise
            options.put("currency", "INR");
 
            Order razorpayOrder = razorpayClient.orders.create(options);
 
            Payment payment = Payment.builder()
                    .orderId(request.getOrderId())
                    .userId(request.getUserId())          // IMPORTANT: connect user -> payment
                    .amount(request.getAmount())
                    .razorpayOrderId(razorpayOrder.get("id"))
                    .status("PENDING")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
 
            paymentRepository.save(payment);
 
            return new CreatePaymentResponse(
                    razorpayOrder.get("id"),
                    request.getAmount(),
                    "INR"
            );
 
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage(), e);
        }
    }
 
    public String verifyPayment(VerifyPaymentRequest request) {
 
        Payment payment = paymentRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new RuntimeException("Payment not found for razorpayOrderId=" + request.getRazorpayOrderId()));
 
        try {
            // 1) Verify signature
            String payload = request.getRazorpayOrderId() + "|" + request.getRazorpayPaymentId();
            String generatedSignature = HmacUtils.hmacSha256Hex(razorpaySecret, payload);
 
            if (!generatedSignature.equals(request.getSignature())) {
                // FAIL
                payment.setStatus("FAILED");
                payment.setUpdatedAt(LocalDateTime.now());
                paymentRepository.save(payment);
 
                // 2) Send Kafka event to order-service
                paymentProducer.sendPaymentEvent(
                        new PaymentCompletedEvent(payment.getOrderId(), "FAILED")
                );
 
                throw new RuntimeException("Invalid Razorpay signature. Payment verification failed.");
            }
 
            // SUCCESS
            payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
            payment.setStatus("SUCCESS");
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
 
            // 2) Send Kafka event to order-service
            paymentProducer.sendPaymentEvent(
                    new PaymentCompletedEvent(payment.getOrderId(), "SUCCESS")
            );
 
            // 3) OPTIONAL: Send email after success
            // (remove this block if you don't want email in payment-service)
            try {
                String email = userRestClient.fetchUserEmail(payment.getUserId()); // RestTemplate call inside
                if (email != null && !email.isBlank()) {
                    emailService.sendPaymentSuccess(email, payment.getOrderId(), payment.getAmount());
                    System.out.println("📧 Payment success mail sent to: " + email);
                } else {
                    System.out.println("⚠ User email not found for userId=" + payment.getUserId());
                }
            } catch (Exception ex) {
                System.err.println("❌ Email sending failed: " + ex.getMessage());
                ex.printStackTrace();
            }
 
            return "Payment verified successfully";
 
        } catch (RuntimeException ex) {
            // already handled, just rethrow
            throw ex;
        } catch (Exception ex) {
            // unexpected error -> mark failed + publish failed event (important!)
            payment.setStatus("FAILED");
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
 
            paymentProducer.sendPaymentEvent(
                    new PaymentCompletedEvent(payment.getOrderId(), "FAILED")
            );
 
            throw new RuntimeException("Payment verification error: " + ex.getMessage(), ex);
        }
    }
    
}


 

