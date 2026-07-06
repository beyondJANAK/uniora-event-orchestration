package com.uniora.auth_service.service;

import com.uniora.auth_service.config.security.UserDetailInfoService;
import com.uniora.auth_service.dto.req.AuthReq;
import com.uniora.auth_service.dto.req.ChangePasswordReq;
import com.uniora.auth_service.dto.req.ForgotPasswordReq;
import com.uniora.auth_service.dto.req.LogoutReq;
import com.uniora.auth_service.dto.req.RefreshTokenReq;
import com.uniora.auth_service.dto.req.RegisterReq;
import com.uniora.auth_service.dto.req.SetPasswordReq;
import com.uniora.auth_service.dto.res.AuthRes;
import com.uniora.auth_service.entity.Role;
import com.uniora.auth_service.entity.User;
import com.uniora.auth_service.entity.UserRole;
import com.uniora.auth_service.enums.Message;
import com.uniora.auth_service.enums.user.UserStatus;
import com.uniora.auth_service.enums.user.UserType;
import com.uniora.auth_service.enums.user.VerificationStatus;
import com.uniora.auth_service.repo.RoleRepository;
import com.uniora.auth_service.repo.UserRepository;
import com.uniora.auth_service.repo.UserRoleRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceAlreadyExistsException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.exception.UnauthorizedException;
import com.uniora.shared_library.messaging.NotificationPublisher;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import io.jsonwebtoken.Claims;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import com.uniora.shared_library.config.security.jwt.JwtService;
import org.springframework.cloud.context.config.annotation.RefreshScope;

