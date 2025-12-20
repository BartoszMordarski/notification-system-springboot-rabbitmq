package com.example.notification_push_service;

import com.example.notification_push_service.dto.NotificationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PushListener {

    private static final Logger log = LoggerFactory.getLogger(PushListener.class);

    @RabbitListener(queues = "notification.push.queue")
    public void handlePush(NotificationDto notification) {
        log.info("=== SYMULACJA WYSYŁKI PUSH ===");
        log.info("Do: {}", notification.getRecipient());
        log.info("Treść: {}", notification.getContent());
        log.info("Priorytet: {}", notification.getPriority());
        log.info("=== PUSH WYSŁANY (symulacja) ===");
    }
}