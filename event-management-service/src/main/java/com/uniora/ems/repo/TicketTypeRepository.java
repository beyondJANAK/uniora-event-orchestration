package com.uniora.ems.repo;

import com.uniora.ems.entity.TicketType;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketTypeRepository extends GenericRepo<TicketType, Long> {
    List<TicketType> findByEventId(Long eventId);
}
