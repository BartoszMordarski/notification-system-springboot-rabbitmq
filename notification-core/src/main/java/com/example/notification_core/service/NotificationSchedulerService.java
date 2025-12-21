package com.example.notification_core.service;

import com.example.notification_core.entity.Notification;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class NotificationSchedulerService {

    private static final Logger log = LoggerFactory.getLogger(NotificationSchedulerService.class);

    private final Scheduler scheduler;

    public NotificationSchedulerService(Scheduler scheduler) {
        this.scheduler = scheduler;
    }

    public void scheduleNotification(Notification notification) {
        try {
            String jobId = "notification-job-" + notification.getId();
            String triggerKey = "notification-trigger-" + notification.getId();

            JobDetail jobDetail = JobBuilder.newJob(NotificationPublishJob.class)
                    .withIdentity(jobId, "notifications")
                    .usingJobData("notificationId", notification.getId())
                    .storeDurably(false)
                    .build();

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey, "notifications")
                    .startAt(Date.from(notification.getScheduledAt()))
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                            .withMisfireHandlingInstructionFireNow())
                    .build();

            scheduler.scheduleJob(jobDetail, trigger);

            log.info("Scheduled notification id={} to execute at {}",
                    notification.getId(), notification.getScheduledAt());

        } catch (SchedulerException e) {
            log.error("Failed to schedule notification id={}", notification.getId(), e);
            throw new RuntimeException("Failed to schedule notification", e);
        }
    }

    public void cancelScheduledNotification(Long notificationId) {
        try {
            String jobId = "notification-job-" + notificationId;
            JobKey jobKey = new JobKey(jobId, "notifications");

            if (scheduler.checkExists(jobKey)) {
                scheduler.deleteJob(jobKey);
                log.info("Cancelled scheduled job for notification id={}", notificationId);
            } else {
                log.warn("Job for notification id={} not found", notificationId);
            }
        } catch (SchedulerException e) {
            log.error("Failed to cancel scheduled notification id={}", notificationId, e);
            throw new RuntimeException("Failed to cancel scheduled notification", e);
        }
    }
}