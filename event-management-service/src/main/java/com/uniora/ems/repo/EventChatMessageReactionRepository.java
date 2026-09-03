package com.uniora.ems.repo;

import com.uniora.ems.entity.EventChatMessageReaction;
import com.uniora.ems.enums.ChatSenderType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventChatMessageReactionRepository extends JpaRepository<EventChatMessageReaction, Long> {

    List<EventChatMessageReaction> findByMessageId(Long messageId);

    List<EventChatMessageReaction> findByMessageIdIn(Collection<Long> messageIds);

    Optional<EventChatMessageReaction> findByMessageIdAndParticipantTypeAndParticipantRefIdAndEmoji(
            Long messageId, ChatSenderType participantType, Long participantRefId, String emoji);
}
