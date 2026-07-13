package com.uniora.ems.repo;

import com.uniora.ems.entity.EventImage;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventImageRepository extends GenericRepo<EventImage, Long> {
    List<EventImage> findByEventIdOrderByDisplayOrderAsc(Long eventId);
}
