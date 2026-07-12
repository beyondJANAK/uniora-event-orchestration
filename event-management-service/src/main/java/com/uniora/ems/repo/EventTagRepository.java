package com.uniora.ems.repo;

import com.uniora.ems.entity.EventTag;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventTagRepository extends JpaRepository<EventTag, Long> {
    List<EventTag> findByEventId(Long eventId);

    @Modifying
    @Transactional
    @Query("DELETE FROM EventTag t WHERE t.eventId = :eventId")
    void deleteByEventId(Long eventId);
}
