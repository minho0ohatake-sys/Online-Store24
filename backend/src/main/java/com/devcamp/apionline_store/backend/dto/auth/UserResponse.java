package com.devcamp.apionline_store.backend.dto.auth;

import java.util.List;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        String email,
        String phone,
        boolean enabled,
        List<String> roles
) {
}
