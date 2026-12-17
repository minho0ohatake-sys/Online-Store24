package com.devcamp.apionline_store.backend.dto.product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record AdminProductResponse(
        Long id,
        String productCode,
        String productName,
        String productDescription,
        Long productLineId,
        String productLine,
        String productScale,
        String productVendor,
        Integer quantityInStock,
        BigDecimal buyPrice,
        BigDecimal price,
        BigDecimal salePrice,
        String imageUrl,
        BigDecimal ratingAvg,
        Integer reviewCount,
        boolean featured,
        boolean deleted,
        List<ProductImageResponse> images,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
