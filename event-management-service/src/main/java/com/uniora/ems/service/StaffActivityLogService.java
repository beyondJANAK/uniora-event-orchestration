package com.uniora.ems.service;

import com.uniora.ems.entity.StaffActivityLog;
import com.uniora.ems.enums.StaffActivityAction;
import com.uniora.ems.repo.StaffActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StaffActivityLogService {

    private final StaffActivityLogRepository staffActivityLogRepository;

    public void log(Long eventId, Long eventStaffId, Long staffIdentityId, String email, String phone,
                     String eventRole, StaffActivityAction action, String description,
                     Long performedBy, String performedByType, String ipAddress, String userAgent) {
        staffActivityLogRepository.save(StaffActivityLog.builder()
                .eventId(eventId)
                .eventStaffId(eventStaffId)
                .staffIdentityId(staffIdentityId)
                .email(email)
                .phone(phone)
                .eventRole(eventRole)
                .action(action)
                .description(description)
                .performedAt(LocalDateTime.now())
                .performedBy(performedBy)
                .performedByType(performedByType)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build());
    }
}
