package com.onlineshop.order.dto;

import com.onlineshop.order.model.Order;
import com.onlineshop.order.model.OrderItem;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class OrderResponse {
    private Long orderId;
    private String status;
    private String paymentStatus;
    private String address;
    private String phoneNumber;
    private LocalDateTime createdAt;
    private List<OrderItemDto> items;
    private boolean canCancel;
    private boolean canReturn;
    private Double totalAmount; // ADD THIS FIELD

    public OrderResponse(Order order) {
        this.orderId = order.getOrderId();
        this.status = order.getStatus();
        this.paymentStatus = order.getPaymentStatus();
        this.address = order.getAddress();
        this.phoneNumber = order.getPhoneNumber();
        this.createdAt = order.getCreatedAt();
        this.items = order.getItems() != null ? order.getItems()
                .stream()
                .map(OrderItemDto::new)
                .collect(Collectors.toList()) : List.of();
        this.canCancel = !"DELIVERED".equalsIgnoreCase(status) && !"CANCELLED".equalsIgnoreCase(status);
        this.canReturn = "DELIVERED".equalsIgnoreCase(status);
        this.totalAmount = order.getTotalAmount(); // SET FROM ENTITY
    }

    // Getters and setters for all fields
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<OrderItemDto> getItems() { return items; }
    public void setItems(List<OrderItemDto> items) { this.items = items; }

    public boolean isCanCancel() { return canCancel; }
    public void setCanCancel(boolean canCancel) { this.canCancel = canCancel; }

    public boolean isCanReturn() { return canReturn; }
    public void setCanReturn(boolean canReturn) { this.canReturn = canReturn; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    // Inner DTO for items
    public static class OrderItemDto {
        private Long productId;
        private int quantity;
        private double price;

        public OrderItemDto(OrderItem item) {
            this.productId = item.getProductId();
            this.quantity = item.getQuantity();
            this.price = item.getPrice();
        }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
    }
}