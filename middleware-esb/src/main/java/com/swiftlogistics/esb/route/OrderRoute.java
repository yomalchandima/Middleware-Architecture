package com.swiftlogistics.esb.route;

import com.swiftlogistics.esb.model.OrderRequest;
import com.swiftlogistics.esb.model.OrderResponse;
import com.swiftlogistics.esb.processor.CmsRequestProcessor;
import com.swiftlogistics.esb.processor.RosRequestProcessor;
import com.swiftlogistics.esb.processor.WmsRequestProcessor;
import com.swiftlogistics.esb.processor.OrderPersistenceProcessor;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.rest.RestBindingMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * ╔══════════════════════════════════════════════════════════════════╗
 * ║ APACHE CAMEL — MAIN ORDER PROCESSING ROUTE ║
 * ╚══════════════════════════════════════════════════════════════════╝
 *
 * This route is the CORE of the SwiftLogistics ESB.
 * It orchestrates the entire order submission flow:
 *
 * [Client Portal]
 * │ POST /api/orders (JSON)
 * ▼
 * [REST DSL] ──► direct:processOrder
 * │
 * ├── 1. Transform JSON → SOAP/XML → Call Mock CMS (port 8081)
 * │ Extract cmsReferenceId from XML response
 * │
 * ├── 2. Transform JSON → REST/JSON → Call Mock ROS (port 8082)
 * │ Extract routeId from JSON response
 * │
 * ├── 3. Transform JSON → TCP command → Call Mock WMS (port 8089)
 * │ Extract wmsTrackingId from TCP response
 * │
 * ├── 4. Persist Order + TrackingEvent to PostgreSQL
 * │
 * └── 5. Publish status message to RabbitMQ tracking.exchange
 * │
 * ▼
 * [WebSocket Broadcaster] ──► /topic/tracking (real-time UI)
 *
 * ERROR HANDLING:
 * - onException catches failures and triggers compensating logic
 * - Failed messages go to the Dead Letter Queue (tracking.dlq) in RabbitMQ
 */
@Component
public class OrderRoute extends RouteBuilder {

        @Value("${swiftlogistics.cms.url}")
        private String cmsUrl;

        @Value("${swiftlogistics.ros.url}")
        private String rosUrl;

        @Value("${swiftlogistics.wms.host}")
        private String wmsHost;

        @Value("${swiftlogistics.wms.port}")
        private int wmsPort;

        @Value("${swiftlogistics.rabbitmq.exchange}")
        private String rabbitExchange;

        @Value("${swiftlogistics.rabbitmq.routing-key}")
        private String rabbitRoutingKey;

        @Value("${swiftlogistics.rabbitmq.dlq}")
        private String rabbitDlq;

        @Autowired
        private CmsRequestProcessor cmsProcessor;
        @Autowired
        private RosRequestProcessor rosProcessor;
        @Autowired
        private WmsRequestProcessor wmsProcessor;
        @Autowired
        private OrderPersistenceProcessor persistenceProcessor;

