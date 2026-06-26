package com.uniora.ems.repo;

import com.uniora.ems.entity.Payout;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PayoutRepository extends GenericRepo<Payout, Long> {
    List<Payout> findByOrganizerIdOrderByPaidAtDesc(Long organizerId);
}
