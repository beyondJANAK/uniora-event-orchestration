package com.uniora.auth_service.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uniora.auth_service.dto.res.OrganizerVerificationRes;
import com.uniora.auth_service.dto.res.UserRes;
import com.uniora.shared_library.dto.res.DropdownRes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

@Mapper
public interface UserMapper {
    @Select("""
        select u.id as id,
               u.username as username,
               u.email as email,
               u.full_name as fullName,
               u.phone_no as phoneNumber,
               u.user_type as userType,
               r.role_name as role,
               CASE
                   WHEN u.status = 1 THEN 'ACTIVE'
                   WHEN u.status = 0 THEN 'INACTIVE'
                   WHEN u.status = 2 THEN 'PENDING_ACTIVATION'
                   ELSE 'DELETED'
               END AS status,
               u.is_email_verified as emailVerified,
               u.created_date as createdDate
        from users u
        join user_role ur on u.id = ur.user_id and ur.is_active = true
        join role r on r.id = ur.role_id
        where #{searchValue} = '' or u.username like concat('%', #{searchValue}, '%')
                   or u.full_name like concat('%', #{searchValue}, '%')
                   or u.email like concat('%', #{searchValue}, '%')
                   or u.phone_no like concat('%', #{searchValue}, '%')
    """)
    Page<UserRes> getAllUsers(String searchValue, Page<UserRes> page);

    @Select("""
        select u.id as id,
               u.username as username,
               u.email as email,
               u.full_name as fullName,
               u.phone_no as phoneNumber,
               u.user_type as userType,
               r.role_name as role,
               CASE
                   WHEN u.status = 1 THEN 'ACTIVE'
                   WHEN u.status = 0 THEN 'INACTIVE'
                   WHEN u.status = 2 THEN 'PENDING_ACTIVATION'
                   ELSE 'DELETED'
               END AS status,
               u.is_email_verified as emailVerified,
               u.created_date as createdDate
        from users u
        join user_role ur on u.id = ur.user_id and ur.is_active = true
        join role r on r.id = ur.role_id
        where u.id = #{id}
    """)
    Optional<UserRes> findById(Long id);

    @Select("""
        select u.id as id,
               u.username as username,
               u.full_name as fullName,
               u.email as email,
               u.phone_no as phoneNumber,
               u.verification_status verificationStatus,
               u.verification_document_id as verificationDocumentId,
               u.verification_note as verificationNote,
               u.created_date as createdDate,
               u.verified_date as verifiedDate,
               u2.full_name as verifiedBy,
               u2.id as verifiedById
        from users u
        left join users u2 on u.verified_by = u2.id
        where u.user_type = 'EVENT_ORGANIZER'
          and (#{searchValue} = '' or u.username like concat('%', #{searchValue}, '%')
                   or u.full_name like concat('%', #{searchValue}, '%')
                   or u.email like concat('%', #{searchValue}, '%')
                   or u.phone_no like concat('%', #{searchValue}, '%')
              )
          and (#{verificationStatus}::text is null or #{verificationStatus} = u.verification_status)
    """)
    Page<OrganizerVerificationRes> fetchAllOrganizers(String searchValue, String verificationStatus, Page<OrganizerVerificationRes> pagination);


    @Select("""
        select u.id as id,
               u.username as username,
               u.full_name as fullName,
               u.email as email,
               u.phone_no as phoneNumber,
               u.verification_status verificationStatus,
               u.verification_document_id as verificationDocumentId,
               u.verification_note as verificationNote,
               u.created_date as createdDate,
               u.verified_date as verifiedDate,
               u2.full_name as verifiedBy,
               u2.id as verifiedById
        from users u
        left join users u2 on u.verified_by = u2.id
        where u.user_type = 'EVENT_ORGANIZER'
          and u.id = #{userId}
    """)
    OrganizerVerificationRes findOrganizerVerificationById(Long userId);

    @Select("""
        select u.id as id,
               concat(u.full_name, ' (@', u.username, ')') as name
        from users u
        where u.status != -1
          and (#{userType}::text is null or u.user_type = #{userType})
          and (#{searchValue} = '' or u.full_name ilike concat('%', #{searchValue}, '%')
                   or u.username ilike concat('%', #{searchValue}, '%')
                   or u.email ilike concat('%', #{searchValue}, '%'))
        order by u.full_name
    """)
    Page<DropdownRes> getUsersDropdown(@Param("userType") String userType, @Param("searchValue") String searchValue, Page<DropdownRes> page);
}
