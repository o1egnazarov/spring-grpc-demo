package ru.noleg.orderservice.model;

import java.util.List;
import java.util.UUID;

public class Order {
    private String orderId;
    private String userId;
    private String address;
    private List<String> items;
    private String assignedCourierId;

    public Order() {

    }

    public Order(String orderId, String userId, String address, List<String> items, String assignedCourierId) {
        this.orderId = orderId;
        this.userId = userId;
        this.address = address;
        this.items = items;
        this.assignedCourierId = assignedCourierId;
    }

    public static Order create(String userId, String address, List<String> items, String courierId) {
        return new Order(UUID.randomUUID().toString(), userId, address, items, courierId);
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<String> getItems() {
        return items;
    }

    public void setItems(List<String> items) {
        this.items = items;
    }

    public String getAssignedCourierId() {
        return assignedCourierId;
    }

    public void setAssignedCourierId(String assignedCourierId) {
        this.assignedCourierId = assignedCourierId;
    }
}