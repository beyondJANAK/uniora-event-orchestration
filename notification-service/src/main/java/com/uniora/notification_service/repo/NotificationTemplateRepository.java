package com.uniora.notification_service.repo;

import com.uniora.notification_service.entity.NotificationTemplate;
import com.uniora.shared_library.base.repository.GenericRepo;

import java.util.Optional;

public interface NotificationTemplateRepository extends GenericRepo<NotificationTemplate, Long> {
    Optional<NotificationTemplate> findByName(String name);
    boolean existsByName(String name);
}
