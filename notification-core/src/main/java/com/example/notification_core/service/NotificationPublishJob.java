package com.example.notification_core.service;

import com.example.notification_core.entity.Notification;
import com.example.notification_core.repository.NotificationRepository;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class NotificationPublishJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(NotificationPublishJob.class);

    private final NotificationRepository notificationRepository;
    private final NotificationPublisher notificationPublisher;

    public NotificationPublishJob(NotificationRepository notificationRepository,
                                  NotificationPublisher notificationPublisher) {
        this.notificationRepository = notificationRepository;
        this.notificationPublisher = notificationPublisher;
    }
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        JobDataMap dataMap = context.getJobDetail().getJobDataMap();
        Long notificationId = dataMap.getLong("notificationId");

        log.info("Executing scheduled job for notification id: {}", notificationId);

        Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);

        if (notificationOpt.isEmpty()) {
            log.error("Notification with id {} not found", notificationId);
            throw new JobExecutionException("Notification not found: " + notificationId);
        }

        Notification notification = notificationOpt.get();

        try {
            notificationPublisher.publish(notification);
            log.info("Successfully published scheduled notification id: {}", notificationId);
        } catch (Exception e) {
            log.error("Failed to publish scheduled notification id: {}", notificationId, e);
            throw new JobExecutionException("Failed to publish notification", e);
        }
    }
}
