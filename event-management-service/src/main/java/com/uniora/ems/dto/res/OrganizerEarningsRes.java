package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrganizerEarningsRes {
    private Long organizerId;
    private BigDecimal pendingAmount;
    private int pendingBookingCount;
    private List<PayoutRes> payoutHistory;
    private PayoutAccountRes payoutAccount;
    private boolean hasUncompletedEvents;
}
