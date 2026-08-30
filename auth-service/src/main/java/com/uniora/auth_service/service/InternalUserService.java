package com.uniora.auth_service.service;

import com.uniora.auth_service.dto.res.UserInternalRes;
import com.uniora.auth_service.entity.User;
import com.uniora.auth_service.enums.LinkKind;
import com.uniora.auth_service.enums.user.UserStatus;
import com.uniora.auth_service.enums.user.UserType;
import com.uniora.auth_service.repo.UserRepository;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RefreshScope
@RequiredArgsConstructor
public class InternalUserService {

    private final UserRepository userRepository;
    private final LoginAttemptService loginAttemptService;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    public UserInternalRes getUserById(Long id) {
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, id, "User");
        return toRes(user);
    }

    public List<UserInternalRes> listByType(String userType) {
        UserType type;
        try {
            type = UserType.valueOf(userType);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unknown user type: " + userType);
        }
        return userRepository.findByUserTypeAndStatus(type, UserStatus.ACTIVE.getCode())
                .stream().map(this::toRes).toList();
    }

    public UserInternalRes searchByEmailOrPhone(String query) {
        return userRepository.findByEmail(query)
                .or(() -> userRepository.findByPhoneNumber(query))
                .map(this::toRes)
                .orElse(null);
    }

    private UserInternalRes toRes(User user) {
        return UserInternalRes.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .username(user.getUsername())
                .phoneNumber(user.getPhoneNumber())
                .userType(user.getUserType().name())
                .verificationStatus(user.getVerificationStatus() != null ? user.getVerificationStatus().name() : null)
                .active(user.getStatus() == UserStatus.ACTIVE.getCode())
                .build();
    }

    public String generateActivationLink(Long userId, String kind) {
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, userId, "User");
        LinkKind linkKind;
        try {
            linkKind = LinkKind.valueOf(kind);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unknown link kind: " + kind);
        }

        return switch (linkKind) {
            case SET_PASSWORD ->
                    frontendUrl + "/set-password?token=" + loginAttemptService.storeActivationToken(user.getUsername());
            case RESET_PASSWORD ->
                    frontendUrl + "/set-password?token=" + loginAttemptService.storePasswordResetToken(user.getUsername());
            case VERIFY_EMAIL ->
                    frontendUrl + "/verify-email?token=" + loginAttemptService.storeEmailVerifyToken(user.getId());
        };
    }
}
