
package com.uniora.ems.repo;

import com.uniora.ems.entity.EventFeedback;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventFeedbackRepository extends GenericRepo<EventFeedback, Long> {
    Optional<EventFeedback> findByEventIdAndCustomerId(Long eventId, Long customerId);

    List<EventFeedback> findByEventId(Long eventId);
}
