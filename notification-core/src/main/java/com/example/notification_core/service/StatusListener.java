package com.example.notification_core.service;

import com.example.notification_core.config.RabbitMQConfig;
import com.example.notification_core.dto.StatusMessage;
import com.example.notification_core.entity.enums.NotificationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class StatusListener {

    private static final Logger log = LoggerFactory.getLogger(StatusListener.class);

    private final NotificationService notificationService;

    public StatusListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = RabbitMQConfig.STATUS_QUEUE)
    public void handleStatus(StatusMessage message) {
        log.info("Otrzymano status update: id={}, status={}, retries={}", message.getId(), message.getStatus(), message.getRetryCount());
        notificationService.updateStatus(message.getId(), NotificationStatus.valueOf(message.getStatus()), message.getRetryCount());
    }
}