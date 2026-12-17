package com.devcamp.apionline_store.backend.repository;

import com.devcamp.apionline_store.backend.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"customer", "customer.user", "details", "details.product"})
    Optional<Order> findByOrderCode(String orderCode);

    boolean existsByOrderCode(String orderCode);

    @EntityGraph(attributePaths = {"customer", "customer.user", "details", "details.product"})
    Optional<Order> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"customer"})
    Page<Order> findByCustomerUserId(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer"})
    Optional<Order> findByIdAndCustomerUserId(Long id, Long userId);

    @EntityGraph(attributePaths = {"customer"})
    @Query("""
            select o from Order o
            where (:status is null or o.status = :status)
              and (:paymentStatus is null or o.paymentStatus = :paymentStatus)
              and (:from is null or o.orderDate >= :from)
              and (:to is null or o.orderDate < :to)
            """)
    Page<Order> searchAdmin(@Param("status") OrderStatus status,
                            @Param("paymentStatus") OrderPaymentStatus paymentStatus,
                            @Param("from") LocalDateTime from,
                            @Param("to") LocalDateTime to,
                            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select count(d) from OrderDetail d
            where d.order.customer.user.id = :userId
              and d.product.id = :productId
              and d.order.status = :status
            """)
    long countPurchasedProduct(@Param("userId") Long userId,
                               @Param("productId") Long productId,
                               @Param("status") OrderStatus status);

    @Query("""
            select d.order.id from OrderDetail d
            where d.order.customer.user.id = :userId
              and d.product.id = :productId
              and d.order.status = :status
            order by d.order.orderDate desc
            """)
    List<Long> findPurchasedOrderIds(@Param("userId") Long userId,
                                     @Param("productId") Long productId,
                                     @Param("status") OrderStatus status);

    List<Order> findByPaymentMethodAndPaymentStatusAndStatusAndOrderDateBefore(
            PaymentMethod paymentMethod,
            OrderPaymentStatus paymentStatus,
            OrderStatus status,
            LocalDateTime before);

    long countByStatus(OrderStatus status);

    long countByOrderDateGreaterThanEqual(LocalDateTime from);
}
