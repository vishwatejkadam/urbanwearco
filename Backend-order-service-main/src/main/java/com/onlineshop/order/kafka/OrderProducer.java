package com.onlineshop.order.kafka;


import com.onlineshop.order.event.OrderPlaceEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
 
@Service
public class OrderProducer {
 
    private final KafkaTemplate<String, OrderPlaceEvent> kafkaTemplate;
 
    @Value("${spring.kafka.topic.order}")
    private String topic;
 
    public OrderProducer(KafkaTemplate<String, OrderPlaceEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
 
    public void sendOrderEvent(OrderPlaceEvent event) {
        kafkaTemplate.send(topic, event);
        System.out.println("Order Event Sent to Kafka: " + event.getOrderId());
    }
}
 