package com.uniora.auth_service.repo;

import com.uniora.auth_service.entity.Role;
import com.uniora.auth_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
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
}
