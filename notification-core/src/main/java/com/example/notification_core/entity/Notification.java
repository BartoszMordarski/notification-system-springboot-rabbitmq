package com.example.notification_core.entity;

import com.example.notification_core.entity.enums.NotificationChannel;
import com.example.notification_core.entity.enums.NotificationPriority;
import com.example.notification_core.entity.enums.NotificationStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Data
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationChannel channel;

    @Column(nullable = false, length = 1000)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationPriority priority = NotificationPriority.LOW;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status = NotificationStatus.PENDING;

    @Column(nullable = false)
    private String timezone = "UTC";

    @Column(nullable = false)
    private Instant scheduledAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant sentAt;

    @Column(nullable = false)
    private int retryCount = 0;

    // Quartz job identifier - do anulowania
    private String quartzJobId;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
