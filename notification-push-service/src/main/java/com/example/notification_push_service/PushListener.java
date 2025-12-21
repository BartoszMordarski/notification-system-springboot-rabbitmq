package com.example.notification_push_service;

import com.example.notification_push_service.dto.NotificationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PushListener {

    private static final Logger log = LoggerFactory.getLogger(PushListener.class);
    private final PushService pushService;

    public PushListener(PushService pushService) {
        this.pushService = pushService;
    }

    @RabbitListener(queues = {
            "notification.push.queue.high",
            "notification.push.queue.low"
    })
    public void handlePush(NotificationDto notification) {
        log.info("Odebrano push notification id={}", notification.getId());
        pushService.send(notification);
    }
}