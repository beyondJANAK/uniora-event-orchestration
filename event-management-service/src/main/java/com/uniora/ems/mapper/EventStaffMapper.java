package com.uniora.ems.mapper;

import com.uniora.ems.dto.res.StaffConflictRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface EventStaffMapper {

    @Select("""
        select e.title as eventTitle,
               e.start_date as startDate,
               e.end_date as endDate
        from event_staff es
        join events e on e.id = es.event_id
        where es.status in ('INVITED', 'ACCEPTED', 'ACTIVE')
          and es.staff_identity_id = #{staffIdentityId}
          and es.event_id != #{excludeEventId}
          and e.start_date <= #{endDate}
          and e.end_date >= #{startDate}
    """)
    List<StaffConflictRes> findConflicts(@Param("staffIdentityId") Long staffIdentityId,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate,
                                          @Param("excludeEventId") Long excludeEventId);
}
