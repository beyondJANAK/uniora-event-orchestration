package com.uniora.ems.entity;

import com.uniora.ems.enums.PayoutMethod;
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

@Getter
@Setter
@Builder
@Entity
@Table(name = "organizer_payout_accounts")
@AllArgsConstructor
@NoArgsConstructor
public class OrganizerPayoutAccount extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "organizer_payout_account_seq_gen", sequenceName = "organizer_payout_account_seq", allocationSize = 1)
    @GeneratedValue(generator = "organizer_payout_account_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "organizer_id", nullable = false, unique = true)
    private Long organizerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "payout_method", nullable = false, length = 20)
    private PayoutMethod payoutMethod;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "account_holder_name")
    private String accountHolderName;

    @Column(name = "account_number")
    private String accountNumber;

    // Used when payoutMethod is ESEWA/KHALTI instead of BANK.
    @Column(name = "wallet_id")
    private String walletId;
}
