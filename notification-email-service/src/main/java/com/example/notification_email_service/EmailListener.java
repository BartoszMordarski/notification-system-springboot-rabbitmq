package com.example.notification_email_service;

import com.example.notification_email_service.dto.NotificationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;


@Component
public class EmailListener {

    private static final Logger log = LoggerFactory.getLogger(EmailListener.class);
    private final EmailService emailService;

    public EmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues =  {
            "notification.email.queue.high",
            "notification.email.queue.low"
    })
    public void handleEmail(NotificationDto notification) {
        log.info("Odebrano email notification id={}", notification.getId());
        emailService.send(notification);
    }
}