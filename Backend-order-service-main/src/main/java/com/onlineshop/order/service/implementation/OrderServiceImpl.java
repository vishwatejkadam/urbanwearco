//package com.onlineshop.order.service.implementation;
//
//
//import com.onlineshop.order.dto.CheckoutRequest;
//import com.onlineshop.order.model.*;
//import com.onlineshop.order.repository.OrderRepository;
//import com.onlineshop.order.repository.CartRepository;
//import com.onlineshop.order.service.OrderService;
//import com.onlineshop.order.constant.OrderStatus;
//import com.onlineshop.order.event.OrderPlaceEvent;
//import com.onlineshop.order.kafka.OrderProducer;
//import java.time.LocalDateTime;
// 
//
//import jakarta.transaction.Transactional;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class OrderServiceImpl implements OrderService {
//
//    @Autowired
//    private OrderRepository orderRepository;
//
//    @Autowired
//    private CartRepository cartRepository;
//
//    // Example price fetcher; replace with real product service call
//    private double fetchPrice(Long productId) {
//        return 10.0;
//    }
//
//    @Override
//    @Transactional
//    public Order placeOrder(Long userId, CheckoutRequest checkoutRequest) {
//        Cart cart = cartRepository.findByUserId(userId);
//        if (cart == null || cart.getItems().isEmpty())
//            throw new RuntimeException("Cart is empty");
//
//        Order order = new Order();
//        order.setUserId(userId);
//        order.setStatus(OrderStatus.PENDING.name());
//        order.setPaymentStatus("PENDING");
//        order.setCreatedAt(LocalDateTime.now());
//        order.setAddress(checkoutRequest.getAddress());
//        order.setPhoneNumber(checkoutRequest.getPhoneNumber());
//        order.setTotalAmount(checkoutRequest.getTotalAmount()); // Get total from frontend
//
//        List<OrderItem> orderItems = new ArrayList<>();
//        for (CartItem ci : cart.getItems()) {
//            OrderItem oi = new OrderItem();
//            oi.setProductId(ci.getProductId());
//            oi.setQuantity(ci.getQuantity());
//            oi.setPrice(0.0); // Price is irrelevant for your case
//            oi.setOrder(order);
//            orderItems.add(oi);
//        }
//        order.setItems(orderItems);
//
//        Order savedOrder = orderRepository.save(order);
//
//        cart.getItems().clear();
//        cartRepository.save(cart);
//
//        return savedOrder;
//    }
//
//    @Override
//    public Order getOrderById(Long orderId, Long userId) {
//        Order order = orderRepository.findById(orderId)
//            .orElseThrow(() -> new RuntimeException("Order not found"));
//        if (!order.getUserId().equals(userId))
//            throw new RuntimeException("Unauthorized access");
//        return order;
//    }
//    
//    @Override
//    public List<Order> getOrdersById(Long userId) {
//        return orderRepository.findByUserId(userId);
//    }
//
//    @Override
//    public Order updateOrderStatus(Long orderId, OrderStatus status) {
//        Order order = orderRepository.findById(orderId)
//            .orElseThrow(() -> new RuntimeException("Order not found"));
//        order.setStatus(status.name());
//        return orderRepository.save(order);
//    }
//
//    @Override
//    public Order cancelOrder(Long orderId, Long userId) {
//        Order order = getOrderById(orderId, userId);
//        if (order.getStatus().equals(OrderStatus.DELIVERED.name()))
//            throw new RuntimeException("Cannot cancel delivered order");
//        order.setStatus(OrderStatus.CANCELLED.name());
//        return orderRepository.save(order);
//    }
//
//    @Override
//    public void deleteOrder(Long orderId, Long userId) {
//        Order order = getOrderById(orderId, userId);
//        orderRepository.delete(order);
//    }
//}
package com.onlineshop.order.service.implementation;
 
