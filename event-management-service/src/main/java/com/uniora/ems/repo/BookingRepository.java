package com.uniora.ems.repo;

import com.uniora.ems.entity.Booking;
import com.uniora.ems.enums.BookingStatus;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends GenericRepo<Booking, Long> {
    List<Booking> findByCustomerId(Long customerId);

    List<Booking> findByEventId(Long eventId);

    List<Booking> findByStatus(BookingStatus status);

    List<Booking> findByEventIdIn(List<Long> eventIds);

    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);

    java.util.Optional<Booking> findByBookingNumber(String bookingNumber);

    List<Booking> findByEventIdInAndStatusAndReminder24hSentFalse(List<Long> eventIds, BookingStatus status);

    List<Booking> findByEventIdInAndStatusAndReminder1hSentFalse(List<Long> eventIds, BookingStatus status);
}
