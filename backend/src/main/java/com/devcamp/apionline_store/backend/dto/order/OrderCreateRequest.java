package com.devcamp.apionline_store.backend.dto.order;

import com.devcamp.apionline_store.backend.entity.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderCreateRequest(
        @NotNull(message = "Thông tin người mua không được để trống")
        @Valid
        CustomerInfoRequest customer,

        @NotEmpty(message = "Giỏ hàng không được để trống")
        @Valid
        List<OrderItemRequest> items,

        @NotNull(message = "Phương thức thanh toán không được để trống")
        PaymentMethod paymentMethod,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String comments
) {
}
