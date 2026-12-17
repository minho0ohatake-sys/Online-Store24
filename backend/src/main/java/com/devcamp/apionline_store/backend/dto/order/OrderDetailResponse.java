package com.devcamp.apionline_store.backend.dto.order;

import java.math.BigDecimal;

public record OrderDetailResponse(
        Long productId,
        String productCode,
        String productName,
        String imageUrl,
        Integer quantity,
        BigDecimal priceEach,
        BigDecimal lineTotal
) {
}
