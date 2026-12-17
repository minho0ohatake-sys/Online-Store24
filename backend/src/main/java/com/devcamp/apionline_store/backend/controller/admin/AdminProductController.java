package com.devcamp.apionline_store.backend.controller.admin;

import com.devcamp.apionline_store.backend.dto.common.MessageResponse;
import com.devcamp.apionline_store.backend.dto.common.PageResponse;
import com.devcamp.apionline_store.backend.dto.product.AdminProductResponse;
import com.devcamp.apionline_store.backend.dto.product.ProductRequest;
import com.devcamp.apionline_store.backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<AdminProductResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long productLineId,
            @RequestParam(required = false) String vendor,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String sort) {
        return ResponseEntity.ok(productService.adminSearch(search, productLineId, vendor, inStock, page, size, sort));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminProductResponse> detail(@PathVariable Long id) {
        return ResponseEntity.ok(productService.adminGet(id));
    }

    @PostMapping
    public ResponseEntity<AdminProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdminProductResponse> update(@PathVariable Long id,
                                                       @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        productService.softDelete(id);
        return ResponseEntity.ok(new MessageResponse("Đã xóa sản phẩm"));
    }
}
