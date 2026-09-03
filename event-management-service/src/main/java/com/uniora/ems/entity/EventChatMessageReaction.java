package com.uniora.ems.entity;

import com.uniora.ems.enums.ChatSenderType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * One emoji reaction from one participant on one chat message. Unique per
 * (message, participant, emoji) so re-tapping the same emoji toggles it off - see
 * EventChatService#toggleReaction.
 */
@Getter
@Setter
@Builder
@Entity
@Table(name = "event_chat_message_reaction",
        uniqueConstraints = @UniqueConstraint(columnNames = {"message_id", "participant_type", "participant_ref_id", "emoji"}))
@AllArgsConstructor
@NoArgsConstructor
public class EventChatMessageReaction {

    @Id
    @SequenceGenerator(name = "event_chat_message_reaction_seq_gen", sequenceName = "event_chat_message_reaction_seq", allocationSize = 1)
    @GeneratedValue(generator = "event_chat_message_reaction_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "message_id", nullable = false)
    private Long messageId;

    @Enumerated(EnumType.STRING)
    @Column(name = "participant_type", nullable = false, length = 20)
    private ChatSenderType participantType;

    @Column(name = "participant_ref_id", nullable = false)
    private Long participantRefId;

    @Column(name = "participant_name", nullable = false)
    private String participantName;

    @Column(nullable = false, length = 8)
    private String emoji;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;
}
