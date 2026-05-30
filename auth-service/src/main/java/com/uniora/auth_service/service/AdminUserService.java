package com.uniora.auth_service.service;

import com.uniora.auth_service.dto.res.UserRes;
import com.uniora.auth_service.entity.Role;
import com.uniora.auth_service.entity.User;
import com.uniora.auth_service.entity.UserRole;
import com.uniora.auth_service.enums.user.UserStatus;
import com.uniora.auth_service.enums.user.UserType;
import com.uniora.auth_service.repo.RoleRepository;
import com.uniora.auth_service.repo.UserRepository;
import com.uniora.auth_service.repo.UserRoleRepository;
import com.uniora.shared_library.dto.req.SearchFilter;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class AdminUserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserRes> getAllUsers(SearchFilter req) {
        return userRepository.getAllUsers(req.getSearchValue()).stream().map(this::mapToRes).collect(Collectors.toList());
    }

    public UserRes getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToRes(user);
    }

    @Transactional
    public void changeUserRole(Long userId, String newRoleCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Role newRole = roleRepository.findByRoleCode(newRoleCode)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + newRoleCode));

        userRoleRepository.findByUserId(userId).forEach(ur -> ur.setActive(false));

        UserRole userRole = UserRole.builder().user(user).role(newRole).build();
        userRole.setActive(true);
        userRoleRepository.save(userRole);

        user.setUserType(UserType.valueOf(newRoleCode));
        userRepository.save(user);
    }

    public void toggleUserStatus(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setStatus(active ? UserStatus.ACTIVE.getCode() : UserStatus.INACTIVE.getCode());
        userRepository.save(user);
    }

    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setStatus(UserStatus.DELETED.getCode());
        userRepository.save(user);
    }

    public void resetPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private UserRes mapToRes(User user) {
        List<Role> roles = userRepository.getRoleList(user.getId());
        String roleName = roles.isEmpty() ? null : roles.stream().map(Role::getRoleName).collect(Collectors.joining(","));
        return UserRes.builder()
                .id(user.getId()).username(user.getUsername()).email(user.getEmail())
                .fullName(user.getFullName()).phoneNumber(user.getPhoneNumber())
                .userType(user.getUserType().name()).role(roleName)
                .status(user.getStatus()).emailVerified(user.isEmailVerified())
                .createdDate(user.getCreatedDate())
                .build();
    }
}
