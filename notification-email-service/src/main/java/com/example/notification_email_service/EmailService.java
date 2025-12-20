package com.example.notification_email_service;

import com.example.notification_email_service.config.RabbitMQConfig;
import com.example.notification_email_service.dto.NotificationDto;
import com.example.notification_email_service.dto.StatusMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    public EmailService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000))
    public void send(NotificationDto notification) {
        log.info("Próba wysłania email id={} do: {}", notification.getId(), notification.getRecipient());

        if (random.nextBoolean()) {
            throw new RuntimeException("Symulowany błąd wysyłki email");
        }

        log.info("=== EMAIL WYSŁANY === id={} do: {}", notification.getId(), notification.getRecipient());
        sendStatus(notification.getId(), "SENT");
    }

    @Recover
    public void recover(RuntimeException e, NotificationDto notification) {
        log.error("=== EMAIL FAILED po 3 próbach === id={}", notification.getId());
        sendStatus(notification.getId(), "FAILED");
    }

    private void sendStatus(Long id, String status) {
        StatusMessage message = new StatusMessage(id, status);
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.STATUS_ROUTING_KEY,
                message
        );
    }
}