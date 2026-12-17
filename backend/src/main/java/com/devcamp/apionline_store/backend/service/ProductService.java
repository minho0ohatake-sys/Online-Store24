package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.dto.common.PageResponse;
import com.devcamp.apionline_store.backend.dto.product.*;
import com.devcamp.apionline_store.backend.entity.Product;
import com.devcamp.apionline_store.backend.entity.ProductImage;
import com.devcamp.apionline_store.backend.entity.ProductLine;
import com.devcamp.apionline_store.backend.exception.ApiException;
import com.devcamp.apionline_store.backend.repository.ProductImageRepository;
import com.devcamp.apionline_store.backend.repository.ProductLineRepository;
import com.devcamp.apionline_store.backend.repository.ProductRepository;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductLineRepository productLineRepository;
    private final ProductImageRepository productImageRepository;

    public ProductService(ProductRepository productRepository, ProductLineRepository productLineRepository,
                          ProductImageRepository productImageRepository) {
        this.productRepository = productRepository;
        this.productLineRepository = productLineRepository;
        this.productImageRepository = productImageRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String search, Long productLineId, String vendor,
                                                BigDecimal minPrice, BigDecimal maxPrice,
                                                BigDecimal minRating, Boolean inStock, Boolean featured,
                                                int page, int size, String sort) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), clampSize(size), buildSort(sort));
        Specification<Product> specification = buildSpecification(search, productLineId, vendor, minPrice,
                maxPrice, minRating, inStock, featured);
        Page<Product> result = productRepository.findAll(specification, pageable);
        return PageResponse.of(result.map(p -> toResponse(p, false)));
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        Product product = productRepository.findWithLineAndImagesByIdAndDeletedFalse(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy sản phẩm"));
        return toResponse(product, true);
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminProductResponse> adminSearch(String search, Long productLineId, String vendor,
                                                          Boolean inStock, int page, int size, String sort) {
        Specification<Product> specification = buildSpecification(search, productLineId, vendor, null,
                null, null, inStock, null);
        Page<Product> result = productRepository.findAll(specification,
                PageRequest.of(Math.max(page, 0), clampSize(size), buildSort(sort)));
        return PageResponse.of(result.map(this::toAdminResponse));
    }

    @Transactional(readOnly = true)
    public AdminProductResponse adminGet(Long id) {
        Product product = productRepository.findWithLineAndImagesByIdAndDeletedFalse(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy sản phẩm"));
        return toAdminResponse(product);
    }

    @Transactional
    public AdminProductResponse create(ProductRequest request) {
        validatePrice(request);
        if (productRepository.existsByProductCode(request.productCode().trim())) {
            throw ApiException.conflict("Mã sản phẩm đã tồn tại");
        }
        Product product = new Product();
        apply(product, request);
        productRepository.save(product);
        replaceImages(product, request);
        return toAdminResponse(productRepository.findWithLineAndImagesByIdAndDeletedFalse(product.getId())
                .orElseThrow());
    }

    @Transactional
    public AdminProductResponse update(Long id, ProductRequest request) {
        validatePrice(request);
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy sản phẩm"));
        if (productRepository.existsByProductCodeAndIdNot(request.productCode().trim(), id)) {
            throw ApiException.conflict("Mã sản phẩm đã tồn tại");
        }
        apply(product, request);
        productRepository.save(product);
        replaceImages(product, request);
        return toAdminResponse(productRepository.findWithLineAndImagesByIdAndDeletedFalse(id)
                .orElseThrow());
    }

    @Transactional
    public void softDelete(Long id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy sản phẩm"));
        product.setDeleted(true);
        productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<ProductLineResponse> getProductLines() {
        return productLineRepository.findAll(Sort.by("productLine")).stream()
                .map(l -> new ProductLineResponse(l.getId(), l.getProductLine(), l.getDescription()))
                .toList();
    }

    private Specification<Product> buildSpecification(String search, Long productLineId, String vendor,
                                                       BigDecimal minPrice, BigDecimal maxPrice,
                                                       BigDecimal minRating, Boolean inStock, Boolean featured) {
        Specification<Product> specification = (root, query, cb) -> cb.isFalse(root.get("deleted"));

        if (search != null && !search.isBlank()) {
            String like = "%" + search.trim().toLowerCase() + "%";
            specification = specification.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("productName")), like));
        }
        if (productLineId != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("productLine").get("id"), productLineId));
        }
        if (vendor != null && !vendor.isBlank()) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(cb.lower(root.get("productVendor")), vendor.trim().toLowerCase()));
        }
        if (minPrice != null) {
            specification = specification.and((root, query, cb) -> {
                Expression<BigDecimal> effective = cb.coalesce(root.get("salePrice"), root.get("price"));
                return cb.greaterThanOrEqualTo(effective, minPrice);
            });
        }
        if (maxPrice != null) {
            specification = specification.and((root, query, cb) -> {
                Expression<BigDecimal> effective = cb.coalesce(root.get("salePrice"), root.get("price"));
                return cb.lessThanOrEqualTo(effective, maxPrice);
            });
        }
        if (minRating != null) {
            specification = specification.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("ratingAvg"), minRating));
        }
        if (Boolean.TRUE.equals(inStock)) {
            specification = specification.and((root, query, cb) ->
                    cb.greaterThan(root.get("quantityInStock"), 0));
        }
        if (Boolean.TRUE.equals(featured)) {
            specification = specification.and((root, query, cb) -> cb.isTrue(root.get("featured")));
        }
        return specification;
    }

    private void apply(Product product, ProductRequest request) {
        ProductLine line = productLineRepository.findById(request.productLineId())
                .orElseThrow(() -> ApiException.badRequest("Danh mục sản phẩm không tồn tại"));
        product.setProductCode(request.productCode().trim());
        product.setProductName(request.productName().trim());
        product.setProductDescription(request.productDescription());
        product.setProductLine(line);
        product.setProductScale(request.productScale());
        product.setProductVendor(request.productVendor().trim());
        product.setQuantityInStock(request.quantityInStock());
        product.setBuyPrice(request.buyPrice());
        product.setPrice(request.price());
        product.setSalePrice(request.salePrice());
        product.setFeatured(request.featured());
        String primary = request.imageUrl();
        if ((primary == null || primary.isBlank()) && request.imageUrls() != null && !request.imageUrls().isEmpty()) {
            primary = request.imageUrls().get(0);
        }
        product.setImageUrl(primary);
    }

    private void replaceImages(Product product, ProductRequest request) {
        List<String> urls = new ArrayList<>();
        if (request.imageUrls() != null) {
            request.imageUrls().stream().filter(Objects::nonNull).map(String::trim)
                    .filter(s -> !s.isEmpty()).forEach(urls::add);
        }
        if (urls.isEmpty() && product.getImageUrl() != null && !product.getImageUrl().isBlank()) {
            urls.add(product.getImageUrl());
        }
        productImageRepository.deleteByProductId(product.getId());
        productImageRepository.flush();
        product.getImages().clear();
        for (int i = 0; i < urls.size(); i++) {
            ProductImage image = new ProductImage();
            image.setProduct(product);
            image.setImageUrl(urls.get(i));
            image.setAltText(product.getProductName());
            image.setSortOrder(i + 1);
            image.setIsPrimary(i == 0);
            productImageRepository.save(image);
            product.getImages().add(image);
        }
    }

    private void validatePrice(ProductRequest request) {
        if (request.salePrice() != null && request.salePrice().compareTo(request.price()) > 0) {
            throw ApiException.badRequest("Giá khuyến mãi không được lớn hơn giá bán");
        }
    }

    private Sort buildSort(String sort) {
        if (sort == null) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return switch (sort) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "name_asc" -> Sort.by(Sort.Direction.ASC, "productName");
            case "name_desc" -> Sort.by(Sort.Direction.DESC, "productName");
            case "oldest" -> Sort.by(Sort.Direction.ASC, "createdAt");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }

    private int clampSize(int size) {
        if (size <= 0) {
            return 12;
        }
        return Math.min(size, 100);
    }

    public ProductResponse toResponse(Product product, boolean includeImages) {
        List<ProductImageResponse> images = includeImages
                ? product.getImages().stream().map(this::toImageResponse).toList()
                : List.of();
        return new ProductResponse(product.getId(), product.getProductCode(), product.getProductName(),
                product.getProductDescription(), product.getProductLine().getId(),
                product.getProductLine().getProductLine(), product.getProductScale(), product.getProductVendor(),
                product.getQuantityInStock(), product.getPrice(), product.getSalePrice(), product.getImageUrl(),
                product.getRatingAvg(), product.getReviewCount(), Boolean.TRUE.equals(product.getFeatured()),
                images, product.getCreatedAt());
    }

    public AdminProductResponse toAdminResponse(Product product) {
        return new AdminProductResponse(product.getId(), product.getProductCode(), product.getProductName(),
                product.getProductDescription(), product.getProductLine().getId(),
                product.getProductLine().getProductLine(), product.getProductScale(), product.getProductVendor(),
                product.getQuantityInStock(), product.getBuyPrice(), product.getPrice(), product.getSalePrice(),
                product.getImageUrl(), product.getRatingAvg(), product.getReviewCount(),
                Boolean.TRUE.equals(product.getFeatured()), Boolean.TRUE.equals(product.getDeleted()),
                product.getImages().stream().map(this::toImageResponse).toList(),
                product.getCreatedAt(), product.getUpdatedAt());
    }

    private ProductImageResponse toImageResponse(ProductImage image) {
        return new ProductImageResponse(image.getId(), image.getImageUrl(), image.getAltText(),
                image.getSortOrder(), Boolean.TRUE.equals(image.getIsPrimary()));
    }
}
