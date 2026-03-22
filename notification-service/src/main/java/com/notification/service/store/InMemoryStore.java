package com.notification.service.store;

import com.notification.service.model.EventProcessingStatus;
import com.notification.service.model.Notification;
import com.notification.service.model.UserPreference;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryStore {
    private final Map<String, Notification> notifications = new ConcurrentHashMap<>();
    private final Map<String, List<Notification>> failedNotifications = new ConcurrentHashMap<>();
    private final Map<String, UserPreference> preferences = new ConcurrentHashMap<>();
    private final Map<String, EventProcessingStatus> statuses = new ConcurrentHashMap<>();

    public Map<String, Notification> notifications() { return notifications; }
    public Map<String, List<Notification>> failedNotifications() { return failedNotifications; }
    public Map<String, UserPreference> preferences() { return preferences; }
    public Map<String, EventProcessingStatus> statuses() { return statuses; }
}
