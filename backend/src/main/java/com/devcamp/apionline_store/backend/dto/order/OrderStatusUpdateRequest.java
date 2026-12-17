package com.devcamp.apionline_store.backend.dto.order;

import com.devcamp.apionline_store.backend.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderStatusUpdateRequest(
        @NotNull(message = "Trạng thái không được để trống") OrderStatus status,
        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự") String note
) {
}
