package com.swiftlogistics.esb.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TrackingBroadcaster {

    private static final Logger log = LoggerFactory.getLogger(TrackingBroadcaster.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Value("${swiftlogistics.websocket.topic}")
    private String websocketTopic;

    @RabbitListener(queues = "${swiftlogistics.rabbitmq.queue}")
    public void receiveTrackingUpdate(String trackingEvent) {
        log.info("[ESB] Received tracking update from RabbitMQ: {}", trackingEvent);
        messagingTemplate.convertAndSend(websocketTopic, trackingEvent);
        log.info("[ESB] Broadcasted update to WebSocket clients on {}", websocketTopic);
    }
}
