package com.swiftlogistics.esb.model;

public class OrderResponse {
    private String orderId;
    private String status;
    private String message;
    private String cmsReference;
    private String rosRouteId;
    private String wmsTrackingId;
    private String submittedAt;

    public OrderResponse() {
    }

    public OrderResponse(String orderId, String status, String message) {
        this.orderId = orderId;
        this.status = status;
        this.message = message;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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

    public String getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(String submittedAt) {
        this.submittedAt = submittedAt;
    }
}
