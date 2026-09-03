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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * A single message in an event's team chat (organizer + accepted staff). Append-only, no
 * soft-delete concept - mirrors {@link StaffActivityLog}'s plain-entity/JpaRepository shape
 * rather than AuditActiveEntity/GenericRepo, since a chat log is never "reactivated".
 */
@Getter
@Setter
@Builder
@Entity
@Table(name = "event_chat_message")
@AllArgsConstructor
@NoArgsConstructor
public class EventChatMessage {

    @Id
    @SequenceGenerator(name = "event_chat_message_seq_gen", sequenceName = "event_chat_message_seq", allocationSize = 1)
    @GeneratedValue(generator = "event_chat_message_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Enumerated(EnumType.STRING)
    @Column(name = "sender_type", nullable = false, length = 20)
    private ChatSenderType senderType;

    // Meaningless for senderType = SYSTEM. Otherwise: Event.organizerId for ORGANIZER,
    // StaffIdentity.id for STAFF (staff have no auth-service user id - see StaffIdentity).
    @Column(name = "sender_ref_id")
    private Long senderRefId;

    // Snapshot so history renders correctly even if the sender's name changes later.
    @Column(name = "sender_name", nullable = false)
    private String senderName;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    // Reply-to snapshot (sender name + truncated content), denormalized at send time for the same
    // reason as senderName - renders correctly even if the original message is later edited/deleted.
    @Column(name = "reply_to_id")
    private Long replyToId;

    @Column(name = "reply_to_sender_name")
    private String replyToSenderName;

    @Column(name = "reply_to_content")
    private String replyToContent;

    @Column(name = "attachment_id")
    private Long attachmentId;

    @Column(name = "attachment_name")
    private String attachmentName;

    @Column(name = "attachment_type")
    private String attachmentType;

    @Column(name = "attachment_size")
    private Long attachmentSize;

    @Column(name = "edited_date")
    private LocalDateTime editedDate;

    @Builder.Default
    @Column(nullable = false)
    private boolean deleted = false;
}
