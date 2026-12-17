package com.devcamp.apionline_store.backend.controller.admin;

import com.devcamp.apionline_store.backend.dto.common.MessageResponse;
import com.devcamp.apionline_store.backend.dto.common.PageResponse;
import com.devcamp.apionline_store.backend.dto.customer.CustomerRequest;
import com.devcamp.apionline_store.backend.dto.customer.CustomerResponse;
import com.devcamp.apionline_store.backend.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {

    private final CustomerService customerService;

    public AdminCustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<CustomerResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(customerService.adminSearch(search, page, size));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.adminCreate(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.adminUpdate(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        customerService.adminDelete(id);
        return ResponseEntity.ok(new MessageResponse("Đã xóa khách hàng"));
    }
}
