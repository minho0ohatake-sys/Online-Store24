package com.devcamp.apionline_store.backend.controller;

import com.devcamp.apionline_store.backend.config.VnPayConfig;
import com.devcamp.apionline_store.backend.dto.order.PaymentResultResponse;
import com.devcamp.apionline_store.backend.dto.order.VnPayCreateRequest;
import com.devcamp.apionline_store.backend.security.UserPrincipal;
import com.devcamp.apionline_store.backend.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/payments/vnpay")
public class PaymentController {

    private final PaymentService paymentService;
    private final VnPayConfig vnPayConfig;

    @Value("${app.vnpay.frontend-result-url}")
    private String frontendResultUrl;

    public PaymentController(PaymentService paymentService, VnPayConfig vnPayConfig) {
        this.paymentService = paymentService;
        this.vnPayConfig = vnPayConfig;
    }

    @GetMapping("/return")
    public ResponseEntity<Void> returnUrl(@RequestParam Map<String, String> params) {
        PaymentResultResponse result = vnPayConfig.isUpdateOnReturn()
                ? paymentService.processCallback(params)
                : paymentService.verifyReturnOnly(params);
        URI redirect = UriComponentsBuilder.fromUriString(frontendResultUrl)
                .queryParam("orderCode", result.orderCode() == null ? "" : result.orderCode())
                .queryParam("success", result.success())
                .queryParam("responseCode", result.responseCode() == null ? "" : result.responseCode())
                .queryParam("message", result.message())
                .build().encode().toUri();
        return ResponseEntity.status(HttpStatus.FOUND).location(redirect).build();
    }

    @GetMapping("/ipn")
    public ResponseEntity<Map<String, String>> ipn(@RequestParam Map<String, String> params) {
        PaymentResultResponse result = paymentService.processCallback(params);
        String message = switch (result.rspCode()) {
            case "00" -> "Confirm Success";
            case "01" -> "Order not Found";
            case "02" -> "Order already confirmed";
            case "03" -> "Invalid Amount";
            case "04" -> "Invalid Checksum";
            default -> "Unknown error";
        };
        return ResponseEntity.ok(Map.of("RspCode", result.rspCode(), "Message", message));
    }

    @PostMapping("/create-url")
    public ResponseEntity<Map<String, String>> createUrl(@Valid @RequestBody VnPayCreateRequest request,
                                                         @AuthenticationPrincipal UserPrincipal principal,
                                                         HttpServletRequest httpRequest) {
        String url = paymentService.createRetryUrl(request.orderId(), principal, clientIp(httpRequest));
        return ResponseEntity.ok(Map.of("paymentUrl", url));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
