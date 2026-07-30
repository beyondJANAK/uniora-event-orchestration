package com.uniora.ems.repo;

import com.uniora.ems.entity.EventChatMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventChatMessageRepository extends JpaRepository<EventChatMessage, Long> {

    // Most recent page (keyset/cursor pagination - newest first, caller reverses for display).
    List<EventChatMessage> findByEventIdOrderByIdDesc(Long eventId, Pageable pageable);

    // Older page: everything before a given message id.
    List<EventChatMessage> findByEventIdAndIdLessThanOrderByIdDesc(Long eventId, Long beforeId, Pageable pageable);

    long countByEventIdAndIdGreaterThan(Long eventId, Long afterId);
}
