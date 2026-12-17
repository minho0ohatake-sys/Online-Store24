package com.devcamp.apionline_store.backend.dto.customer;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        Long userId,
        String username,
        String lastName,
        String firstName,
        String fullName,
        String phoneNumber,
        String email,
        String address,
        String city,
        String district,
        String ward,
        String country,
        LocalDateTime createdAt
) {
}
