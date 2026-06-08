package com.uniora.auth_service.service;

import com.uniora.auth_service.config.security.UserDetailInfoService;
import com.uniora.auth_service.enums.user.VerificationStatus;
import com.uniora.shared_library.config.security.jwt.JwtService;
import com.uniora.auth_service.dto.req.AuthReq;
import com.uniora.auth_service.dto.req.ChangePasswordReq;
import com.uniora.auth_service.dto.req.LogoutReq;
import com.uniora.auth_service.dto.req.RefreshTokenReq;
import com.uniora.auth_service.dto.req.RegisterReq;
import com.uniora.auth_service.dto.res.AuthRes;
import com.uniora.auth_service.entity.Role;
import com.uniora.auth_service.entity.User;
import com.uniora.auth_service.entity.UserRole;
import com.uniora.auth_service.enums.Message;
import com.uniora.auth_service.enums.user.UserStatus;
import com.uniora.auth_service.enums.user.UserType;
import com.uniora.auth_service.repo.RoleRepository;
import com.uniora.auth_service.repo.UserRepository;
import com.uniora.auth_service.repo.UserRoleRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceAlreadyExistsException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.exception.UnauthorizedException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import io.jsonwebtoken.Claims;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor @Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticatedUser authenticatedUser;
    private final UserDetailInfoService userDetailInfoService;
    private final String className = this.getClass().getName();

    public AuthRes authenticate(AuthReq authReq, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        User user = userRepository.findByUsername(authReq.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException(Message.INVALID, "username"));
        validateUser(user);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authReq.getUsername(), authReq.getPassword()));

        if (authentication != null && authentication.isAuthenticated()) {
            return handleAuthentication(user, authentication);
        }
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
                .status(UserStatus.ACTIVE.getCode())
                .emailVerified(true)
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
        if (req.getBearerToken() != null) {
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
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, authenticatedUser.getId(),  "User");
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BadRequestException(Message.INVALID, "current password");
        }
        validatePasswordMatch(req.getNewPassword(), req.getConfirmPassword());
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
        return true;
    }

    private void validateUser(User user) {
        UserStatus status = UserStatus.fromCode(user.getStatus());
        if (UserStatus.DELETED.equals(status))
            throw new UnauthorizedException("This account is no longer available.");
        if (UserStatus.INACTIVE.equals(status))
            throw new UnauthorizedException("This account is currently inactive.");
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
