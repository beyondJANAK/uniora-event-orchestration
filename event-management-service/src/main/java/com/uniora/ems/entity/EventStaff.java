package com.uniora.ems.entity;

import com.uniora.ems.enums.EventRole;
import com.uniora.ems.enums.StaffStatus;
import com.uniora.shared_library.base.entity.AuditActiveEntity;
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
 * An event-scoped role assignment for a {@link StaffIdentity}. One identity can hold many
 * of these across different (or even the same) events; nothing here is tied to auth-service.
 * {@code invitationToken} is single-use and only powers the accept/decline step - it is never
 * an ongoing access credential (staff log in separately via email+OTP).
 */
@Getter
@Setter
@Builder
@Entity
@Table(name = "event_staff")
@AllArgsConstructor
@NoArgsConstructor
public class EventStaff extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "event_staff_seq_gen", sequenceName = "event_staff_seq", allocationSize = 1)
    @GeneratedValue(generator = "event_staff_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "staff_identity_id", nullable = false)
    private Long staffIdentityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_role", nullable = false, length = 30)
    private EventRole eventRole;

    @Column(name = "assignment_note", length = 500)
    private String assignmentNote;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StaffStatus status;

    @Column(name = "invitation_token", unique = true)
    private String invitationToken;

    @Column(name = "invitation_expires_at")
    private LocalDateTime invitationExpiresAt;

    // Optional override of the operational validity window. Null means "defaults to the
    // event's own start/end" (always the case for GATE_KEEPER, regardless of these values).
    @Column(name = "assignment_start_at")
    private LocalDateTime assignmentStartAt;

    @Column(name = "assignment_end_at")
    private LocalDateTime assignmentEndAt;

    @Column(name = "assigned_by", nullable = false)
    private Long assignedBy;

    @Column(name = "assigned_date")
    private LocalDateTime assignedDate;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    @Column(name = "removed_at")
    private LocalDateTime removedAt;

    @Column(name = "removed_by")
    private Long removedBy;

    @Column(name = "removal_reason", length = 500)
    private String removalReason;
}
