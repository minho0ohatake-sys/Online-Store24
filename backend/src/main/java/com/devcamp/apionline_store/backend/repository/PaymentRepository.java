package com.devcamp.apionline_store.backend.repository;

import com.devcamp.apionline_store.backend.entity.Payment;
import com.devcamp.apionline_store.backend.entity.PaymentTxnStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @EntityGraph(attributePaths = {"order", "order.customer", "customer"})
    Optional<Payment> findByCheckNumber(String checkNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.checkNumber = :checkNumber")
    Optional<Payment> findByCheckNumberForUpdate(@Param("checkNumber") String checkNumber);

    List<Payment> findByOrderIdOrderByIdDesc(Long orderId);

    List<Payment> findByOrderIdAndStatus(Long orderId, PaymentTxnStatus status);

    long countByOrderIdAndStatus(Long orderId, PaymentTxnStatus status);
}
