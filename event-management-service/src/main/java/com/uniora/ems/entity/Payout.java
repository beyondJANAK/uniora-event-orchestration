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

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Recorded by an admin once money has actually been transferred to the organizer
// outside the app (eSewa/Khalti sandbox has no multi-vendor split-payment API).
@Getter
@Setter
@Builder
@Entity
@Table(name = "payouts")
@AllArgsConstructor
@NoArgsConstructor
public class Payout extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "payout_seq_gen", sequenceName = "payout_seq", allocationSize = 1)
    @GeneratedValue(generator = "payout_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "organizer_id", nullable = false)
    private Long organizerId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "booking_count", nullable = false)
    private int bookingCount;

    @Column(length = 500)
    private String note;

    @Column(name = "paid_at", nullable = false)
    private LocalDateTime paidAt;

    @Column(name = "paid_by", nullable = false)
    private Long paidBy;
}