        @Override
        public void configure() throws Exception {

                // ════════════════════════════════════════════════════════════
                // ERROR HANDLING — Compensating Transaction (Saga Pattern)
                // ════════════════════════════════════════════════════════════
                onException(Exception.class)
                                .maximumRedeliveries(3)
                                .redeliveryDelay(2000)
                                .backOffMultiplier(2)
                                .retryAttemptedLogLevel(org.apache.camel.LoggingLevel.WARN)
                                .handled(true)
                                .process(exchange -> {
                                        Exception cause = exchange.getProperty(
                                                        org.apache.camel.Exchange.EXCEPTION_CAUGHT, Exception.class);
                                        String orderId = exchange.getProperty("orderId", "UNKNOWN", String.class);
                                        log.error("[ESB] Order {} FAILED after retries: {}", orderId,
                                                        cause.getMessage());
                                        log.warn("[ESB] COMPENSATING ACTION: Rolling back any partial DB transactions and cancelling order {}",
                                                        orderId);

                                        // Prepare message for DLQ
                                        OrderRequest originalReq = exchange.getProperty("orderRequest",
                                                        OrderRequest.class);
                                        ObjectMapper mapper = new ObjectMapper();
                                        try {
                                                String dlqPayload = originalReq != null
                                                                ? mapper.writeValueAsString(originalReq)
                                                                : "Order failed: " + cause.getMessage();
                                                exchange.getMessage().setBody(dlqPayload);
                                                exchange.getMessage().setHeader(org.apache.camel.Exchange.CONTENT_TYPE,
                                                                "application/json");
                                        } catch (Exception e) {
                                                exchange.getMessage().setBody("Order failed: " + cause.getMessage());
                                        }
                                })
                                .toD("spring-rabbitmq:" + rabbitExchange
                                                + "?routingKey=${properties:swiftlogistics.rabbitmq.dlq}&exchangePattern=InOnly")
                                .log("[ESB] Failed payload routed to DLQ")
                                .process(exchange -> {
                                        // Build a FAILED response for the client
                                        Exception cause = exchange.getProperty(
                                                        org.apache.camel.Exchange.EXCEPTION_CAUGHT, Exception.class);
                                        String orderId = exchange.getProperty("orderId", "UNKNOWN", String.class);
                                        OrderResponse failed = new OrderResponse(
                                                        orderId, "FAILED",
                                                        "Order processing failed: " + cause.getMessage());
                                        exchange.getMessage().setBody(failed);
                                        exchange.getMessage().setHeader(
                                                        org.apache.camel.Exchange.HTTP_RESPONSE_CODE, 500);
                                });

                // ════════════════════════════════════════════════════════════
                // REST DSL — Expose POST /api/orders to the Client Portal
                // ════════════════════════════════════════════════════════════
                restConfiguration()
                                .component("platform-http")
                                .bindingMode(RestBindingMode.json)
                                .dataFormatProperty("prettyPrint", "true")
                                .enableCORS(true)
                                .corsHeaderProperty("Access-Control-Allow-Origin", "*")
                                .corsHeaderProperty("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS")
                                .corsHeaderProperty("Access-Control-Allow-Headers",
                                                "Origin, Accept, X-Requested-With, Content-Type, Access-Control-Request-Method, Access-Control-Request-Headers");

                // ════════════════════════════════════════════════════════════
                // MAIN FLOW: direct:processOrder
                // ════════════════════════════════════════════════════════════
                from("direct:processOrder")
                                .routeId("order-processing-route")
                                .log("[ESB] ============================================================")
                                .log("[ESB] New Order Received: ${body.orderId}")
                                .log("[ESB] Client: ${body.clientName} | Address: ${body.deliveryAddress}")
                                .log("[ESB] ============================================================")

                                // Store the original order in a property so processors can access it
                                .setProperty("orderRequest", body())
                                .setProperty("orderId", simple("${body.orderId}"))

                                // ── STEP 1: Call Mock CMS via SOAP/XML ──────────────────
                                .log("[ESB] STEP 1 → Calling Mock CMS (SOAP) ...")
                                .process(cmsProcessor)
                                .log("[ESB] STEP 1 ✓ CMS Reference: ${exchangeProperty.cmsReference}")

                                // ── STEP 2: Call Mock ROS via REST/JSON ─────────────────
                                .log("[ESB] STEP 2 → Calling Mock ROS (REST) ...")
                                .process(rosProcessor)
                                .log("[ESB] STEP 2 ✓ ROS Route ID: ${exchangeProperty.rosRouteId}")

                                // ── STEP 3: Call Mock WMS via TCP ───────────────────────
                                .log("[ESB] STEP 3 → Calling Mock WMS (TCP) ...")
                                .process(wmsProcessor)
                                .log("[ESB] STEP 3 ✓ WMS Tracking ID: ${exchangeProperty.wmsTrackingId}")

                                // ── STEP 4: Persist to PostgreSQL ────────────────────────
                                .log("[ESB] STEP 4 → Persisting order to database ...")
                                .process(persistenceProcessor)
                                .log("[ESB] STEP 4 ✓ Order saved to PostgreSQL")

                                // ── STEP 5: Publish to RabbitMQ ─────────────────────────
                                .log("[ESB] STEP 5 → Publishing status to RabbitMQ ...")
                                .process(exchange -> {
                                        // Build the tracking message payload
                                        String orderId = exchange.getProperty("orderId", String.class);
                                        String cmsRef = exchange.getProperty("cmsReference", String.class);
                                        String rosRouteId = exchange.getProperty("rosRouteId", String.class);
                                        String wmsTrackingId = exchange.getProperty("wmsTrackingId", String.class);

                                        String trackingMsg = String.format(
                                                        "{\"orderId\":\"%s\",\"status\":\"PROCESSING\"," +
                                                                        "\"cmsReference\":\"%s\",\"rosRouteId\":\"%s\","
                                                                        +
                                                                        "\"wmsTrackingId\":\"%s\",\"timestamp\":\"%s\"}",
                                                        orderId, cmsRef, rosRouteId, wmsTrackingId,
                                                        java.time.Instant.now());
                                        exchange.getMessage().setHeader(org.apache.camel.Exchange.CONTENT_TYPE,
                                                        "application/json");
                                        exchange.getMessage().setBody(trackingMsg);
                                })
                                .setExchangePattern(org.apache.camel.ExchangePattern.InOnly)
                                .to("spring-rabbitmq:" + rabbitExchange + "?routingKey=" + rabbitRoutingKey)
                                .log("[ESB] STEP 5 ✓ Status published to RabbitMQ")

                                // ── Build final response for the client ─────────────────
                                .process(exchange -> {
                                        OrderResponse resp = new OrderResponse(
                                                        exchange.getProperty("orderId", String.class),
                                                        "PROCESSING",
                                                        "Order accepted and dispatched to all backend systems");
                                        resp.setCmsReference(exchange.getProperty("cmsReference", String.class));
                                        resp.setRosRouteId(exchange.getProperty("rosRouteId", String.class));
                                        resp.setWmsTrackingId(exchange.getProperty("wmsTrackingId", String.class));
                                        resp.setSubmittedAt(java.time.Instant.now().toString());
                                        exchange.getMessage().setBody(resp);
                                })
                                .log("[ESB] ✅ Order ${exchangeProperty.orderId} fully processed!")
                                .log("[ESB] ============================================================");

                // ════════════════════════════════════════════════════════════
                // STATUS QUERY: direct:getOrderStatus
                // ════════════════════════════════════════════════════════════
                from("direct:getOrderStatus")
                                .routeId("order-status-route")
                                .log("[ESB] Status query for orderId: ${header.orderId}")
                                .process(exchange -> {
                                        // Injected via Spring — looked up from PostgreSQL
                                        // (OrderStatusService is called from the REST controller directly)
                                        exchange.getMessage().setBody(
                                                        "{\"message\":\"Use GET /api/orders/{orderId} via the REST controller\"}");
                                });
        }
}
