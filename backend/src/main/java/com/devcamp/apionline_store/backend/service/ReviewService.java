package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.dto.common.PageResponse;
import com.devcamp.apionline_store.backend.dto.review.ReviewRequest;
import com.devcamp.apionline_store.backend.dto.review.ReviewResponse;
import com.devcamp.apionline_store.backend.entity.*;
import com.devcamp.apionline_store.backend.exception.ApiException;
import com.devcamp.apionline_store.backend.repository.OrderRepository;
import com.devcamp.apionline_store.backend.repository.ProductRepository;
import com.devcamp.apionline_store.backend.repository.ReviewRepository;
import com.devcamp.apionline_store.backend.repository.UserRepository;
import com.devcamp.apionline_store.backend.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository, ProductRepository productRepository,
                         OrderRepository orderRepository, UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> productReviews(Long productId, int page, int size) {
        Product product = productRepository.findByIdAndDeletedFalse(productId)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy sản phẩm"));
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Review> reviews = reviewRepository.findByProductIdAndDeletedFalse(product.getId(), pageable);
        return PageResponse.of(reviews.map(this::toResponse));
    }

    @Transactional
    public ReviewResponse create(ReviewRequest request, UserPrincipal principal) {
        Product product = productRepository.findByIdAndDeletedFalse(request.productId())
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy sản phẩm"));

        List<Long> purchasedOrders = orderRepository.findPurchasedOrderIds(
                principal.getId(), product.getId(), OrderStatus.COMPLETED);
        if (purchasedOrders.isEmpty()) {
            throw ApiException.forbidden("Bạn chỉ được đánh giá sản phẩm đã mua và đơn đã hoàn thành");
        }

        Review review = reviewRepository.findByUserIdAndProductId(principal.getId(), product.getId())
                .orElseGet(Review::new);
        if (review.getId() != null && !Boolean.TRUE.equals(review.getDeleted())) {
            throw ApiException.conflict("Bạn đã đánh giá sản phẩm này");
        }

        User user = userRepository.findByIdAndDeletedFalse(principal.getId())
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy tài khoản"));
        review.setProduct(product);
        review.setUser(user);
        review.setOrder(orderRepository.getReferenceById(purchasedOrders.get(0)));
        review.setRating(request.rating().byteValue());
        review.setComment(request.comment());
        review.setDeleted(false);
        reviewRepository.save(review);

        recalculateRating(product.getId());
        return toResponse(reviewRepository.findByIdAndUserIdAndDeletedFalse(review.getId(), principal.getId())
                .orElse(review));
    }

    @Transactional
    public ReviewResponse update(Long id, ReviewRequest request, UserPrincipal principal) {
        Review review = reviewRepository.findByIdAndUserIdAndDeletedFalse(id, principal.getId())
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy đánh giá của bạn"));
        review.setRating(request.rating().byteValue());
        review.setComment(request.comment());
        reviewRepository.save(review);
        recalculateRating(review.getProduct().getId());
        return toResponse(review);
    }

    @Transactional
    public void delete(Long id, UserPrincipal principal) {
        Review review = reviewRepository.findByIdAndUserIdAndDeletedFalse(id, principal.getId())
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy đánh giá của bạn"));
        review.setDeleted(true);
        reviewRepository.save(review);
        recalculateRating(review.getProduct().getId());
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> adminSearch(Long productId, Integer rating, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.of(reviewRepository.searchAdmin(productId, rating, pageable).map(this::toResponse));
    }

    @Transactional
    public void adminDelete(Long id) {
        Review review = reviewRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy đánh giá"));
        review.setDeleted(true);
        reviewRepository.save(review);
        recalculateRating(review.getProduct().getId());
    }

    @Transactional
    public void recalculateRating(Long productId) {
        Product product = productRepository.findByIdAndDeletedFalse(productId)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy sản phẩm"));
        List<Object[]> stats = reviewRepository.ratingStats(productId);
        if (stats.isEmpty() || stats.get(0)[0] == null) {
            product.setRatingAvg(BigDecimal.ZERO);
            product.setReviewCount(0);
        } else {
            Object[] row = stats.get(0);
            product.setRatingAvg(BigDecimal.valueOf(((Number) row[0]).doubleValue())
                    .setScale(1, RoundingMode.HALF_UP));
            product.setReviewCount(((Number) row[1]).intValue());
        }
        productRepository.save(product);
    }

    public ReviewResponse toResponse(Review review) {
        return new ReviewResponse(review.getId(), review.getProduct().getId(), review.getProduct().getProductName(),
                review.getUser().getId(), review.getUser().getFullName(), review.getRating().intValue(),
                review.getComment(), review.getCreatedAt());
    }
}
