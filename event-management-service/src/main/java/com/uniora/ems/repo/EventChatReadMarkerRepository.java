package com.uniora.ems.repo;

import com.uniora.ems.entity.EventChatReadMarker;
import com.uniora.ems.enums.ChatSenderType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EventChatReadMarkerRepository extends JpaRepository<EventChatReadMarker, Long> {
    Optional<EventChatReadMarker> findByEventIdAndParticipantTypeAndParticipantRefId(
            Long eventId, ChatSenderType participantType, Long participantRefId);
}
