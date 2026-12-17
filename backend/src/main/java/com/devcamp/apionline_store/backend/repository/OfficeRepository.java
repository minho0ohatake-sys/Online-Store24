package com.devcamp.apionline_store.backend.repository;

import com.devcamp.apionline_store.backend.entity.Office;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfficeRepository extends JpaRepository<Office, Long> {
}
