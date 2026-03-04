package com.swiftlogistics.cms.endpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.time.Instant;
import java.util.UUID;

/**
 * SOAP Endpoint for the Mock CMS.
 *
 * Handles the 'submitOrderRequest' operation.
 * It simulates the legacy CMS accepting a new order, logging it,
 * and returning a static confirmation XML response.
 *
 * Accessible via SOAP at:
 * POST http://localhost:8081/ws
 * WSDL: http://localhost:8081/ws/orders.wsdl
 */
@Endpoint
public class OrderEndpoint {

    private static final Logger log = LoggerFactory.getLogger(OrderEndpoint.class);
    private static final String NAMESPACE_URI = "http://swiftlogistics.com/cms";

    /**
     * Handles the SOAP submitOrderRequest.
     *
     * @param requestElement the incoming XML <submitOrderRequest> element
     * @return the XML <submitOrderResponse> element
     */
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "submitOrderRequest")
    @ResponsePayload
    public Element handleSubmitOrder(@RequestPayload Element requestElement) throws Exception {

        // --- Extract fields from the incoming XML ---
        String orderId = getTextContent(requestElement, "orderId");
        String clientName = getTextContent(requestElement, "clientName");
        String clientEmail = getTextContent(requestElement, "clientEmail");
        String deliveryAddr = getTextContent(requestElement, "deliveryAddress");
        String packageCount = getTextContent(requestElement, "packageCount");
        String totalWeight = getTextContent(requestElement, "totalWeight");

        // --- Log the received order (simulates CMS intake) ---
        log.info("=======================================================");
        log.info("[CMS] New SOAP Order Received");
        log.info("[CMS]   Order ID       : {}", orderId);
        log.info("[CMS]   Client Name    : {}", clientName);
        log.info("[CMS]   Client Email   : {}", clientEmail);
        log.info("[CMS]   Delivery Addr  : {}", deliveryAddr);
        log.info("[CMS]   Package Count  : {}", packageCount);
        log.info("[CMS]   Total Weight   : {} kg", totalWeight);
        log.info("=======================================================");

        // --- Generate a CMS reference ID ---
        String cmsReference = "CMS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String receivedAt = Instant.now().toString();

        log.info("[CMS] Order ACCEPTED. CMS Reference: {}", cmsReference);

        // --- Build the XML response ---
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.newDocument();

        Element response = doc.createElementNS(NAMESPACE_URI, "submitOrderResponse");

        appendTextElement(doc, response, "cmsReferenceId", cmsReference);
        appendTextElement(doc, response, "status", "ACCEPTED");
        appendTextElement(doc, response, "message",
                "Order " + orderId + " successfully registered in CMS. Reference: " + cmsReference);
        appendTextElement(doc, response, "receivedAt", receivedAt);

        return response;
    }

    // -----------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------

    /**
     * Safely reads the text content of a child element by tag name.
     */
    private String getTextContent(Element parent, String tagName) {
        var nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return "";
    }

    /**
     * Creates a child text element and appends it to the parent.
     */
    private void appendTextElement(Document doc, Element parent, String tagName, String value) {
        Element el = doc.createElementNS(NAMESPACE_URI, tagName);
        el.setTextContent(value);
        parent.appendChild(el);
    }
}
