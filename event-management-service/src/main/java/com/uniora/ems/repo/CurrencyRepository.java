package com.uniora.ems.repo;

import com.uniora.ems.entity.Currency;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CurrencyRepository extends GenericRepo<Currency, Long> {
    Optional<Currency> findByCodeIgnoreCase(String code);
}
