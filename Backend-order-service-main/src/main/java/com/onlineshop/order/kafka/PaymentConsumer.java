package com.onlineshop.order.kafka;
 
import com.onlineshop.order.constant.OrderStatus;
import com.onlineshop.order.event.PaymentCompletedEvent;
import com.onlineshop.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
 
@Component
@RequiredArgsConstructor
public class PaymentConsumer {
 
    private final OrderService orderService;
 
    @KafkaListener(topics = "payment.completed", groupId = "order-service-group")
    public void consumePayment(PaymentCompletedEvent event) {
 
        System.out.println("✅ Order-service received payment event for orderId=" + event.getOrderId());
 
        if ("SUCCESS".equalsIgnoreCase(event.getPaymentStatus())) {
            orderService.updatePaymentStatus(event.getOrderId(), "PAID");   // paymentStatus is String in Order table
            orderService.updateOrderStatus(event.getOrderId(), OrderStatus.APPROVED); // enum value exists
        } else {
            orderService.updatePaymentStatus(event.getOrderId(), "FAILED");
            orderService.updateOrderStatus(event.getOrderId(), OrderStatus.CANCELLED);
        }
    }
}
 