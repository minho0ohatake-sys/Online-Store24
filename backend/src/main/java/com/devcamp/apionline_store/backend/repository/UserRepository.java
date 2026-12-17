package com.devcamp.apionline_store.backend.repository;

import com.devcamp.apionline_store.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    Optional<User> findByUsernameAndDeletedFalse(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"roles"})
    @Query("""
            select u from User u
            where u.deleted = false
              and (:search is null or lower(u.username) like lower(concat('%', :search, '%'))
                   or lower(u.fullName) like lower(concat('%', :search, '%')))
            """)
    Page<User> searchAdmin(@Param("search") String search, Pageable pageable);
}
