package com.hanhbao.cms.dto;

import com.hanhbao.cms.entity.ProductStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductRequest {
    private Integer categoryId;
    private Integer brandId;
    @NotBlank
    @Size(max = 200)
    private String productName;

    @NotBlank @Size(max = 220)
    private String productSlug;

    @NotNull
    @DecimalMin("0")
    private BigDecimal basePrice;
    private ProductStatus status = ProductStatus.ACTIVE;
    private Boolean isFeatured = false;
    private String description;
    private String metaTitle;
    private String metaDescription;

}
