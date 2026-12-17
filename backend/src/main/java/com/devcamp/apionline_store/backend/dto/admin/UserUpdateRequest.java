package com.devcamp.apionline_store.backend.dto.admin;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UserUpdateRequest(
        @NotNull(message = "Trạng thái không được để trống") Boolean enabled,
        List<String> roles
) {
}
