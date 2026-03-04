package com.swiftlogistics.ros.model;

import java.util.List;

/**
 * Response payload returned by the Route Optimisation System.
 * Contains the optimised sequence of delivery stops with distance & time
 * estimates.
 */
public class RouteResponse {

    private String routeId;
    private String orderId;
    private String assignedVehicle;
    private List<RouteStop> optimisedRoute;
    private double totalDistanceKm;
    private int estimatedDurationMinutes;
    private String status;
    private String generatedAt;

    // ---- Constructors ----

    public RouteResponse() {
    }

    public RouteResponse(String routeId, String orderId, String assignedVehicle,
            List<RouteStop> optimisedRoute, double totalDistanceKm,
            int estimatedDurationMinutes, String status, String generatedAt) {
        this.routeId = routeId;
        this.orderId = orderId;
        this.assignedVehicle = assignedVehicle;
        this.optimisedRoute = optimisedRoute;
        this.totalDistanceKm = totalDistanceKm;
        this.estimatedDurationMinutes = estimatedDurationMinutes;
        this.status = status;
        this.generatedAt = generatedAt;
    }

    // ---- Inner class: a single stop on the route ----

    public static class RouteStop {
        private int stopSequence;
        private String address;
        private double distanceFromPreviousKm;
        private int estimatedMinutesFromPrevious;

        public RouteStop() {
        }

        public RouteStop(int stopSequence, String address,
                double distanceFromPreviousKm, int estimatedMinutesFromPrevious) {
            this.stopSequence = stopSequence;
            this.address = address;
            this.distanceFromPreviousKm = distanceFromPreviousKm;
            this.estimatedMinutesFromPrevious = estimatedMinutesFromPrevious;
        }

        public int getStopSequence() {
            return stopSequence;
        }

        public void setStopSequence(int stopSequence) {
            this.stopSequence = stopSequence;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public double getDistanceFromPreviousKm() {
            return distanceFromPreviousKm;
        }

        public void setDistanceFromPreviousKm(double distanceFromPreviousKm) {
            this.distanceFromPreviousKm = distanceFromPreviousKm;
        }

        public int getEstimatedMinutesFromPrevious() {
            return estimatedMinutesFromPrevious;
        }

        public void setEstimatedMinutesFromPrevious(int estimatedMinutesFromPrevious) {
            this.estimatedMinutesFromPrevious = estimatedMinutesFromPrevious;
        }
    }

    // ---- Getters & Setters ----

    public String getRouteId() {
        return routeId;
    }

    public void setRouteId(String routeId) {
        this.routeId = routeId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getAssignedVehicle() {
        return assignedVehicle;
    }

    public void setAssignedVehicle(String assignedVehicle) {
        this.assignedVehicle = assignedVehicle;
    }

    public List<RouteStop> getOptimisedRoute() {
        return optimisedRoute;
    }

    public void setOptimisedRoute(List<RouteStop> optimisedRoute) {
        this.optimisedRoute = optimisedRoute;
    }

    public double getTotalDistanceKm() {
        return totalDistanceKm;
    }

    public void setTotalDistanceKm(double totalDistanceKm) {
        this.totalDistanceKm = totalDistanceKm;
    }

    public int getEstimatedDurationMinutes() {
        return estimatedDurationMinutes;
    }

    public void setEstimatedDurationMinutes(int estimatedDurationMinutes) {
        this.estimatedDurationMinutes = estimatedDurationMinutes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(String generatedAt) {
        this.generatedAt = generatedAt;
    }
}
