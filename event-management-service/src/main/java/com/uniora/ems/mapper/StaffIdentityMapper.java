package com.uniora.ems.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uniora.ems.dto.res.StaffIdentityRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface StaffIdentityMapper {

    @Select("""
        SELECT si.id              AS id,
               si.full_name       AS fullName,
               si.normalized_email AS email,
               si.phone           AS phone,
               si.created_date    AS createdDate,
               COUNT(es.id)       AS totalAssignments
        FROM   staff_identity si
        LEFT JOIN event_staff es ON es.staff_identity_id = si.id
        WHERE  (#{searchValue} = ''
                OR LOWER(si.full_name)        LIKE CONCAT('%', LOWER(#{searchValue}), '%')
                OR LOWER(si.normalized_email) LIKE CONCAT('%', LOWER(#{searchValue}), '%'))
        GROUP BY si.id, si.full_name, si.normalized_email, si.phone, si.created_date
        ORDER BY si.created_date DESC
    """)
    Page<StaffIdentityRes> searchStaff(Page<StaffIdentityRes> page, @Param("searchValue") String searchValue);
}
