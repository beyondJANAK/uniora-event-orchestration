package com.uniora.ems.repo;

import com.uniora.ems.entity.EventStaff;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventStaffRepository extends GenericRepo<EventStaff, Long> {
    List<EventStaff> findByEventId(Long eventId);

    List<EventStaff> findByStaffIdentityId(Long staffIdentityId);

    List<EventStaff> findByEventIdAndStaffIdentityId(Long eventId, Long staffIdentityId);

    Optional<EventStaff> findByInvitationToken(String invitationToken);
}
