package com.uniora.auth_service.repo;

import com.uniora.auth_service.entity.Role;
import com.uniora.auth_service.entity.User;
import com.uniora.auth_service.enums.user.UserType;
import com.uniora.auth_service.enums.user.VerificationStatus;
import com.uniora.shared_library.base.repository.GenericRepo;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends GenericRepo<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    @Query(nativeQuery = true, value = """
        SELECT r.*
        FROM user_role ur
        JOIN role r ON ur.role_id = r.id
        WHERE ur.user_id = ?1 AND ur.is_active
    """)
    List<Role> getRoleList(Long userId);

    @Query(nativeQuery = true, value = """
        SELECT *
        FROM users u
        where (?1 is null or (u.username ilike concat('%', ?1, '%'))
                          or (u.email ilike concat('%', ?1, '%'))
                          or (u.full_name ilike concat('%', ?1, '%'))
              )
    """)
    List<User> getAllUsers(String searchValue);

    // Find pending organizers with search
    @Query("SELECT u FROM User u WHERE u.userType = 'ORGANIZER' " +
            "AND u.verificationStatus = 'PENDING' " +
            "AND (:search IS NULL OR :search = '' " +
            "     OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "     OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "     OR LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<User> fetchAllOrganizers(String search);

    // Count pending
    long countByUserTypeAndVerificationStatus(UserType userType, VerificationStatus status);

    List<User> findByUserTypeAndStatus(UserType userType, int status);
}
