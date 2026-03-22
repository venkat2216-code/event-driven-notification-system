package com.notification.service.service;

import com.notification.producer.dto.NotificationEventRequest;
import com.notification.service.model.EventProcessingStatus;
import com.notification.service.model.Notification;
import com.notification.service.model.UserPreference;
import com.notification.service.store.InMemoryStore;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class NotificationProcessingService {
    private final InMemoryStore store;
    private final TemplateService templateService;

    public NotificationProcessingService(InMemoryStore store, TemplateService templateService) {
        this.store = store;
        this.templateService = templateService;
    }

    public void process(NotificationEventRequest event) {
        updateStatus(event.getEventId(), "RECEIVED", "Event received");
        updateStatus(event.getEventId(), "PROCESSING", "Notification processing started");

        UserPreference pref = store.preferences().computeIfAbsent(event.getUserId(), id -> {
            UserPreference p = new UserPreference();
            p.setUserId(id);
            return p;
        });

        if (!channelAllowed(event.getChannel(), pref)) {
            updateStatus(event.getEventId(), "FAILED", "Channel disabled by user preference");
            Notification n = buildNotification(event, "FAILED", 0);
            n.setMessage("Notification skipped due to user preference.");
            store.notifications().put(n.getNotificationId(), n);
            store.failedNotifications().computeIfAbsent(event.getEventId(), k -> new ArrayList<>()).add(n);
            return;
        }

        Notification notification = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            notification = buildNotification(event, "PENDING", attempt);
            boolean success = simulateSend(event, attempt);
            if (success) {
                notification.setStatus("SENT");
                notification.setSentAt(LocalDateTime.now());
                store.notifications().put(notification.getNotificationId(), notification);
                updateStatus(event.getEventId(), "COMPLETED", "Notification sent successfully");
                return;
            }
        }

        if (notification != null) {
            notification.setStatus("FAILED");
            notification.setSentAt(LocalDateTime.now());
            store.notifications().put(notification.getNotificationId(), notification);
            store.failedNotifications().computeIfAbsent(event.getEventId(), k -> new ArrayList<>()).add(notification);
        }
        updateStatus(event.getEventId(), "FAILED", "Notification failed after 3 attempts");
    }

    private boolean channelAllowed(String channel, UserPreference pref) {
        return switch (channel) {
            case "EMAIL" -> pref.isEmailEnabled();
            case "SMS" -> pref.isSmsEnabled();
            case "IN_APP" -> pref.isInAppEnabled();
            default -> true;
        };
    }

    private boolean simulateSend(NotificationEventRequest event, int attempt) {
        Object fail = event.getPayload() == null ? null : event.getPayload().get("simulateFailure");
        if (Boolean.TRUE.equals(fail)) {
            return false;
        }
        Object amount = event.getPayload() == null ? null : event.getPayload().get("amount");
        if (amount instanceof Number n && n.doubleValue() > 10000) {
            return false;
        }
        return true;
    }

    private Notification buildNotification(NotificationEventRequest event, String status, int attempt) {
        Notification notification = new Notification();
        notification.setNotificationId(UUID.randomUUID().toString());
        notification.setEventId(event.getEventId());
        notification.setEventType(event.getEventType());
        notification.setUserId(event.getUserId());
        notification.setRecipient(event.getRecipient());
        notification.setChannel(event.getChannel());
        notification.setMessage(templateService.render(event.getEventType(), event.getPayload()));
        notification.setStatus(status);
        notification.setAttemptCount(attempt);
        return notification;
    }

    private void updateStatus(String eventId, String statusValue, String message) {
        EventProcessingStatus s = new EventProcessingStatus();
        s.setEventId(eventId);
        s.setStatus(statusValue);
        s.setMessage(message);
        s.setUpdatedAt(LocalDateTime.now());
        store.statuses().put(eventId, s);
    }
}
