package com.notification.producer.service;

import com.notification.producer.dto.NotificationEventRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EventPublisherService {
    private static final String TOPIC = "notification-events";
    private final KafkaTemplate<String, NotificationEventRequest> kafkaTemplate;

    public EventPublisherService(KafkaTemplate<String, NotificationEventRequest> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public NotificationEventRequest publish(NotificationEventRequest request) {
        if (request.getCreatedAt() == null) {
            request.setCreatedAt(LocalDateTime.now());
        }
        kafkaTemplate.send(TOPIC, request.getEventId(), request);
        return request;
    }
}