@Service
@RefreshScope
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticatedUser authenticatedUser;
    private final UserDetailInfoService userDetailInfoService;
    private final LoginAttemptService loginAttemptService;
    private final NotificationPublisher notificationPublisher;
    private final String className = this.getClass().getName();

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    public AuthRes authenticate(AuthReq authReq, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);

        if (loginAttemptService.isLocked(authReq.getUsername())) {
            throw new UnauthorizedException("Account is temporarily locked due to too many failed attempts. Try again later.");
        }

        User user = userRepository.findByUsername(authReq.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException(Message.INVALID, "username"));
        validateUser(user);

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authReq.getUsername(), authReq.getPassword()));

            if (authentication != null && authentication.isAuthenticated()) {
                loginAttemptService.resetFailures(authReq.getUsername());
                return handleAuthentication(user, authentication);
            }
        } catch (BadCredentialsException e) {
            loginAttemptService.recordFailure(authReq.getUsername());
            throw new UnauthorizedException(Message.INVALID.getCode(), "Credentials");
        }

        loginAttemptService.recordFailure(authReq.getUsername());
        throw new UnauthorizedException(Message.INVALID.getCode(), "Credentials");
    }

    @Transactional
    public Long register(RegisterReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new ResourceAlreadyExistsException("Username already exists");
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ResourceAlreadyExistsException("Email already exists");
        }

        String roleCode = req.getUserType() != null ? req.getUserType() : "CUSTOMER";
        UserType userType = UserType.valueOf(roleCode);

        User user = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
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

        Role role = roleRepository.findByRoleCode(roleCode)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleCode));
        UserRole userRole = UserRole.builder().user(user).role(role).build();
        userRole.setActive(true);
        userRoleRepository.save(userRole);

        sendEmailVerification(user);

        return user.getId();
    }

    @Transactional
    public Long verifyEmail(String token, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long userId = loginAttemptService.getUserIdByVerifyToken(token);
        if (userId == null) {
            throw new BadRequestException("Verification link is invalid or has expired.");
        }
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, userId, "User");
        user.setEmailVerified(true);
        if (UserStatus.fromCode(user.getStatus()) == UserStatus.PENDING_ACTIVATION) {
            user.setStatus(UserStatus.ACTIVE.getCode());
        }
        userRepository.save(user);
        loginAttemptService.invalidateVerifyToken(token);
        return user.getId();
    }

    public Long forgotPassword(ForgotPasswordReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);

        if (loginAttemptService.isLocked(req.getUsername())) {
            throw new UnauthorizedException("Account is temporarily locked. Try again later.");
        }

        User user = userRepository.findByUsername(req.getUsername())
                .or(() -> userRepository.findByEmail(req.getUsername()))
                .orElseThrow(() -> new BadRequestException("No account found with that username or email."));

        validateUser(user);

        String token = loginAttemptService.storePasswordResetToken(user.getUsername());
        String resetLink = frontendUrl + "/set-password?token=" + token;

        notificationPublisher.publish(NotificationEvent.builder()
                .userId(user.getId())
                .templateName(NotificationTemplateName.FORGOT_PASSWORD)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of(
                        "userName", user.getFullName(),
                        "resetLink", resetLink
                ))
                .build());
        return user.getId();
    }

    @Transactional
    public Long setPassword(SetPasswordReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);

        String username = loginAttemptService.getUsernameByResetToken(req.getToken());
        boolean isActivation = false;
        if (username == null) {
            username = loginAttemptService.getUsernameByActivationToken(req.getToken());
            isActivation = true;
        }
        if (username == null) {
            throw new BadRequestException("Reset link is invalid or has expired. Please request a new one.");
        }

        validatePasswordMatch(req.getPassword(), req.getConfirmPassword());

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setEmailVerified(true);
        if (UserStatus.fromCode(user.getStatus()) == UserStatus.PENDING_ACTIVATION) {
            user.setStatus(UserStatus.ACTIVE.getCode());
        }
        userRepository.save(user);
        if (isActivation) {
            loginAttemptService.invalidateActivationToken(req.getToken());
        } else {
            loginAttemptService.invalidateResetToken(req.getToken());
        }
        loginAttemptService.resetFailures(username);
        return user.getId();
    }

    public AuthRes getTokenByRefreshToken(RefreshTokenReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Claims claims = jwtService.validateRefreshToken(req.getRefreshToken());
        User user = userRepository.findByUsername(claims.getSubject())
                .orElseThrow(() -> new ResourceNotFoundException(Message.NOT_FOUND, "User"));
        validateUser(user);
        UserDetails userDetails = userDetailInfoService.loadUserByUsername(user.getUsername());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        return handleAuthentication(user, authentication);
    }

    public boolean logout(LogoutReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        if (req.getBearerToken() != null && !req.getBearerToken().isBlank()) {
            jwtService.blacklistToken(req.getBearerToken());
        }
        if (req.getRefreshToken() != null && !req.getRefreshToken().isBlank()) {
            try {
                jwtService.blacklistToken(req.getRefreshToken());
            } catch (Exception ignored) {}
        }
        return true;
    }

    public boolean changePassword(ChangePasswordReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, authenticatedUser.getId(), "User");
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BadRequestException(Message.INVALID, "current password");
        }
        validatePasswordMatch(req.getNewPassword(), req.getConfirmPassword());
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
        return true;
    }

    private void sendEmailVerification(User user) {
        try {
            String token = loginAttemptService.storeEmailVerifyToken(user.getId());
            String verifyLink = frontendUrl + "/verify-email?token=" + token;
            notificationPublisher.publish(NotificationEvent.builder()
                    .userId(user.getId())
                    .templateName(NotificationTemplateName.WELCOME_VERIFY_EMAIL)
                    .channels(Set.of(NotificationChannel.EMAIL))
                    .variables(Map.of(
                            "userName", user.getFullName(),
                            "verifyLink", verifyLink
                    ))
                    .build());
        } catch (Exception e) {
            log.warn("Failed to publish email verification notification for userId={}: {}", user.getId(), e.getMessage());
        }
    }

    private void validateUser(User user) {
        UserStatus status = UserStatus.fromCode(user.getStatus());
        if (UserStatus.DELETED.equals(status))
            throw new UnauthorizedException("This account is no longer available.");
        if (UserStatus.INACTIVE.equals(status))
            throw new UnauthorizedException("This account is currently inactive.");
        if (UserStatus.PENDING_ACTIVATION.equals(status))
            throw new UnauthorizedException("Please verify your email or set your password using the link sent to your email.");
        if (UserType.EVENT_ORGANIZER.equals(user.getUserType())) {
            if (VerificationStatus.PENDING.equals(user.getVerificationStatus()))
                throw new UnauthorizedException("Your organizer application is still under review. We'll notify you once it's approved.");
            if (VerificationStatus.REJECTED.equals(user.getVerificationStatus())) {
                String note = user.getVerificationNote();
                throw new UnauthorizedException("Your organizer application was rejected"
                        + (note != null && !note.isBlank() ? ": " + note : "") + ".");
            }
        }
    }

    private void validatePasswordMatch(String password, String confirmPassword) {
        if (!Objects.equals(password, confirmPassword)) {
            throw new BadRequestException("Password and Confirm Password do not match.");
        }
    }

    private AuthRes handleAuthentication(User user, Authentication authentication) {
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String role = null;
        user.setRoleList(userRepository.getRoleList(user.getId()));
        if (user.getRoleList() != null) {
            role = user.getRoleList().stream().map(Role::getRoleName).collect(Collectors.joining(","));
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("userType", user.getUserType().name());
        claims.put("fullName", user.getFullName());
        claims.put("email", user.getEmail());

        return AuthRes.builder()
                .accessToken(jwtService.generateToken(user.getId(), user.getUsername(), claims))
                .refreshToken(jwtService.generateRefreshToken(user.getId(), user.getUsername()))
                .userId(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .role(role)
                .userType(user.getUserType().name())
                .build();
    }
}
