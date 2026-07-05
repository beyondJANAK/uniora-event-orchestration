package com.uniora.ems.repo;

import com.uniora.ems.entity.DiscountCode;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiscountCodeRepository extends GenericRepo<DiscountCode, Long> {
    Optional<DiscountCode> findByCodeIgnoreCase(String code);
    List<DiscountCode> findByOrganizerId(Long organizerId);
}
