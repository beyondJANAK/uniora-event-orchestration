package com.uniora.ems.repo;

import com.uniora.ems.entity.Venue;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

@Repository
public interface VenueRepository extends GenericRepo<Venue, Long> {
}
