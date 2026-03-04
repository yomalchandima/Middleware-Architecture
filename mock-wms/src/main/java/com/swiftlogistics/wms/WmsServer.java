package com.swiftlogistics.wms;

import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WmsServer {
    private static final int PORT = 8089;
    private static final ExecutorService threadPool = Executors.newFixedThreadPool(10);

    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[WMS] TCP Server started on port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                threadPool.submit(() -> handleClient(clientSocket));
            }
        }
    }

    private static void handleClient(Socket clientSocket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

            String input = in.readLine();
            if (input != null) {
                System.out.println("[WMS] Received: " + input);
                String response = processCommand(input);
                out.println(response);
                System.out.println("[WMS] Responded: " + response);
            }
        } catch (IOException e) {
            System.err.println("[WMS] Socket error: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                // ignore
            }
        }
    }

    private static String processCommand(String command) {
        if (command.startsWith("PACKAGE:")) {
            String orderId = command.substring(8).trim();
            String trackingId = "WMS-" + System.currentTimeMillis();
            System.out.println("[WMS] Processing package for order: " + orderId);
            return "OK|" + trackingId + "|RECEIVED|" + LocalDateTime.now();
        } else if (command.startsWith("STATUS:")) {
            return "OK|IN_STORAGE";
        } else if (command.startsWith("LOADED:")) {
            return "OK|DISPATCH_SUCCESS";
        }
        return "ERROR|Unknown Command";
    }
}
