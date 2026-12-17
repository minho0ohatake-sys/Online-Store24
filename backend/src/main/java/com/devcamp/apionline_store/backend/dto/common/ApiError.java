package com.devcamp.apionline_store.backend.dto.common;

import java.time.LocalDateTime;
import java.util.List;

public record ApiError(
        LocalDateTime timestamp,
        int status,
        String message,
        String path,
        List<FieldErrorItem> errors
) {
    public static ApiError of(int status, String message, String path, List<FieldErrorItem> errors) {
        return new ApiError(LocalDateTime.now(), status, message, path, errors);
    }
}
