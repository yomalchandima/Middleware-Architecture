package com.swiftlogistics.ros.controller;

import com.swiftlogistics.ros.model.RouteRequest;
import com.swiftlogistics.ros.model.RouteResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class RouteController {

    private static final Logger log = LoggerFactory.getLogger(RouteController.class);

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok().body("{\"status\":\"UP\",\"service\":\"Mock ROS\"}");
    }

    @PostMapping("/optimize-route")
    public ResponseEntity<RouteResponse> optimizeRoute(@RequestBody RouteRequest request) {
        log.info("[ROS] Route Optimisation Request Received for Order: {}", request.getOrderId());

        RouteResponse response = new RouteResponse();
        String routeId = "R-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        response.setRouteId(routeId);
        response.setOrderId(request.getOrderId());
        response.setStatus("OPTIMIZED");
        response.setGeneratedAt(LocalDateTime.now().toString());
        response.setTotalDistanceKm(12.5 + (Math.random() * 50));
        response.setEstimatedDurationMinutes((int) (20 + (Math.random() * 100)));

        String assignedVehicle = (request.getAvailableVehicles() != null && !request.getAvailableVehicles().isEmpty())
                ? request.getAvailableVehicles().get(0)
                : "VH-DEFAULT";
        response.setAssignedVehicle(assignedVehicle);

        List<RouteResponse.RouteStop> stops = new ArrayList<>();
        int seq = 1;
        for (String addr : request.getDeliveryAddresses()) {
            stops.add(new RouteResponse.RouteStop(seq++, addr, 2.5, 10));
        }
        response.setOptimisedRoute(stops);

        log.info("[ROS] Route OPTIMISED: {} for Vehicle: {}", routeId, response.getAssignedVehicle());
        return ResponseEntity.ok(response);
    }
}
