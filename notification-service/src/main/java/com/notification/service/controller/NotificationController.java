package com.notification.service.controller;

import com.notification.service.model.EventProcessingStatus;
import com.notification.service.model.Notification;
import com.notification.service.model.UserPreference;
import com.notification.service.store.InMemoryStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class NotificationController {
    private final InMemoryStore store;

    public NotificationController(InMemoryStore store) {
        this.store = store;
    }

    @GetMapping("/notifications")
    public List<Notification> getAll() {
        return store.notifications().values().stream().toList();
    }

    @GetMapping("/notifications/{notificationId}")
    public ResponseEntity<Notification> getById(@PathVariable String notificationId) {
        Notification n = store.notifications().get(notificationId);
        return n == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(n);
    }

    @GetMapping("/notifications/user/{userId}")
    public List<Notification> getByUser(@PathVariable String userId) {
        return store.notifications().values().stream().filter(n -> userId.equals(n.getUserId())).toList();
    }

    @GetMapping("/notifications/event/{eventId}")
    public List<Notification> getByEvent(@PathVariable String eventId) {
        return store.notifications().values().stream().filter(n -> eventId.equals(n.getEventId())).toList();
    }

    @GetMapping("/notifications/failed")
    public List<Notification> getFailed() {
        return store.failedNotifications().values().stream().flatMap(List::stream).toList();
    }

    @GetMapping("/preferences/{userId}")
    public ResponseEntity<UserPreference> getPreference(@PathVariable String userId) {
        UserPreference p = store.preferences().get(userId);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    @PostMapping("/preferences")
    public UserPreference createPreference(@RequestBody UserPreference preference) {
        store.preferences().put(preference.getUserId(), preference);
        return preference;
    }

    @PutMapping("/preferences/{userId}")
    public UserPreference updatePreference(@PathVariable String userId, @RequestBody UserPreference preference) {
        preference.setUserId(userId);
        store.preferences().put(userId, preference);
        return preference;
    }

    @GetMapping("/processing-status/{eventId}")
    public ResponseEntity<EventProcessingStatus> getStatus(@PathVariable("eventId") String eventId) {
        EventProcessingStatus status = store.statuses().get(eventId);
        return status == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(status);
    }
}
