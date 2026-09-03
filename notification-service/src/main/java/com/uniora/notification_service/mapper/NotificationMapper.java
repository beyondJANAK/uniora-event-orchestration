package com.uniora.notification_service.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uniora.notification_service.dto.res.NotificationLogRes;
import com.uniora.notification_service.dto.res.NotificationTemplateRes;
import com.uniora.shared_library.dto.res.DropdownRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NotificationMapper {

    @Select("""
        select nt.id        as id,
               nt.name      as name,
               nt.email_subject as emailSubject,
               nt.email_body    as emailBody,
               nt.in_app_body   as inAppBody,
               nt.variables  as variables,
               nt.description as description,
               nt.is_active as active,
               nt.created_date as createdDate,
               nt.modified_date as modifiedDate
        from notification_template nt
        where nt.name is not null
          and (#{searchValue} = '' or nt.name ilike concat('%', #{searchValue}, '%')
               or nt.description ilike concat('%', #{searchValue}, '%'))
        order by nt.created_date desc
    """)
    Page<NotificationTemplateRes> getAllTemplates(
            @Param("searchValue") String searchValue,
            Page<NotificationTemplateRes> page
    );

    @Select("""
        select nt.id as id, nt.name as name
        from notification_template nt
        where nt.is_active = true
        order by nt.name
    """)
    List<DropdownRes> getActiveTemplateDropdown();

    @Select("""
        select nl.id           as id,
               nl.user_id      as userId,
               nl.type         as type,
               nl.status       as status,
               nl.subject      as subject,
               nl.body         as body,
               nl.read_at      as readAt,
               nl.error_message as errorMessage,
               nl.created_date as createdDate,
               coalesce(nt.name, 'CUSTOM') as templateName
        from notification_log nl
        left join notification_template nt on nl.template_id = nt.id
        where nl.user_id = #{userId}
          and nl.is_active = true
          and (#{type}::text is null or nl.type = #{type})
          and (#{status}::text is null or nl.status = #{status})
        order by nl.created_date desc
    """)
    Page<NotificationLogRes> getNotificationsForUser(
            @Param("userId") Long userId,
            @Param("type") String type,
            @Param("status") String status,
            Page<NotificationLogRes> page
    );

    // Event staff (volunteers/gatekeepers/managers) have no auth-service userId - their
    // NotificationLog rows are keyed by recipientEmail instead (see NotificationService.dispatchChannel).
    @Select("""
        select nl.id           as id,
               nl.user_id      as userId,
               nl.type         as type,
               nl.status       as status,
               nl.subject      as subject,
               nl.body         as body,
               nl.read_at      as readAt,
               nl.error_message as errorMessage,
               nl.created_date as createdDate,
               coalesce(nt.name, 'CUSTOM') as templateName
        from notification_log nl
        left join notification_template nt on nl.template_id = nt.id
        where nl.user_id is null
          and lower(nl.recipient_email) = lower(#{email})
          and nl.is_active = true
          and (#{type}::text is null or nl.type = #{type})
          and (#{status}::text is null or nl.status = #{status})
        order by nl.created_date desc
    """)
    Page<NotificationLogRes> getNotificationsForEmail(
            @Param("email") String email,
            @Param("type") String type,
            @Param("status") String status,
            Page<NotificationLogRes> page
    );

    @Select("""
        select nl.id           as id,
               nl.user_id      as userId,
               nl.type         as type,
               nl.status       as status,
               nl.subject      as subject,
               nl.body         as body,
               nl.read_at      as readAt,
               nl.error_message as errorMessage,
               nl.created_date as createdDate,
               coalesce(nt.name, 'CUSTOM') as templateName
        from notification_log nl
        left join notification_template nt on nl.template_id = nt.id
        where nl.is_active = true
          and (#{searchValue} = '' or nt.name ilike concat('%', #{searchValue}, '%') or (nt.id is null and 'custom' ilike concat('%', #{searchValue}, '%')))
          and (#{type}::text is null or nl.type = #{type})
          and (#{status}::text is null or nl.status = #{status})
        order by nl.created_date desc
    """)
    Page<NotificationLogRes> getAllNotificationLogs(
            Page<NotificationLogRes> page,
            @Param("searchValue") String searchValue,
            @Param("type") String type,
            @Param("status") String status
    );
}
