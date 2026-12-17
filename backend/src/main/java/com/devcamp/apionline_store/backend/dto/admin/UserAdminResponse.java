package com.devcamp.apionline_store.backend.dto.admin;

import java.time.LocalDateTime;
import java.util.List;

public record UserAdminResponse(
        Long id,
        String username,
        String fullName,
        String email,
        String phone,
        boolean enabled,
        List<String> roles,
        LocalDateTime lastLoginAt,
        LocalDateTime createdAt
) {
}
