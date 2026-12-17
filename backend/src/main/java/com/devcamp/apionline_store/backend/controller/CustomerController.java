package com.devcamp.apionline_store.backend.controller;

import com.devcamp.apionline_store.backend.dto.customer.CustomerResponse;
import com.devcamp.apionline_store.backend.dto.order.CustomerInfoRequest;
import jakarta.validation.Valid;
import com.devcamp.apionline_store.backend.security.UserPrincipal;
import com.devcamp.apionline_store.backend.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/profile")
    public ResponseEntity<CustomerResponse> profile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(customerService.getMyProfile(principal));
    }

    @PutMapping("/profile")
    public ResponseEntity<CustomerResponse> updateProfile(@Valid @RequestBody CustomerInfoRequest request,
                                                          @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(customerService.updateMyProfile(principal, request));
    }
}
