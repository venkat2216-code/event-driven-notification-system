package com.notification.producer.controller;

import com.notification.producer.dto.NotificationEventRequest;
import com.notification.producer.service.EventPublisherService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
public class EventController {
    private final EventPublisherService publisherService;

    public EventController(EventPublisherService publisherService) {
        this.publisherService = publisherService;
    }

    @PostMapping
    public ResponseEntity<NotificationEventRequest> publish(@Valid @RequestBody NotificationEventRequest request) {
        return ResponseEntity.ok(publisherService.publish(request));
    }
}
