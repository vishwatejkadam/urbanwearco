package com.onlineshop.order.dto;
public class CheckoutRequest {
    private String address;
    private String phoneNumber;
    private Double totalAmount; // ADD THIS!

    public CheckoutRequest() {}

    public CheckoutRequest(String address, String phoneNumber, Double totalAmount) {
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.totalAmount = totalAmount;
    }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }
}