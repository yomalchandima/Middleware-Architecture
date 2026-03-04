package com.swiftlogistics.esb.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @Column(name = "order_id")
    private String orderId;

    private String clientName;
    private String clientEmail;
    private String deliveryAddress;
    private int packageCount;
    private double totalWeightKg;

    private String status;
    private String cmsReference;
    private String rosRouteId;
    private String wmsTrackingId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Order() {
    }

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCmsReference() {
        return cmsReference;
    }

    public void setCmsReference(String cmsReference) {
        this.cmsReference = cmsReference;
    }

    public String getRosRouteId() {
        return rosRouteId;
    }

    public void setRosRouteId(String rosRouteId) {
        this.rosRouteId = rosRouteId;
    }

    public String getWmsTrackingId() {
        return wmsTrackingId;
    }

    public void setWmsTrackingId(String wmsTrackingId) {
        this.wmsTrackingId = wmsTrackingId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
