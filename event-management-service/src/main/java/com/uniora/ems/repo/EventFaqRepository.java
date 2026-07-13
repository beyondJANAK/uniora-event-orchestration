package com.uniora.ems.repo;

import com.uniora.ems.entity.EventFaq;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventFaqRepository extends GenericRepo<EventFaq, Long> {
    List<EventFaq> findByEventIdOrderByDisplayOrderAsc(Long eventId);
}
