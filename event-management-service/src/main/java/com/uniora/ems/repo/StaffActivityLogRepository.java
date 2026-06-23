package com.uniora.ems.repo;

import com.uniora.ems.entity.StaffActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface StaffActivityLogRepository extends JpaRepository<StaffActivityLog, Long>, JpaSpecificationExecutor<StaffActivityLog> {
}
