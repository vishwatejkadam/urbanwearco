package com.onlineshop.order.controller;

import com.onlineshop.order.constant.OrderStatus;
import com.onlineshop.order.dto.CheckoutRequest;
import com.onlineshop.order.dto.OrderResponse;
import com.onlineshop.order.model.Order;
import com.onlineshop.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired; // Import for @Autowired
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    // Inject the service
    @Autowired
    private OrderService orderService;

    private Long getUserIdFromHeader(@RequestHeader("X-User-Id") String userIdHeader) {
        try {
            return Long.parseLong(userIdHeader);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @PostMapping("/place")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody CheckoutRequest checkoutRequest,
                                                    @RequestHeader("X-User-Id") String userIdHeader) {
        Long userId = getUserIdFromHeader(userIdHeader);
        if (userId == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Order order = orderService.placeOrder(userId, checkoutRequest);
        return new ResponseEntity<>(new OrderResponse(order), HttpStatus.CREATED);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long orderId,
                                                  @RequestHeader("X-User-Id") String userIdHeader) {
        Long userId = getUserIdFromHeader(userIdHeader);
        if (userId == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Order order = orderService.getOrderById(orderId, userId);
        return ResponseEntity.ok(new OrderResponse(order));
    }

    @GetMapping("/user")
    public ResponseEntity<?> getOrdersByUser(@RequestHeader("X-User-Id") String userIdHeader) {
        try {
            Long userId = getUserIdFromHeader(userIdHeader);
            System.out.println("Fetching orders for user ID: " + userId);
            
            if (userId == null) {
                System.err.println("User ID is null");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            List<Order> orders = orderService.getOrdersById(userId);
            System.out.println("Found " + (orders != null ? orders.size() : 0) + " orders for user " + userId);
            
            if (orders == null || orders.isEmpty()) {
                return ResponseEntity.ok(List.of());
            }
            
            List<OrderResponse> responses = new ArrayList<>();
            for (Order order : orders) {
                try {
                    responses.add(new OrderResponse(order));
                } catch (Exception e) {
                    System.err.println("Error mapping order " + order.getOrderId() + ": " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            System.err.println("Error in getOrdersByUser: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(List.of());
        }
    }
    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        try {
            List<Order> orders = orderService.getAllOrders();
            System.out.println("Found " + orders.size() + " orders");
            
            if (orders == null || orders.isEmpty()) {
                return ResponseEntity.ok(List.of());
            }
            
            List<OrderResponse> responses = new ArrayList<>();
            for (Order order : orders) {
                try {
                    responses.add(new OrderResponse(order));
                } catch (Exception e) {
                    System.err.println("Error mapping order " + order.getOrderId() + ": " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            System.err.println("Error in getAllOrders: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(List.of());
        }
    }


    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable Long orderId,
                                                           @RequestBody Map<String, String> statusUpdate) {
        try {
            String status = statusUpdate.get("status");
            if (status == null || status.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
            Order updatedOrder = orderService.updateOrderStatus(orderId, orderStatus);
            return ResponseEntity.ok(new OrderResponse(updatedOrder));
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid status value: " + e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            System.err.println("Error updating order status: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{orderId}/payment-status")
    public ResponseEntity<OrderResponse> updatePaymentStatus(@PathVariable Long orderId,
                                                             @RequestBody Map<String, String> statusUpdate) {
        try {
            String paymentStatus = statusUpdate.get("paymentStatus");
            if (paymentStatus == null || paymentStatus.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            Order updatedOrder = orderService.updatePaymentStatus(orderId, paymentStatus);
            return ResponseEntity.ok(new OrderResponse(updatedOrder));
        } catch (Exception e) {
            System.err.println("Error updating payment status: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long orderId,
                                            @RequestHeader("X-User-Id") String userIdHeader) {
        Long userId = getUserIdFromHeader(userIdHeader);
        if (userId == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        orderService.cancelOrder(orderId, userId);
        return ResponseEntity.ok().build();
    }
}