package com.example.notification_core.dto;

import com.example.notification_core.entity.enums.NotificationChannel;
import com.example.notification_core.entity.enums.NotificationPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.ZonedDateTime;

@Data
public class CreateNotificationRequest {

    @NotBlank(message = "Recipient is required")
    private String recipient;

    @NotNull(message = "Channel is required")
    private NotificationChannel channel;

    @NotBlank(message = "Content is required")
    private String content;

    private NotificationPriority priority = NotificationPriority.LOW;

    @NotBlank(message = "Timezone is required")
    private String timezone = "UTC";

    @NotNull(message = "Scheduled time is required")
    private ZonedDateTime scheduledAt;

}
