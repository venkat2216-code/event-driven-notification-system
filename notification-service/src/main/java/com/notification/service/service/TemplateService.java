package com.notification.service.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TemplateService {
    public String render(String eventType, Map<String, Object> payload) {
        return switch (eventType) {
            case "ORDER_CREATED" -> "Your order " + payload.getOrDefault("orderId", "N/A") + " has been created successfully.";
            case "PAYMENT_CAPTURED" -> "Your payment of " + payload.getOrDefault("currency", "USD") + " " + payload.getOrDefault("amount", "0") + " was captured successfully.";
            case "PAYMENT_FAILED" -> "Your payment could not be processed. Please try again.";
            case "USER_REGISTERED" -> "Welcome! Your account has been created successfully.";
            default -> "You have a new notification.";
        };
    }
}
