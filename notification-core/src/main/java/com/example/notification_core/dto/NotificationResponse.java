package com.example.notification_core.dto;

import com.example.notification_core.entity.Notification;
import com.example.notification_core.entity.enums.NotificationChannel;
import com.example.notification_core.entity.enums.NotificationPriority;
import com.example.notification_core.entity.enums.NotificationStatus;
import lombok.Data;

import java.time.Instant;

@Data
public class NotificationResponse {

    private Long id;
    private String recipient;
    private NotificationChannel channel;
    private String content;
    private NotificationPriority priority;
    private NotificationStatus status;
    private String timezone;
    private Instant scheduledAt;
    private Instant createdAt;
    private Instant sentAt;
    private int retryCount;

    public static NotificationResponse fromEntity(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setRecipient(notification.getRecipient());
        response.setChannel(notification.getChannel());
        response.setContent(notification.getContent());
        response.setPriority(notification.getPriority());
        response.setStatus(notification.getStatus());
        response.setTimezone(notification.getTimezone());
        response.setScheduledAt(notification.getScheduledAt());
        response.setCreatedAt(notification.getCreatedAt());
        response.setSentAt(notification.getSentAt());
        response.setRetryCount(notification.getRetryCount());
        return response;
    }
}
