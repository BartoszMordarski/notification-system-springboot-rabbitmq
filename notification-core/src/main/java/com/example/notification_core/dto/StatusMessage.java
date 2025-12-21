package com.example.notification_core.dto;

import lombok.Data;

@Data
public class StatusMessage {
    private Long id;
    private String status;
    private int retryCount;
}
