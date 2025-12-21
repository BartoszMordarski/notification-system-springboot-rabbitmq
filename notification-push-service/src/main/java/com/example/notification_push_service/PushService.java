package com.example.notification_push_service;

import com.example.notification_push_service.config.RabbitMQConfig;
import com.example.notification_push_service.dto.NotificationDto;
import com.example.notification_push_service.dto.StatusMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.retry.RetryContext;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.support.RetrySynchronizationManager;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class PushService {

    private static final Logger log = LoggerFactory.getLogger(PushService.class);
    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    public PushService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Retryable(maxAttempts = 4, backoff = @Backoff(delay = 1000))
    public void send(NotificationDto notification) {
        RetryContext context = RetrySynchronizationManager.getContext();
        int retryCount = context != null ? context.getRetryCount() : 1;
        log.info("Attempt {} to send push id={} do: {}", retryCount, notification.getId(), notification.getRecipient());

        if (random.nextBoolean()) {
            throw new RuntimeException("Simulated failure of sending push notification");
        }

        log.info("=== PUSH SENT === id={} to: {}", notification.getId(), notification.getRecipient());
        sendStatus(notification.getId(), "SENT", retryCount);
    }

    @Recover
    public void recover(RuntimeException e, NotificationDto notification) {
        log.error("=== PUSH FAILED after 3 retries === id={}", notification.getId());
        sendStatus(notification.getId(), "FAILED", 3);
    }

    private void sendStatus(Long id, String status, int retryCount) {
        StatusMessage message = new StatusMessage(id, status, retryCount);
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.STATUS_ROUTING_KEY,
                message
        );
    }
}