package com.uniora.ems.entity;

import com.uniora.ems.enums.BookingStatus;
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

@Getter
@Setter
@Builder
@Entity
@Table(name = "bookings")
@AllArgsConstructor
@NoArgsConstructor
public class Booking extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "booking_seq_gen", sequenceName = "booking_seq", allocationSize = 1)
    @GeneratedValue(generator = "booking_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    // Set right after insert (UNI + zero-padded id) since it depends on the generated id.
    @Column(name = "booking_number", unique = true)
    private String bookingNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "platform_fee_percentage", precision = 5, scale = 2)
    private BigDecimal platformFeePercentage;

    @Column(name = "platform_fee_amount", precision = 12, scale = 2)
    private BigDecimal platformFeeAmount;

    @Column(name = "organizer_net_amount", precision = 12, scale = 2)
    private BigDecimal organizerNetAmount;

    @Column(name = "currency_id")
    private Long currencyId;

    @Column(name = "contact_name", nullable = false)
    private String contactName;

    @Column(name = "contact_email", nullable = false)
    private String contactEmail;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    // Hold deadline while PENDING_PAYMENT; TicketReservationScheduler expires/releases past this.
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    // Set once swept into a Payout batch; null means still pending payout.
    @Column(name = "payout_id")
    private Long payoutId;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancelled_reason", length = 500)
    private String cancelledReason;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

    @Column(name = "refund_note", length = 500)
    private String refundNote;

    // Refund account provided by customer when cancelling a paid booking.
    @Column(name = "refund_account_type", length = 20)
    private String refundAccountType;

    @Column(name = "refund_bank_name")
    private String refundBankName;

    @Column(name = "refund_account_holder_name")
    private String refundAccountHolderName;

    @Column(name = "refund_account_number")
    private String refundAccountNumber;

    @Column(name = "refund_wallet_id")
    private String refundWalletId;

    @Column(name = "checked_in_at")
    private LocalDateTime checkedInAt;

    @Column(name = "checked_in_by_staff_id")
    private Long checkedInByStaffId;

    @Column(name = "reminder_24h_sent", nullable = false)
    private boolean reminder24hSent = false;

    @Column(name = "reminder_1h_sent", nullable = false)
    private boolean reminder1hSent = false;

    @Column(name = "discount_code")
    private String discountCode;

    @Column(name = "discount_amount", precision = 12, scale = 2)
    private java.math.BigDecimal discountAmount;
}
