package com.swiftlogistics.esb.model;

import java.util.List;

public class OrderRequest {
    private String orderId;
    private String clientName;
    private String clientEmail;
    private String deliveryAddress;
    private int packageCount;
    private double totalWeightKg;
    private List<String> availableVehicles;

    public OrderRequest() {
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientEmail() {
        return clientEmail;
    }

    public void setClientEmail(String clientEmail) {
        this.clientEmail = clientEmail;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public int getPackageCount() {
        return packageCount;
    }

    public void setPackageCount(int packageCount) {
        this.packageCount = packageCount;
    }

    public double getTotalWeightKg() {
        return totalWeightKg;
    }

    public void setTotalWeightKg(double totalWeightKg) {
        this.totalWeightKg = totalWeightKg;
    }

    public List<String> getAvailableVehicles() {
        return availableVehicles;
    }

    public void setAvailableVehicles(List<String> availableVehicles) {
        this.availableVehicles = availableVehicles;
    }
}
