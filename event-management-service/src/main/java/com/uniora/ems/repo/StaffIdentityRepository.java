package com.uniora.ems.repo;

import com.uniora.ems.entity.StaffIdentity;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StaffIdentityRepository extends GenericRepo<StaffIdentity, Long> {
    Optional<StaffIdentity> findByNormalizedEmail(String normalizedEmail);

    List<StaffIdentity> findByFullNameContainingIgnoreCaseOrNormalizedEmailContainingIgnoreCaseOrderByCreatedDateDesc(String name, String email);

    java.util.List<StaffIdentity> findAllByOrderByCreatedDateDesc();
}
