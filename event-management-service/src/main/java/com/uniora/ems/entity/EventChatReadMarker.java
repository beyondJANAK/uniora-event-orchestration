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
 * Tracks how far one participant (organizer or staff member) has read into one event's chat.
 * One row per (event, participant), updated in place - not a log, so it's a plain mutable
 * entity rather than append-only like {@link EventChatMessage}.
 */
@Getter
@Setter
@Builder
@Entity
@Table(name = "event_chat_read_marker",
        uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "participant_type", "participant_ref_id"}))
@AllArgsConstructor
@NoArgsConstructor
public class EventChatReadMarker {

    @Id
    @SequenceGenerator(name = "event_chat_read_marker_seq_gen", sequenceName = "event_chat_read_marker_seq", allocationSize = 1)
    @GeneratedValue(generator = "event_chat_read_marker_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    // ORGANIZER or STAFF only - SYSTEM never reads.
    @Enumerated(EnumType.STRING)
    @Column(name = "participant_type", nullable = false, length = 20)
    private ChatSenderType participantType;

    @Column(name = "participant_ref_id", nullable = false)
    private Long participantRefId;

    @Column(name = "last_read_message_id")
    private Long lastReadMessageId;

    @Column(name = "updated_date", nullable = false)
    private LocalDateTime updatedDate;
}
