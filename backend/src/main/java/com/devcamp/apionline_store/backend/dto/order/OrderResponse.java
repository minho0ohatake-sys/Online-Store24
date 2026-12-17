package com.devcamp.apionline_store.backend.dto.order;

import com.devcamp.apionline_store.backend.entity.OrderPaymentStatus;
import com.devcamp.apionline_store.backend.entity.OrderStatus;
import com.devcamp.apionline_store.backend.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderCode,
        String customerName,
        String customerPhone,
        OrderStatus status,
        PaymentMethod paymentMethod,
        OrderPaymentStatus paymentStatus,
        BigDecimal subtotal,
        BigDecimal shippingFee,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        String comments,
        LocalDateTime orderDate,
        LocalDateTime requiredDate,
        LocalDateTime shippedDate,
        List<OrderDetailResponse> items
) {
}
