package com.devcamp.apionline_store.backend.repository;

import com.devcamp.apionline_store.backend.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @EntityGraph(attributePaths = {"user"})
    Page<Review> findByProductIdAndDeletedFalse(Long productId, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "product"})
    Optional<Review> findByUserIdAndProductId(Long userId, Long productId);

    @EntityGraph(attributePaths = {"user", "product"})
    Optional<Review> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"user", "product"})
    Optional<Review> findByIdAndUserIdAndDeletedFalse(Long id, Long userId);

    @Query("select avg(r.rating), count(r) from Review r where r.product.id = :productId and r.deleted = false")
    List<Object[]> ratingStats(@Param("productId") Long productId);

    @EntityGraph(attributePaths = {"user", "product"})
    @Query("""
            select r from Review r
            where r.deleted = false
              and (:productId is null or r.product.id = :productId)
              and (:rating is null or r.rating = :rating)
            """)
    Page<Review> searchAdmin(@Param("productId") Long productId,
                             @Param("rating") Integer rating,
                             Pageable pageable);
}
