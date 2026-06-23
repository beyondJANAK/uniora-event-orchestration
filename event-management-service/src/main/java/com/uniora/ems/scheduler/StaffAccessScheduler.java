package com.uniora.ems.scheduler;

import com.uniora.ems.entity.EventStaff;
import com.uniora.ems.enums.StaffStatus;
import com.uniora.ems.repo.EventStaffRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class StaffAccessScheduler {

    private final EventStaffRepository eventStaffRepository;

    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void expireStaffAccess() {
        LocalDateTime now = LocalDateTime.now();
        List<EventStaff> expired = eventStaffRepository.findAll().stream()
                .filter(s -> s.getStatus() == StaffStatus.INVITED)
                .filter(s -> s.getInvitationExpiresAt() != null && s.getInvitationExpiresAt().isBefore(now))
                .toList();
        expired.forEach(s -> {
            s.setStatus(StaffStatus.EXPIRED);
            eventStaffRepository.save(s);
        });
        if (!expired.isEmpty()) {
            log.info("Expired {} unanswered staff invitation(s)", expired.size());
        }
    }
}
