package com.uniora.ems.entity;

import com.uniora.shared_library.base.entity.AuditActiveEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

@Getter
@Setter
@Builder
@Entity
@Table(name = "event_feedbacks", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "customer_id"}))
@AllArgsConstructor
@NoArgsConstructor
public class EventFeedback extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "event_feedback_seq_gen", sequenceName = "event_feedback_seq", allocationSize = 1)
    @GeneratedValue(generator = "event_feedback_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    // Snapshot so the public feedback list doesn't need a cross-service auth-service call.
    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(nullable = false)
    private int rating;

    @Column(columnDefinition = "TEXT")
    private String comment;
}
