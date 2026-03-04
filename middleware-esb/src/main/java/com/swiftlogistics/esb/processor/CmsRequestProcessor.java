package com.swiftlogistics.esb.processor;

import com.swiftlogistics.esb.model.OrderRequest;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

@Component
public class CmsRequestProcessor implements Processor {

    @Value("${swiftlogistics.cms.url}")
    private String cmsUrl;

    @Override
    public void process(Exchange exchange) throws Exception {
        OrderRequest request = exchange.getIn().getBody(OrderRequest.class);

        String xml = String.format(
                "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
                        "<SOAP-ENV:Header/>" +
                        "<SOAP-ENV:Body>" +
                        "<cms:submitOrderRequest xmlns:cms=\"http://swiftlogistics.com/cms\">" +
                        "<cms:orderId>%s</cms:orderId>" +
                        "<cms:clientName>%s</cms:clientName>" +
                        "<cms:clientEmail>%s</cms:clientEmail>" +
                        "<cms:deliveryAddress>%s</cms:deliveryAddress>" +
                        "<cms:packageCount>%d</cms:packageCount>" +
                        "<cms:totalWeight>%f</cms:totalWeight>" +
                        "</cms:submitOrderRequest>" +
                        "</SOAP-ENV:Body>" +
                        "</SOAP-ENV:Envelope>",
                request.getOrderId(),
                request.getClientName(),
                request.getClientEmail(),
                request.getDeliveryAddress(),
                request.getPackageCount(),
                request.getTotalWeightKg());

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_XML);
        HttpEntity<String> reqEntity = new HttpEntity<>(xml, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(cmsUrl, reqEntity, String.class);
            String resBody = response.getBody();
            if (resBody != null && resBody.contains("cmsReferenceId>")) {
                String cmsRef = resBody.split("cmsReferenceId>")[1].split("</")[0];
                exchange.setProperty("cmsReference", cmsRef);
            } else {
                throw new RuntimeException("Invalid response from Mock CMS");
            }
        } catch (Exception e) {
            throw new RuntimeException("Mock CMS Failure: " + e.getMessage(), e);
        }

        exchange.setProperty("OriginalOrderRequest", request);
    }
}
