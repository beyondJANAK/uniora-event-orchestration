package com.uniora.ems.repo;

import com.uniora.ems.entity.EventSchedule;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventScheduleRepository extends GenericRepo<EventSchedule, Long> {
    List<EventSchedule> findByEventIdOrderBySessionDateAscStartTimeAscDisplayOrderAsc(Long eventId);
}
