package com.uniora.ems.repo;

import com.uniora.ems.entity.Payment;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends GenericRepo<Payment, Long> {
    List<Payment> findByBookingId(Long bookingId);

    Optional<Payment> findByMerchantTxnId(String merchantTxnId);

    Optional<Payment> findTopByBookingIdOrderByIdDesc(Long bookingId);
}
