package com.devcamp.apionline_store.backend.dto.order;

public record CreateOrderResponse(OrderResponse order, String paymentUrl) {
}
