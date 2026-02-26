//package com.onlineshop.order.event;
//
//
//
//import java.time.LocalDateTime;
// 
//public class OrderPlaceEvent {
// 
//    private Long orderId;
//    private String email;
//    private Double amount;
//    private LocalDateTime orderTime;
// 
//    public OrderPlaceEvent() {}
// 
//    public OrderPlaceEvent(Long orderId, String email, Double amount, LocalDateTime orderTime) {
//        this.orderId = orderId;
//        this.email = email;
//        this.amount = amount;
//        this.orderTime = orderTime;
//    }
// 
//    public Long getOrderId() { return orderId; }
//    public void setOrderId(Long orderId) { this.orderId = orderId; }
// 
//    public String getEmail() { return email; }
//    public void setEmail(String email) { this.email = email; }
// 
//    public Double getAmount() { return amount; }
//    public void setAmount(Double amount) { this.amount = amount; }
// 
//    public LocalDateTime getOrderTime() { return orderTime; }
//    public void setOrderTime(LocalDateTime orderTime) { this.orderTime = orderTime; }
//}
// 

package com.onlineshop.order.event;
 
import java.time.LocalDateTime;
 
public class OrderPlaceEvent {
 
    private Long orderId;
    private Long userId;
    private Double totalAmount;
    private LocalDateTime orderTime;
 
    // ✅ Constructor matching your service call
    public OrderPlaceEvent(Long orderId,
                           Long userId,
                           Double totalAmount,
                           LocalDateTime orderTime) {
        this.orderId = orderId;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.orderTime = orderTime;
    }
 
    // ✅ Default constructor (Required for Kafka JSON)
    public OrderPlaceEvent() {}
 
    // Getters and Setters
 
    public Long getOrderId() {
        return orderId;
    }
 
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
 
    public Long getUserId() {
        return userId;
    }
 
    public void setUserId(Long userId) {
        this.userId = userId;
    }
 
    public Double getTotalAmount() {
        return totalAmount;
    }
 
    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }
 
    public LocalDateTime getOrderTime() {
        return orderTime;
    }
 
    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }
}
 