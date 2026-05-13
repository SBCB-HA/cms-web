package com.hanhbao.cms.dto;

import com.hanhbao.cms.entity.ProductStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@Builder
@Data
public class ProductResponse {
    private Integer productId;
    private String productName;
    private String productSlug;
    private BigDecimal basePrice;
    private ProductStatus status;
    private Boolean isFeatured;
    private String description;
    private String categoryName;
    private String brandName;
    private String metaTitle;
    private String metaDescription;
    private List<VariantInfo> variants;
    private List<ImageInfo> images;
    private LocalDateTime createdAt;
    @Data @Builder
    public static class VariantResponse {
        private Integer variantId;
        private String size;
        private String color;
        private String sku;
        private BigDecimal price;
        private Boolean isActive;
        private Integer availableQuantity;
    }
    @Data @Builder
    public static class VariantInfo {
        private Integer variantId;
        private String size;
        private String color;
        private String sku;
        private BigDecimal price;
        private Boolean isActive;
        private Integer availableQuantity;
    }
    @Data @Builder
    public static class ImageResponse {
        private Integer imageId;
        private String imageUrl;
        private Boolean isPrimary;
        private Integer sortOrder;
    }
    @Data @Builder
    public static class ImageInfo {
        private Integer imageId;
        private String imageUrl;
        private Boolean isPrimary;
        private Integer sortOrder;
    }
}
