package com.uniora.auth_service.service;

import com.uniora.auth_service.dto.res.UserInternalRes;
import com.uniora.auth_service.entity.User;
import com.uniora.auth_service.enums.LinkKind;
import com.uniora.auth_service.repo.UserRepository;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InternalUserService {

    private final UserRepository userRepository;
    private final LoginAttemptService loginAttemptService;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    public UserInternalRes getUserById(Long id) {
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, id, "User");
        return UserInternalRes.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .username(user.getUsername())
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
