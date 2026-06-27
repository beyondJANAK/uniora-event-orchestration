package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScanTicketRes {
    private String bookingNumber;
    private String contactName;
    private String contactEmail;
    private String eventTitle;
    private boolean alreadyCheckedIn;
    private LocalDateTime checkedInAt;
    private String status;
}
