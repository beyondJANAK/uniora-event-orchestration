package com.uniora.notification_service.repo;

import com.uniora.notification_service.entity.NotificationLog;
import com.uniora.notification_service.enums.NotificationStatus;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface NotificationLogRepository extends GenericRepo<NotificationLog, Long> {

    @Transactional
    @Modifying
    @Query(value = "update notification_log set status = ?2, read_at = current_timestamp where user_id = ?1 and status = 'SENT'", nativeQuery = true)
    void markAllAsRead(Long userId, String status);

    @Transactional
    @Modifying
    @Query(value = "update notification_log set status = ?2, read_at = current_timestamp where user_id is null and lower(recipient_email) = lower(?1) and status = 'SENT'", nativeQuery = true)
    void markAllAsReadByEmail(String recipientEmail, String status);
}
