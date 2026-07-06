package com.uniora.auth_service.service;

import com.uniora.auth_service.dto.req.ChangeRoleReq;
import com.uniora.auth_service.dto.req.CreateUserReq;
import com.uniora.auth_service.dto.req.OrganizersFilterReq;
import com.uniora.auth_service.dto.req.ResetPasswordReq;
import com.uniora.auth_service.dto.req.ToggleOrganizerApprovalReq;
import com.uniora.auth_service.dto.req.UserDropdownFilterReq;
import com.uniora.shared_library.exception.ResourceAlreadyExistsException;
import com.uniora.auth_service.dto.res.OrganizerVerificationRes;
import com.uniora.auth_service.dto.res.UserRes;
import com.uniora.auth_service.entity.Role;
import com.uniora.auth_service.entity.User;
import com.uniora.auth_service.entity.UserRole;
import com.uniora.auth_service.enums.user.UserStatus;
import com.uniora.auth_service.enums.user.UserType;
import com.uniora.auth_service.enums.user.VerificationStatus;
import com.uniora.auth_service.mapper.UserMapper;
import com.uniora.auth_service.repo.RoleRepository;
import com.uniora.auth_service.repo.UserRepository;
import com.uniora.auth_service.repo.UserRoleRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.dto.req.SearchFilter;
import com.uniora.shared_library.dto.res.DropdownRes;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.messaging.NotificationPublisher;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.cloud.context.config.annotation.RefreshScope;

@Service
@RefreshScope
@RequiredArgsConstructor
public class AdminUserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticatedUser authenticatedUser;
    private final UserMapper userMapper;
    private final LoginAttemptService loginAttemptService;
    private final NotificationPublisher notificationPublisher;
    private final String className = this.getClass().getName();

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    public PaginatedRes<UserRes> getAllUsers(SearchFilter req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(userMapper.getAllUsers(req.getSearchValue(), req.getPagination()));
    }

    public PaginatedRes<DropdownRes> getUsersDropdown(UserDropdownFilterReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(
                userMapper.getUsersDropdown(req.getUserType(), req.getSearchValue() == null ? "" : req.getSearchValue(), req.getPagination())
        );
    }

    public UserRes getUserById(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return userMapper.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    public Long changeUserRole(ChangeRoleReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, req.getUserId(), "User not found");
        Role newRole = roleRepository.findByRoleCode(req.getRoleCode())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + req.getRoleCode()));

        userRoleRepository.findByUserId(req.getUserId()).forEach(ur -> ur.setActive(false));

        UserRole userRole = UserRole.builder().user(user).role(newRole).build();
        userRole.setActive(true);
        userRoleRepository.save(userRole);

        user.setUserType(UserType.valueOf(req.getRoleCode()));
        return userRepository.save(user).getId();
    }

    public Long toggleUserStatus(Long userId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, userId, "User not found");
        user.setStatus(user.getStatus() == UserStatus.ACTIVE.getCode() ? UserStatus.INACTIVE.getCode() : UserStatus.ACTIVE.getCode());;
        return userRepository.save(user).getId();
    }

    public Long deleteUser(Long userId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, userId, "User not found");
        user.setStatus(UserStatus.DELETED.getCode());
        return userRepository.save(user).getId();
    }

    public Long resetPassword(ResetPasswordReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, req.getUserId(), "User not found");
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        return userRepository.save(user).getId();
    }

    public PaginatedRes<OrganizerVerificationRes> fetchAllOrganizers(OrganizersFilterReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(userMapper.fetchAllOrganizers(req.getSearchValue(), req.getVerificationStatus(), req.getPagination()));
    }

    public OrganizerVerificationRes getOrganizerVerification(Long userId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, userId, "User not found");
        if (user.getUserType() != UserType.EVENT_ORGANIZER) {
            throw new BadRequestException("User is not an organizer");
        }
        return userMapper.findOrganizerVerificationById(userId);
    }

    @Transactional
    public Long createUser(CreateUserReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);

        if (userRepository.existsByUsername(req.getUsername())) {
            throw new ResourceAlreadyExistsException("Username already exists");
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ResourceAlreadyExistsException("Email already exists");
        }

        UserType userType = UserType.valueOf(req.getUserType());

        User user = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                .fullName(req.getFullName())
                .phoneNumber(req.getPhoneNumber())
                .userType(userType)
                .status(UserStatus.PENDING_ACTIVATION.getCode())
                .emailVerified(false)
                .build();

        if (userType == UserType.EVENT_ORGANIZER) {
            if (req.getVerificationDocumentId() == null) {
                throw new BadRequestException("Verification document is required for organizers");
            }
            user.setVerificationStatus(VerificationStatus.PENDING);
            user.setVerificationDocumentId(req.getVerificationDocumentId());
        }

        user = userRepository.save(user);

        Role role = roleRepository.findByRoleCode(req.getUserType())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + req.getUserType()));
        UserRole userRole = UserRole.builder().user(user).role(role).build();
        userRole.setActive(true);
        userRoleRepository.save(userRole);

        sendWelcomeSetPasswordEmail(user);

        return user.getId();
    }

    private void sendWelcomeSetPasswordEmail(User user) {
        String token = loginAttemptService.storeActivationToken(user.getUsername());
        String setPasswordLink = frontendUrl + "/set-password?token=" + token;
        notificationPublisher.publish(NotificationEvent.builder()
                .userId(user.getId())
                .templateName(NotificationTemplateName.WELCOME_SET_PASSWORD)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of(
                        "userName", user.getFullName(),
                        "setPasswordLink", setPasswordLink
                ))
                .build());
    }

    public Long toggleOrganizerApproval(ToggleOrganizerApprovalReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, req.getId(), "User not found");
        user.setVerificationStatus(req.getIsApproved() ? VerificationStatus.VERIFIED : VerificationStatus.REJECTED);
        user.setVerificationNote(req.getNote());
        user.setVerifiedDate(LocalDateTime.now());
        user.setVerifiedBy(authenticatedUser.getId());
        return userRepository.save(user).getId();
    }
}
