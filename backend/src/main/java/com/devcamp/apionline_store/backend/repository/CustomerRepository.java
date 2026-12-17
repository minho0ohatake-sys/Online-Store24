package com.devcamp.apionline_store.backend.repository;

import com.devcamp.apionline_store.backend.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    @EntityGraph(attributePaths = {"user"})
    Optional<Customer> findByUserId(Long userId);

    Optional<Customer> findByIdAndDeletedFalse(Long id);

    @Query("""
            select c from Customer c
            where c.deleted = false
              and (:search is null or lower(concat(c.lastName, ' ', c.firstName)) like lower(concat('%', :search, '%'))
                   or c.phoneNumber like concat('%', :search, '%'))
            """)
    Page<Customer> search(@Param("search") String search, Pageable pageable);
}
