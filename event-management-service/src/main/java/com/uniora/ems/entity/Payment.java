package com.uniora.ems.entity;

import com.uniora.ems.enums.PaymentGateway;
import com.uniora.ems.enums.PaymentStatus;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;

// One booking can have several Payment rows if an earlier attempt FAILED and the
// customer retries with a new gateway session - merchantTxnId is unique per attempt.
@Getter
@Setter
@Builder
@Entity
@Table(name = "payments")
@AllArgsConstructor
@NoArgsConstructor
public class Payment extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "payment_seq_gen", sequenceName = "payment_seq", allocationSize = 1)
    @GeneratedValue(generator = "payment_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentGateway gateway;

    @Column(name = "merchant_txn_id", nullable = false, unique = true)
    private String merchantTxnId;

    @Column(name = "gateway_ref")
    private String gatewayRef;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(name = "raw_response", columnDefinition = "TEXT")
    private String rawResponse;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;
}
