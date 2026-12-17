package com.devcamp.apionline_store.backend.repository;

import com.devcamp.apionline_store.backend.entity.ProductLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductLineRepository extends JpaRepository<ProductLine, Long> {
    Optional<ProductLine> findByProductLineIgnoreCase(String productLine);
}
