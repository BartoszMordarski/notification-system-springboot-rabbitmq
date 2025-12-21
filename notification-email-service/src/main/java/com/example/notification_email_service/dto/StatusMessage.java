package com.example.notification_email_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class StatusMessage {
    private Long id;
    private String status;
    private int retryCount;
}
