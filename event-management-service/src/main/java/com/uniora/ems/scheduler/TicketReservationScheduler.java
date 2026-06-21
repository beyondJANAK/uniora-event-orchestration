package com.uniora.ems.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TicketReservationScheduler {

    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void releaseStaleReservations() {
        // ticket_types only stores an aggregate reservedQuantity counter, not per-reservation
        // hold timestamps - those belong to booking-management-service's cart/checkout records.
        // This service has nothing to release until that service exposes the per-reservation data
        // (or calls back into this service's ticket type endpoints when a hold times out).
        log.debug("releaseStaleReservations: no per-reservation hold data in this service; nothing to do");
    }
}
