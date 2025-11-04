package com.notification.notification.repository;

import com.notification.notification.entity.PushNotificationDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PushDetailsRepo extends JpaRepository<PushNotificationDetails, String> {
    Optional<PushNotificationDetails> findByApplicationDetails_ApplicationId(int applicationId);
}
