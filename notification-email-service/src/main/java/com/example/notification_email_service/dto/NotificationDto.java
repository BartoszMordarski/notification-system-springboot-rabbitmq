package com.example.notification_email_service.dto;

import lombok.Data;

@Data
public class NotificationDto {

    private Long id;
    private String recipient;
    private String channel;
    private String content;
    private String priority;
}
