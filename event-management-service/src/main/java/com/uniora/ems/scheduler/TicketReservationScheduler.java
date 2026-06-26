package com.uniora.ems.scheduler;

import com.uniora.ems.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketReservationScheduler {

    private final BookingService bookingService;

    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void releaseStaleReservations() {
        int expired = bookingService.expireStaleBookings();
        if (expired > 0) {
            log.info("Expired {} abandoned PENDING_PAYMENT booking(s) and released their reserved tickets", expired);
        }
    }
}
