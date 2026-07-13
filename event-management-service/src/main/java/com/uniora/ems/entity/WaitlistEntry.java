package com.uniora.ems.entity;

import com.uniora.ems.enums.WaitlistStatus;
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
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "waitlist_entry", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "customer_id"}))
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WaitlistEntry extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "waitlist_entry_seq_gen", sequenceName = "waitlist_entry_seq", allocationSize = 1)
    @GeneratedValue(generator = "waitlist_entry_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "contact_email", nullable = false)
    private String contactEmail;

    @Column(name = "contact_name", nullable = false)
    private String contactName;

    @Column(name = "position", nullable = false)
    private int position;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private WaitlistStatus status;

    @Column(name = "notified_at")
    private LocalDateTime notifiedAt;
}
