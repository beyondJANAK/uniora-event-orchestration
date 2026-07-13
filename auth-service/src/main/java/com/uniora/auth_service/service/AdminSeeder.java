package com.uniora.auth_service.service;

import com.uniora.auth_service.entity.Role;
import com.uniora.auth_service.entity.User;
import com.uniora.auth_service.entity.UserRole;
import com.uniora.auth_service.enums.user.UserStatus;
import com.uniora.auth_service.enums.user.UserType;
import com.uniora.auth_service.repo.RoleRepository;
import com.uniora.auth_service.repo.UserRepository;
import com.uniora.auth_service.repo.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeeder {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String adminUsername = "admin";

    @Value("${app.admin.password:admin@123}")
    private String adminPassword = "admin@123";

    @Value("${app.admin.email:admin@uniora.com}")
    private String adminEmail = "admin@gmail.com";

    @Value("${app.admin.full-name:System Administrator}")
    private String adminFullName = "ADMIN";

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedAdmin() {
        try {
            Role adminRole = ensureAdminRole();
            ensureDefaultRoles();
            User adminUser = ensureAdminUser();
            ensureUserRoleMapping(adminUser, adminRole);
            log.info("Admin seeder completed successfully");
        } catch (Exception e) {
            log.error("Admin seeder failed: {}", e.getMessage(), e);
        }
    }

    private Role ensureAdminRole() {
        Optional<Role> existing = roleRepository.findByRoleCode("SUPER_ADMIN");
        if (existing.isPresent()) {
            log.debug("Admin role already exists (id={})", existing.get().getId());
            return existing.get();
        }

        Role role = new Role();
        role.setRoleCode("SUPER_ADMIN");
        role.setRoleName("Admin");
        role.setDescription("System administrator with full access");
        role.setActive(true);
        role.setCreatedDate(LocalDateTime.now());
        role.setCreatedBy(0L); // system
        role.setModifiedDate(LocalDateTime.now());
        role.setModifiedBy(0L);

        role = roleRepository.save(role);
        log.info("Created ADMIN role (id={})", role.getId());
        return role;
    }

    private void ensureDefaultRoles() {
        createRoleIfAbsent("CUSTOMER", "Customer", "Regular customer / event attendee");
        createRoleIfAbsent("EVENT_ORGANIZER", "Event Organizer", "Event organizer (requires verification)");
        createRoleIfAbsent("EVENT_MANAGER", "Event Manager", "Event manager");
        createRoleIfAbsent("VOLUNTEER", "Volunteer", "Volunteer");
        createRoleIfAbsent("GATE_KEEPER", "Gate Keeper", "Gate keeper");
    }

    private void createRoleIfAbsent(String code, String name, String description) {
        if (roleRepository.findByRoleCode(code).isPresent()) return;

        Role role = new Role();
        role.setRoleCode(code);
        role.setRoleName(name);
        role.setDescription(description);
        role.setActive(true);
        role.setCreatedDate(LocalDateTime.now());
        role.setCreatedBy(0L);
        role.setModifiedDate(LocalDateTime.now());
        role.setModifiedBy(0L);

        roleRepository.save(role);
        log.info("Created {} role", code);
    }

    private User ensureAdminUser() {
        Optional<User> existing = userRepository.findByUsername(adminUsername);
        if (existing.isPresent()) {
            log.debug("Admin user already exists (id={})", existing.get().getId());
            return existing.get();
        }

        User user = new User();
        user.setUsername(adminUsername);
        user.setEmail(adminEmail);
        user.setPassword(passwordEncoder.encode(adminPassword));
        user.setFullName(adminFullName);
        user.setUserType(UserType.SUPER_ADMIN);
        user.setStatus(UserStatus.ACTIVE.getCode());
        user.setActive(true);
        user.setEmailVerified(true);
        user.setCreatedDate(LocalDateTime.now());
        user.setCreatedBy(0L);
        user.setModifiedDate(LocalDateTime.now());
        user.setModifiedBy(0L);

        user = userRepository.save(user);
        log.info("Created admin user '{}' (id={})", adminUsername, user.getId());
        return user;
    }

    private void ensureUserRoleMapping(User user, Role role) {
        boolean exists = userRoleRepository.existsByUserIdAndRoleId(user.getId(), role.getId());
        if (exists) {
            log.debug("Admin user-role mapping already exists");
            return;
        }

        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(role);
        userRole.setActive(true);
        userRole.setCreatedDate(LocalDateTime.now());
        userRole.setCreatedBy(0L);
        userRole.setModifiedDate(LocalDateTime.now());
        userRole.setModifiedBy(0L);

        userRoleRepository.save(userRole);
        log.info("Assigned ADMIN role to user '{}'", user.getUsername());
    }
}
