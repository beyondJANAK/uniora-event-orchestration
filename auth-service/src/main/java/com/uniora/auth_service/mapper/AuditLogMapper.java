package com.uniora.auth_service.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uniora.auth_service.dto.res.AuditLogRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

@Mapper
public interface AuditLogMapper {

    @Select(
            """
                select *
                from (
                    select distinct on (al.table_name, al.reference_id)
                           al.id,
                           al.table_name,
                           al.reference_id,
                           al.rel_id::text as rel_id,
                           al.action,
                           al.action_by,
                           al.action_date,
                           al.txid,
                           al.application_name,
                           al.ip_address,
                           al.row_data,
                           al.changed_fields,
                           al.new_data
                    from audit_logs al
                    where (al.table_name ilike concat('%', #{searchValue}, '%')
                            or al.action_by ilike concat('%', #{searchValue}::text, '%'))
                        and (#{action}::text is null or #{action} = al.action)
                        and (#{fromDate}::date is null or al.action_date >= #{fromDate}::date)
                        and (#{toDate}::date is null or al.action_date < #{toDate}::date)
                    order by al.table_name, al.reference_id, al.action_date desc
                ) latest
                order by latest.action_date desc
            """
    )
    Page<AuditLogRes> fetchAuditLogs(Page<AuditLogRes> pagination, @Param("searchValue") String searchValue, @Param("action") String action,
                                      @Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);


    @Select(
            """
                select al.id,
                       al.table_name,
                       al.reference_id,
                       al.rel_id::text as rel_id,
                       al.action,
                       al.action_by,
                       al.action_date,
                       al.txid,
                       al.application_name,
                       al.ip_address,
                       al.row_data,
                       al.changed_fields,
                       al.new_data
                from audit_logs al
                where al.table_name = #{tableName}
                  and al.reference_id = #{referenceId}
                order by al.action_date desc
            """
    )
    Page<AuditLogRes> fetchAuditLogHistory(Page<AuditLogRes> pagination, String tableName, String referenceId);
}
