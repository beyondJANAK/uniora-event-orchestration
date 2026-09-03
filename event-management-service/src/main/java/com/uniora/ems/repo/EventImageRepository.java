package com.uniora.ems.repo;

import com.uniora.ems.entity.EventImage;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventImageRepository extends GenericRepo<EventImage, Long> {
    @Query("select e from EventImage e where e.eventId = ?1 and e.isActive = true order by e.displayOrder asc")
    List<EventImage> findByEventIdOrderByDisplayOrderAsc(Long eventId);
}
