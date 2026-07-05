package com.uniora.ems.repo;

import com.uniora.ems.entity.WaitlistEntry;
import com.uniora.ems.enums.WaitlistStatus;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WaitlistEntryRepository extends GenericRepo<WaitlistEntry, Long> {
    Optional<WaitlistEntry> findByEventIdAndCustomerId(Long eventId, Long customerId);
    List<WaitlistEntry> findByEventIdAndStatusOrderByPositionAsc(Long eventId, WaitlistStatus status);
    List<WaitlistEntry> findByCustomerIdOrderByCreatedDateDesc(Long customerId);
    int countByEventIdAndStatus(Long eventId, WaitlistStatus status);
}
