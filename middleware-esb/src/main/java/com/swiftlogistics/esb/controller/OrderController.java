package com.swiftlogistics.esb.controller;

import com.swiftlogistics.esb.model.OrderRequest;
import com.swiftlogistics.esb.model.OrderResponse;
import org.apache.camel.ProducerTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST entry-point for the SwiftLogistics ESB.
 * Receives POST /api/orders from the API Gateway / Next.js proxy
 * and delegates the payload to the Apache Camel processing route.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private ProducerTemplate producerTemplate;

    /**
     * Accept a new delivery order, validate it, and hand it off to Camel.
     *
     * @param orderRequest the incoming JSON order payload
     * @return the processing result from the Camel route
     */
    @PostMapping
    public ResponseEntity<OrderResponse> submitOrder(@RequestBody OrderRequest orderRequest) {
        try {
            OrderResponse response = producerTemplate.requestBody(
                    "direct:processOrder", orderRequest, OrderResponse.class);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            OrderResponse error = new OrderResponse();
            error.setStatus("FAILED");
            error.setMessage("Order processing failed: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * Get the status of an existing order by its ID.
     *
     * @param orderId the order ID to look up
     * @return the current status from the Camel status route
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderStatus(@PathVariable String orderId) {
        try {
            OrderResponse response = producerTemplate.requestBody(
                    "direct:getOrderStatus", orderId, OrderResponse.class);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            OrderResponse error = new OrderResponse();
            error.setStatus("NOT_FOUND");
            error.setMessage("Order not found: " + orderId);
            return ResponseEntity.status(404).body(error);
        }
    }
}
