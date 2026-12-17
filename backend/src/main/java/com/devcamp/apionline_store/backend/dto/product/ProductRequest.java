package com.devcamp.apionline_store.backend.dto.product;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record ProductRequest(
        @NotBlank(message = "Mã sản phẩm không được để trống")
        @Size(max = 50, message = "Mã sản phẩm tối đa 50 ký tự")
        String productCode,

        @NotBlank(message = "Tên sản phẩm không được để trống")
        @Size(max = 255, message = "Tên sản phẩm tối đa 255 ký tự")
        String productName,

        @Size(max = 2500, message = "Mô tả tối đa 2500 ký tự")
        String productDescription,

        @NotNull(message = "Danh mục sản phẩm không được để trống")
        Long productLineId,

        @Size(max = 50, message = "Quy cách tối đa 50 ký tự")
        String productScale,

        @NotBlank(message = "Thương hiệu không được để trống")
        @Size(max = 50, message = "Thương hiệu tối đa 50 ký tự")
        String productVendor,

        @NotNull(message = "Tồn kho không được để trống")
        @Min(value = 0, message = "Tồn kho không được âm")
        Integer quantityInStock,

        @NotNull(message = "Giá nhập không được để trống")
        @DecimalMin(value = "0", message = "Giá nhập không được âm")
        BigDecimal buyPrice,

        @NotNull(message = "Giá bán không được để trống")
        @DecimalMin(value = "0", message = "Giá bán không được âm")
        BigDecimal price,

        @DecimalMin(value = "0", message = "Giá khuyến mãi không được âm")
        BigDecimal salePrice,

        @Size(max = 500, message = "URL ảnh tối đa 500 ký tự")
        String imageUrl,

        boolean featured,

        List<String> imageUrls
) {
}
