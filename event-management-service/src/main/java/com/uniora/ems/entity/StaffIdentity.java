package com.uniora.ems.entity;

import com.uniora.shared_library.base.entity.AuditActiveEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

/**
 * A reusable, event-agnostic identity for a person who staffs events (volunteer, manager,
 * gate keeper). Deliberately separate from auth-service's user table: staff never register
 * or hold a password - they're identified purely by normalized email, and reused across
 * any number of event-specific {@link EventStaff} assignments over time.
 */
@Getter
@Setter
@Builder
@Entity
@Table(name = "staff_identity")
@AllArgsConstructor
@NoArgsConstructor
public class StaffIdentity extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "staff_identity_seq_gen", sequenceName = "staff_identity_seq", allocationSize = 1)
    @GeneratedValue(generator = "staff_identity_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "normalized_email", nullable = false, unique = true)
    private String normalizedEmail;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(length = 20)
    private String phone;

    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
