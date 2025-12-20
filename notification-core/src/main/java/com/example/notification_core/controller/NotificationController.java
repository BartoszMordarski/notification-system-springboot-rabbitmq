package com.example.notification_core.controller;

import com.example.notification_core.dto.CreateNotificationRequest;
import com.example.notification_core.dto.NotificationResponse;
import com.example.notification_core.entity.Notification;
import com.example.notification_core.entity.enums.NotificationStatus;
import com.example.notification_core.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(
            @Valid @RequestBody CreateNotificationRequest request) {
        Notification notification = notificationService.createNotification(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(NotificationResponse.fromEntity(notification));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotification(@PathVariable Long id) {
        return notificationService.getNotification(id)
                .map(n -> ResponseEntity.ok(NotificationResponse.fromEntity(n)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAllNotifications(
            @RequestParam(required = false) NotificationStatus status,
            @RequestParam(required = false) String recipient) {

        List<Notification> notifications;

        if (status != null) {
            notifications = notificationService.getNotificationsByStatus(status);
        } else if (recipient != null) {
            notifications = notificationService.getNotificationsByRecipient(recipient);
        } else {
            notifications = notificationService.getAllNotifications();
        }

        List<NotificationResponse> responses = notifications.stream()
                .map(NotificationResponse::fromEntity)
                .toList();

        return ResponseEntity.ok(responses);
    }
}
