package com.devcamp.apionline_store.backend.controller;

import com.devcamp.apionline_store.backend.dto.common.MessageResponse;
import com.devcamp.apionline_store.backend.dto.common.PageResponse;
import com.devcamp.apionline_store.backend.dto.review.ReviewRequest;
import com.devcamp.apionline_store.backend.dto.review.ReviewResponse;
import com.devcamp.apionline_store.backend.security.UserPrincipal;
import com.devcamp.apionline_store.backend.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/api/products/{productId}/reviews")
    public ResponseEntity<PageResponse<ReviewResponse>> list(@PathVariable Long productId,
                                                             @RequestParam(defaultValue = "0") int page,
                                                             @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reviewService.productReviews(productId, page, size));
    }

    @PostMapping("/api/me/reviews")
    public ResponseEntity<ReviewResponse> create(@Valid @RequestBody ReviewRequest request,
                                                 @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(request, principal));
    }

    @PutMapping("/api/me/reviews/{id}")
    public ResponseEntity<ReviewResponse> update(@PathVariable Long id,
                                                 @Valid @RequestBody ReviewRequest request,
                                                 @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reviewService.update(id, request, principal));
    }

    @DeleteMapping("/api/me/reviews/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id,
                                                  @AuthenticationPrincipal UserPrincipal principal) {
        reviewService.delete(id, principal);
        return ResponseEntity.ok(new MessageResponse("Đã xóa đánh giá"));
    }
}
