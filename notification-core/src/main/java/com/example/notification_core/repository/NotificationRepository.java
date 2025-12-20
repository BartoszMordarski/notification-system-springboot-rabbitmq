package com.example.notification_core.repository;

import com.example.notification_core.entity.Notification;
import com.example.notification_core.entity.enums.NotificationChannel;
import com.example.notification_core.entity.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByStatus(NotificationStatus status);

    List<Notification> findByRecipient(String recipient);

    List<Notification> findByChannel(NotificationChannel channel);

    @Query("SELECT n FROM Notification n WHERE n.status = :status AND n.scheduledAt <= :now")
    List<Notification> findReadyToSend(
            @Param("status") NotificationStatus status,
            @Param("now") Instant now
    );

    @Query("SELECT n FROM Notification n WHERE n.status = 'PENDING' AND n.scheduledAt <= :now")
    List<Notification> findPendingReadyToSchedule(@Param("now") Instant now);
}
