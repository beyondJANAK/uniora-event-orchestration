package com.uniora.ems.repo;

import com.uniora.ems.entity.EventChatMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventChatMessageRepository extends JpaRepository<EventChatMessage, Long> {

    // Most recent page (keyset/cursor pagination - newest first, caller reverses for display).
    List<EventChatMessage> findByEventIdOrderByIdDesc(Long eventId, Pageable pageable);

    // Older page: everything before a given message id.
    List<EventChatMessage> findByEventIdAndIdLessThanOrderByIdDesc(Long eventId, Long beforeId, Pageable pageable);

    long countByEventIdAndIdGreaterThan(Long eventId, Long afterId);

    // Scoped by eventId so editing/deleting/reacting can't reach a message from another event.
    Optional<EventChatMessage> findByIdAndEventId(Long id, Long eventId);
}
