package com.devcamp.apionline_store.backend.dto.product;

public record ProductImageResponse(Long id, String imageUrl, String altText, Integer sortOrder, boolean primary) {
}
