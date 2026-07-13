package com.uniora.ems.repo;

import com.uniora.ems.entity.BookingItem;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingItemRepository extends GenericRepo<BookingItem, Long> {
    List<BookingItem> findByBookingId(Long bookingId);

    List<BookingItem> findByBookingIdIn(List<Long> bookingIds);
}
