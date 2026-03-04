package com.swiftlogistics.esb.processor;

import com.swiftlogistics.esb.model.OrderRequest;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestTemplate;

@Component
public class RosRequestProcessor implements Processor {

    @Value("${swiftlogistics.ros.url}")
    private String rosUrl;

    @Override
    public void process(Exchange exchange) throws Exception {
        OrderRequest request = exchange.getProperty("OriginalOrderRequest", OrderRequest.class);

        Map<String, Object> rosRequest = new HashMap<>();
        rosRequest.put("orderId", request.getOrderId());
        rosRequest.put("deliveryAddresses", Collections.singletonList(request.getDeliveryAddress()));
        rosRequest.put("availableVehicles", request.getAvailableVehicles() != null ? request.getAvailableVehicles()
                : Collections.singletonList("VH-001"));

        RestTemplate restTemplate = new RestTemplate();
        Map<?, ?> response = restTemplate.postForObject(rosUrl, rosRequest, Map.class);
        if (response != null && response.get("routeId") != null) {
            exchange.setProperty("rosRouteId", response.get("routeId").toString());
        } else {
            throw new RuntimeException("Invalid response from Mock ROS");
        }
    }
}
