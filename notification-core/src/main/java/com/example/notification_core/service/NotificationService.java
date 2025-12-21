package com.example.notification_core.service;

import com.example.notification_core.dto.CreateNotificationRequest;
import com.example.notification_core.entity.Notification;
import com.example.notification_core.entity.enums.NotificationPriority;
import com.example.notification_core.entity.enums.NotificationStatus;
import com.example.notification_core.repository.NotificationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final NotificationPublisher notificationPublisher;
    private final NotificationSchedulerService notificationSchedulerService;


    public NotificationService(NotificationRepository notificationRepository, NotificationPublisher notificationPublisher, NotificationSchedulerService notificationSchedulerService) {
        this.notificationRepository = notificationRepository;
        this.notificationPublisher = notificationPublisher;
        this.notificationSchedulerService = notificationSchedulerService;
    }

    public Notification createNotification(CreateNotificationRequest request) {
        log.info("Creating notification for recipient: {}, channel: {}",
                request.getRecipient(), request.getChannel());

        Instant now = Instant.now();
        Instant scheduledAt = request.getScheduledAt() != null
                ? request.getScheduledAt().toInstant()
                : null;

        boolean isScheduled = scheduledAt != null && scheduledAt.isAfter(now);

        Notification notification = new Notification();
        notification.setRecipient(request.getRecipient());
        notification.setChannel(request.getChannel());
        notification.setContent(request.getContent());
        notification.setPriority(request.getPriority());
        notification.setScheduledAt(scheduledAt);
        notification.setStatus(isScheduled ? NotificationStatus.SCHEDULED : NotificationStatus.PENDING);

        Notification saved = notificationRepository.save(notification);
        log.info("Notification created with id: {}", saved.getId());

        if (isScheduled) {
            log.info("Scheduling notification id={} for {}", saved.getId(), scheduledAt);
            notificationSchedulerService.scheduleNotification(saved);
        } else {
            log.info("Publishing notification id={} immediately", saved.getId());
            notificationPublisher.publish(saved);
        }

        return saved;
    }

    public Notification cancelNotification(Long id) {
        log.info("Cancelling scheduled notification id={}", id);

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found with id: " + id));

        if(notification.getStatus() != NotificationStatus.SCHEDULED) {
            throw new RuntimeException("Cannot cancel notification with status: " + notification.getStatus());
        }

        notificationSchedulerService.cancelScheduledNotification(id);
        notification.setStatus(NotificationStatus.CANCELED);
        return notificationRepository.save(notification);
    }

    public Notification forceSendNotification(Long id) {
        log.info("Force sending scheduled notification id={}", id);

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found with id: " + id));

        if(notification.getStatus() != NotificationStatus.SCHEDULED) {
            throw new RuntimeException("Cannot force send notification with status: " + notification.getStatus());
        }

        notificationSchedulerService.cancelScheduledNotification(id);
        notification.setStatus(NotificationStatus.PENDING);
        notification.setPriority(NotificationPriority.HIGH);
        notificationPublisher.publish(notification);
        return notificationRepository.save(notification);
    }

    public void updateStatus(Long id, NotificationStatus status, int retryCount) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setStatus(status);
            n.setRetryCount(retryCount);
            if (status == NotificationStatus.SENT) {
                n.setSentAt(Instant.now());
            }
            notificationRepository.save(n);
            log.info("Notification id={} status -> {}, retries={}", id, status, retryCount);
        });
    }

    @Transactional(readOnly = true)
    public Optional<Notification> getNotification(Long id) {
        return notificationRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    @Transactional
    public void deleteAllNotifications() { notificationRepository.deleteAll(); }
}
