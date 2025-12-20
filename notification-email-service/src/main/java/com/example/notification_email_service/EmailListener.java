package com.example.notification_email_service;

import com.example.notification_email_service.dto.NotificationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EmailListener {

    private static final Logger log = LoggerFactory.getLogger(EmailListener.class);

    @RabbitListener(queues = "notification.email.queue")
    public void handleEmail(NotificationDto notification) {
        log.info("=== SYMULACJA WYSYŁKI EMAIL ===");
        log.info("Do: {}", notification.getRecipient());
        log.info("Treść: {}", notification.getContent());
        log.info("Priorytet: {}", notification.getPriority());
        log.info("=== EMAIL WYSŁANY (symulacja) ===");
    }
}