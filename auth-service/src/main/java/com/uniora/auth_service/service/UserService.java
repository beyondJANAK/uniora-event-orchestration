package com.uniora.auth_service.service;

import com.uniora.auth_service.dto.req.ProfileUpdateReq;
import com.uniora.auth_service.dto.res.ProfileRes;
import com.uniora.auth_service.entity.User;
import com.uniora.auth_service.repo.UserRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final String className = this.getClass().getName();
    private final AuthenticatedUser authenticatedUser;

    public ProfileRes getMyProfile(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, authenticatedUser.getId(), "User");
        return ProfileRes.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .profileImageId(user.getProfileImageId())
                .build();
    }

    @Transactional
    public Long updateProfile(ProfileUpdateReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        User user = EntityLookupUtil.findByIdOrThrow(userRepository, authenticatedUser.getId(), "User");
        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            user.setFullName(req.getFullName());
        }
        if (req.getPhoneNumber() != null) {
            user.setPhoneNumber(req.getPhoneNumber());
        }
        if (req.getProfileImageId() != null) {
            user.setProfileImageId(req.getProfileImageId());
        }
        return userRepository.save(user).getId();
    }
}