import com.onlineshop.order.constant.OrderStatus;
import com.onlineshop.order.dto.CheckoutRequest;
import com.onlineshop.order.event.OrderPlaceEvent;
import com.onlineshop.order.kafka.OrderProducer;
import com.onlineshop.order.model.*;
import com.onlineshop.order.repository.CartRepository;
import com.onlineshop.order.repository.OrderRepository;
import com.onlineshop.order.service.OrderService;
import com.onlineshop.order.client.ProductClient;
import com.onlineshop.order.client.ProductResponse;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final OrderProducer orderProducer;
    private final ProductClient productClient;

    public OrderServiceImpl(OrderRepository orderRepository,
                            CartRepository cartRepository,
                            OrderProducer orderProducer,
                            ProductClient productClient) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.orderProducer = orderProducer;
        this.productClient = productClient;
    }
 
    @Override
    @Transactional
    public Order placeOrder(Long userId, CheckoutRequest checkoutRequest) {
 
        Cart cart = cartRepository.findByUserId(userId);
 
        if (cart == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
 
        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(OrderStatus.PENDING.name());
        order.setPaymentStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order.setAddress(checkoutRequest.getAddress());
        order.setPhoneNumber(checkoutRequest.getPhoneNumber());
        order.setTotalAmount(checkoutRequest.getTotalAmount());
 
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem ci : cart.getItems()) {
            // Fetch product details to get actual price
            ProductResponse product = productClient.getProductById(ci.getProductId());
            if (product == null) {
                throw new RuntimeException("Product not found: " + ci.getProductId());
            }
            
            OrderItem oi = new OrderItem();
            oi.setProductId(ci.getProductId());
            oi.setQuantity(ci.getQuantity());
            oi.setPrice(product.getPrice() != null ? product.getPrice() : 0.0); // Use actual product price
            oi.setOrder(order);
            orderItems.add(oi);
        }
 
        order.setItems(orderItems);
 
        // Save Order
        Order savedOrder = orderRepository.save(order);

        // Decrease inventory for each product
        for (OrderItem item : orderItems) {
            try {
                productClient.updateProductStock(item.getProductId(), item.getQuantity());
                System.out.println("Updated stock for product " + item.getProductId() + " (decreased by " + item.getQuantity() + ")");
            } catch (Exception e) {
                System.err.println("Failed to update stock for product " + item.getProductId() + ": " + e.getMessage());
                // Don't fail the order, just log the error
            }
        }

        // Clear Cart
        cart.getItems().clear();
        cartRepository.save(cart);

        // 🔥 SEND EVENT TO KAFKA
        System.out.println("=== Sending Kafka Event ===");
        OrderPlaceEvent event = new OrderPlaceEvent(
                savedOrder.getOrderId(),
                userId,
                savedOrder.getTotalAmount(),
                LocalDateTime.now()
        );
        System.out.println("Event created: " + event);
        orderProducer.sendOrderEvent(event);
        System.out.println("Event sent to Kafka successfully!");

        return savedOrder;
    }
 
    @Override
    public Order getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
 
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized access");
        }
 
        return order;
    }
 
    @Override
    @Transactional
    public List<Order> getOrdersById(Long userId) {
        try {
            List<Order> orders = orderRepository.findByUserId(userId);
            return orders != null ? orders : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error fetching orders for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    @Override
    @Transactional
    public List<Order> getAllOrders() {
        try {
            List<Order> orders = orderRepository.findAll();
            return orders != null ? orders : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error fetching all orders: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

 
    @Override
    public Order updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(status.name());
        return orderRepository.save(order);
    }

    @Override
    public Order updatePaymentStatus(Long orderId, String paymentStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setPaymentStatus(paymentStatus);
        return orderRepository.save(order);
    }
 
    @Override
    public Order cancelOrder(Long orderId, Long userId) {
        Order order = getOrderById(orderId, userId);
 
        if (order.getStatus().equals(OrderStatus.DELIVERED.name())) {
            throw new RuntimeException("Cannot cancel delivered order");
        }
 
        order.setStatus(OrderStatus.CANCELLED.name());
        return orderRepository.save(order);
    }
 
    @Override
    public void deleteOrder(Long orderId, Long userId) {
        Order order = getOrderById(orderId, userId);
        orderRepository.delete(order);
    }
}
 