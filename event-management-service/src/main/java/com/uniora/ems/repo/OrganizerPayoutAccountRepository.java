package com.uniora.ems.repo;

import com.uniora.ems.entity.OrganizerPayoutAccount;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganizerPayoutAccountRepository extends GenericRepo<OrganizerPayoutAccount, Long> {
    Optional<OrganizerPayoutAccount> findByOrganizerId(Long organizerId);
}
