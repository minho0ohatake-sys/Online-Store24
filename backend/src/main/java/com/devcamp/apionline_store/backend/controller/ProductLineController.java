package com.devcamp.apionline_store.backend.controller;

import com.devcamp.apionline_store.backend.dto.product.ProductLineResponse;
import com.devcamp.apionline_store.backend.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/product-lines")
public class ProductLineController {

    private final ProductService productService;

    public ProductLineController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductLineResponse>> list() {
        return ResponseEntity.ok(productService.getProductLines());
    }
}
