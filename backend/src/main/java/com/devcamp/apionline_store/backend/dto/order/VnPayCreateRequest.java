package com.devcamp.apionline_store.backend.dto.order;

import jakarta.validation.constraints.NotNull;

public record VnPayCreateRequest(@NotNull(message = "Mã đơn hàng không được để trống") Long orderId) {
}
