package com.swiftlogistics.ros.model;

import java.util.List;

public class RouteRequest {
    private String orderId;
    private List<String> deliveryAddresses;
    private List<String> availableVehicles;

    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public List<String> getDeliveryAddresses() {
        return deliveryAddresses;
    }

    public void setDeliveryAddresses(List<String> deliveryAddresses) {
        this.deliveryAddresses = deliveryAddresses;
    }

    public List<String> getAvailableVehicles() {
        return availableVehicles;
    }

    public void setAvailableVehicles(List<String> availableVehicles) {
        this.availableVehicles = availableVehicles;
    }
}
