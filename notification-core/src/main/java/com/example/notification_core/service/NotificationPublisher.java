package com.example.notification_core.service;

import com.example.notification_core.config.RabbitMQConfig;
import com.example.notification_core.entity.Notification;
import com.example.notification_core.entity.enums.NotificationChannel;
import com.example.notification_core.entity.enums.NotificationPriority;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationPublisher {

    private static final Logger log = LoggerFactory.getLogger(NotificationPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public NotificationPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(Notification notification) {
        String routingKey;

        if (notification.getChannel() == NotificationChannel.EMAIL) {
            routingKey = notification.getPriority() == NotificationPriority.HIGH
                    ? RabbitMQConfig.EMAIL_HIGH_ROUTING_KEY
                    : RabbitMQConfig.EMAIL_LOW_ROUTING_KEY;

        } else {
            routingKey = notification.getPriority() == NotificationPriority.HIGH
                    ? RabbitMQConfig.PUSH_HIGH_ROUTING_KEY
                    : RabbitMQConfig.PUSH_LOW_ROUTING_KEY;
        }

        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, routingKey, notification);
        log.info("Published notification id={} to {}", notification.getId(), routingKey);
    }
}
