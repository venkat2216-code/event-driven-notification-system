package com.notification.service.consumer;

import com.notification.producer.dto.NotificationEventRequest;
import com.notification.service.service.NotificationProcessingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventConsumer {
    private final NotificationProcessingService processingService;

    public NotificationEventConsumer(NotificationProcessingService processingService) {
        this.processingService = processingService;
    }

    @KafkaListener(topics = "notification-events", groupId = "notification-service-group")
    public void consume(NotificationEventRequest event) {
        processingService.process(event);
    }
}
