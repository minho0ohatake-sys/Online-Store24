package com.devcamp.apionline_store.backend.controller;

import com.devcamp.apionline_store.backend.dto.common.PageResponse;
import com.devcamp.apionline_store.backend.dto.order.CreateOrderResponse;
import com.devcamp.apionline_store.backend.dto.order.OrderCreateRequest;
import com.devcamp.apionline_store.backend.dto.order.OrderResponse;
import com.devcamp.apionline_store.backend.security.UserPrincipal;
import com.devcamp.apionline_store.backend.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    public ResponseEntity<CreateOrderResponse> create(@Valid @RequestBody OrderCreateRequest request,
                                                      @AuthenticationPrincipal UserPrincipal principal,
                                                      HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.create(request, principal, clientIp(httpRequest)));
    }

    @GetMapping("/me/orders")
    public ResponseEntity<PageResponse<OrderResponse>> myOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderService.myOrders(principal, page, size));
    }

    @GetMapping("/me/orders/{id}")
    public ResponseEntity<OrderResponse> myOrder(@PathVariable Long id,
                                                 @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(orderService.myOrder(id, principal));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
