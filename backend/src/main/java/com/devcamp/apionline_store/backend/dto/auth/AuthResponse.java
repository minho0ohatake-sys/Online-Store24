package com.devcamp.apionline_store.backend.dto.auth;

import java.time.LocalDateTime;

public record AuthResponse(
        String token,
        String tokenType,
        LocalDateTime expiresAt,
        UserResponse user
) {
}
