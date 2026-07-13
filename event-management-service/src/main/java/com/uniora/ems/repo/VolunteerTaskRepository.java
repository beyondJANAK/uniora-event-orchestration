package com.uniora.ems.repo;

import com.uniora.ems.entity.VolunteerTask;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VolunteerTaskRepository extends GenericRepo<VolunteerTask, Long> {
    List<VolunteerTask> findByEventIdOrderByCreatedDateDesc(Long eventId);
    List<VolunteerTask> findByAssignedToStaffIdOrderByCreatedDateDesc(Long staffId);
}
