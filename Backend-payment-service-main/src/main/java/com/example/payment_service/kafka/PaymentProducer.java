package com.example.payment_service.kafka;

import com.example.payment_service.event.PaymentCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
 
@Service
@RequiredArgsConstructor
public class PaymentProducer {
 
    private final KafkaTemplate<String, PaymentCompletedEvent> kafkaTemplate;
 
    @Value("${spring.kafka.topic.payment}")
    private String topic;
 
    public void sendPaymentEvent(PaymentCompletedEvent event) {
        kafkaTemplate.send(topic, String.valueOf(event.getOrderId()), event);
        System.out.println("✅ Payment event sent to Kafka for orderId=" + event.getOrderId());
    }
}
 