package com.swiftlogistics.esb.processor;

import com.swiftlogistics.esb.entity.Order;
import com.swiftlogistics.esb.entity.TrackingEvent;
import com.swiftlogistics.esb.model.OrderRequest;
import com.swiftlogistics.esb.model.OrderResponse;
import com.swiftlogistics.esb.repository.OrderRepository;
import com.swiftlogistics.esb.repository.TrackingEventRepository;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;

@Component
public class OrderPersistenceProcessor implements Processor {

    private static final Logger log = LoggerFactory.getLogger(OrderPersistenceProcessor.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private TrackingEventRepository trackingEventRepository;

    @Override
    public void process(Exchange exchange) throws Exception {
        OrderRequest request = exchange.getProperty("OriginalOrderRequest", OrderRequest.class);
        String cmsRef = exchange.getProperty("CmsReference", String.class);
        String rosRoute = exchange.getProperty("RosRouteId", String.class);
        String wmsTracking = exchange.getProperty("WmsTrackingId", String.class);

        log.info("[ESB] Persisting Order: {}", request.getOrderId());

        Order order = new Order();
        order.setOrderId(request.getOrderId());
        order.setClientName(request.getClientName());
        order.setClientEmail(request.getClientEmail());
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setPackageCount(request.getPackageCount());
        order.setTotalWeightKg(request.getTotalWeightKg());
        order.setStatus("PROCESSING");
        order.setCmsReference(cmsRef);
        order.setRosRouteId(rosRoute);
        order.setWmsTrackingId(wmsTracking);
        orderRepository.save(order);

        TrackingEvent event = new TrackingEvent();
        event.setOrderId(request.getOrderId());
        event.setStatus("PROCESSING");
        event.setDescription("Order received and processed by mock systems");
        event.setLocation("Processing Hub");
        event.setTimestamp(LocalDateTime.now());
        trackingEventRepository.save(event);

        OrderResponse response = new OrderResponse();
        response.setOrderId(order.getOrderId());
        response.setStatus(order.getStatus());
        response.setMessage("Order processed successfully");
        response.setCmsReference(cmsRef);
        response.setRosRouteId(rosRoute);
        response.setWmsTrackingId(wmsTracking);

        exchange.getIn().setBody(response);

        Map<String, Object> trackingMsg = new HashMap<>();
        trackingMsg.put("orderId", event.getOrderId());
        trackingMsg.put("status", event.getStatus());
        trackingMsg.put("description", event.getDescription());
        trackingMsg.put("location", event.getLocation());
        trackingMsg.put("timestamp", event.getTimestamp().toString());
        exchange.setProperty("TrackingMsg", trackingMsg);
    }
}
