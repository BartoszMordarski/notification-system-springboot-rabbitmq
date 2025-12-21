package com.example.notification_core.controller;

import com.example.notification_core.dto.CreateNotificationRequest;
import com.example.notification_core.dto.NotificationResponse;
import com.example.notification_core.entity.Notification;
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

    @PatchMapping("/cancel/{id}")
    public ResponseEntity<NotificationResponse> cancelNotification(@PathVariable Long id) {
        Notification cancelledNotification = notificationService.cancelNotification(id);
        return ResponseEntity.ok(NotificationResponse.fromEntity(cancelledNotification));
    }

    @PatchMapping("/forceSend/{id}")
    public ResponseEntity<NotificationResponse> forceSendNotification(@PathVariable Long id) {
        Notification forcedNotification = notificationService.forceSendNotification(id);
        return ResponseEntity.ok(NotificationResponse.fromEntity(forcedNotification));
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAllNotifications() {
        List<Notification> notifications = notificationService.getAllNotifications();

        List<NotificationResponse> responses = notifications.stream()
                .map(NotificationResponse::fromEntity)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAllNotifications() {
        notificationService.deleteAllNotifications();
        return ResponseEntity.noContent().build();
    }
}
