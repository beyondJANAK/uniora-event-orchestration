package com.uniora.ems.repo;

import com.uniora.ems.entity.Event;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository extends GenericRepo<Event, Long> {
    boolean existsBySlug(String slug);
}
