package com.example.notification_core.service;

import com.example.notification_core.dto.CreateNotificationRequest;
import com.example.notification_core.entity.Notification;
import com.example.notification_core.entity.enums.NotificationStatus;
import com.example.notification_core.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final NotificationPublisher notificationPublisher;


    public NotificationService(NotificationRepository notificationRepository, NotificationPublisher notificationPublisher) {
        this.notificationRepository = notificationRepository;
        this.notificationPublisher = notificationPublisher;
    }

    public Notification createNotification(CreateNotificationRequest request) {
        log.info("Creating notification for recipient: {}, channel: {}",
                request.getRecipient(), request.getChannel());

        Notification notification = new Notification();
        notification.setRecipient(request.getRecipient());
        notification.setChannel(request.getChannel());
        notification.setContent(request.getContent());
        notification.setPriority(request.getPriority());
        notification.setTimezone(request.getTimezone());
        notification.setScheduledAt(request.getScheduledAt().toInstant());
        notification.setStatus(NotificationStatus.PENDING);

        Notification saved = notificationRepository.save(notification);
        log.info("Notification created with id: {}", saved.getId());

        notificationPublisher.publish(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Notification> getNotification(Long id) {
        return notificationRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Notification> getNotificationsByStatus(NotificationStatus status) {
        return notificationRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public List<Notification> getNotificationsByRecipient(String recipient) {
        return notificationRepository.findByRecipient(recipient);
    }
}
