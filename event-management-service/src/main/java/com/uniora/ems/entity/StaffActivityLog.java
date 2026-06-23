package com.uniora.ems.entity;

import com.uniora.ems.enums.StaffActivityAction;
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

@Getter
@Setter
@Builder
@Entity
@Table(name = "event_staff_activity_log")
@AllArgsConstructor
@NoArgsConstructor
public class StaffActivityLog {

    @Id
    @SequenceGenerator(name = "staff_activity_log_seq_gen", sequenceName = "staff_activity_log_seq", allocationSize = 1)
    @GeneratedValue(generator = "staff_activity_log_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id")
    private Long eventId;

    @Column(name = "event_staff_id")
    private Long eventStaffId;

    @Column(name = "staff_identity_id")
    private Long staffIdentityId;

    private String email;

    private String phone;

    @Column(name = "event_role", length = 30)
    private String eventRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private StaffActivityAction action;

    @Column(length = 500)
    private String description;

    @Column(name = "performed_at", nullable = false)
    private LocalDateTime performedAt;

    @Column(name = "performed_by")
    private Long performedBy;

    // "ORGANIZER", "STAFF", or "SYSTEM"
    @Column(name = "performed_by_type", length = 20)
    private String performedByType;

    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    @Column(name = "user_agent", length = 255)
    private String userAgent;
}
