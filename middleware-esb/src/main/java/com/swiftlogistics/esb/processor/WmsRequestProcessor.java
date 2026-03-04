package com.swiftlogistics.esb.processor;

import com.swiftlogistics.esb.model.OrderRequest;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import org.springframework.beans.factory.annotation.Value;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

@Component
public class WmsRequestProcessor implements Processor {

    @Value("${swiftlogistics.wms.host}")
    private String wmsHost;

    @Value("${swiftlogistics.wms.port}")
    private int wmsPort;

    @Override
    public void process(Exchange exchange) throws Exception {
        OrderRequest request = exchange.getProperty("OriginalOrderRequest", OrderRequest.class);

        String command = "PACKAGE:" + request.getOrderId() + "\n";

        try (Socket socket = new Socket(wmsHost, wmsPort);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            out.print(command);
            out.flush();
            String response = in.readLine();

            if (response != null && response.startsWith("OK|")) {
                exchange.setProperty("wmsTrackingId", response.split("\\|")[1]);
            } else {
                throw new RuntimeException("Invalid response from Mock WMS");
            }
        } catch (Exception e) {
            throw new RuntimeException("Mock WMS Failure: " + e.getMessage(), e);
        }
    }
}
