package com.hanhbao.cms.service;

import com.hanhbao.cms.dto.AppException;
import com.hanhbao.cms.dto.ProductRequest;
import com.hanhbao.cms.dto.ProductResponse;
import com.hanhbao.cms.dto.VariantRequest;
import com.hanhbao.cms.entity.Product;
import com.hanhbao.cms.entity.ProductStatus;
import com.hanhbao.cms.entity.ProductVariant;
import com.hanhbao.cms.entity.Stock;
import com.hanhbao.cms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductVariantRepository variantRepository;
    private final StockRepository stockRepository;

    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String keyword,
                                        Integer categoryId,
                                        String categorySlug,   // ← thêm
                                        Integer brandId,
                                        ProductStatus status,
                                        Pageable pageable) {
        return productRepository
                .search(keyword, categoryId, categorySlug, brandId, status, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getBySlug(String slug) {
        Product product = productRepository.findByProductSlug(slug)
                .orElseThrow(() -> AppException.notFound("Product not found: " + slug));
        return mapToResponseWithVariants(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Product not found"));
        return mapToResponseWithVariants(product);
    }

    @Transactional
    public ProductResponse create(ProductRequest req) {
        if (productRepository.existsByProductSlug(req.getProductSlug()))
            throw AppException.conflict("Slug already exists: " + req.getProductSlug());

        Product product = Product.builder()
                .productName(req.getProductName())
                .productSlug(req.getProductSlug())
                .basePrice(req.getBasePrice())
                .status(req.getStatus())
                .isFeatured(req.getIsFeatured())
                .description(req.getDescription())
                .metaTitle(req.getMetaTitle())
                .metaDescription(req.getMetaDescription())
                .build();

        if (req.getCategoryId() != null) {
            product.setCategory(categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> AppException.notFound("Category not found")));
        }
        if (req.getBrandId() != null) {
            product.setBrand(brandRepository.findById(req.getBrandId())
                    .orElseThrow(() -> AppException.notFound("Brand not found")));
        }

        return mapToResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Integer id, ProductRequest req) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Product not found"));

        product.setProductName(req.getProductName());
        product.setBasePrice(req.getBasePrice());
        product.setStatus(req.getStatus());
        product.setIsFeatured(req.getIsFeatured());
        product.setDescription(req.getDescription());
        product.setMetaTitle(req.getMetaTitle());
        product.setMetaDescription(req.getMetaDescription());

        if (req.getCategoryId() != null)
            product.setCategory(categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> AppException.notFound("Category not found")));
        if (req.getBrandId() != null)
            product.setBrand(brandRepository.findById(req.getBrandId())
                    .orElseThrow(() -> AppException.notFound("Brand not found")));

        return mapToResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Product not found"));
        productRepository.delete(product); // @SQLDelete triggers soft delete
    }

    @Transactional
    public ProductResponse addVariant(Integer productId, VariantRequest req) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> AppException.notFound("Product not found"));

        if (req.getSku() != null && variantRepository.existsBySkuAndVariantIdNot(req.getSku(), -1))
            throw AppException.conflict("SKU already exists");

        ProductVariant variant = ProductVariant.builder()
                .product(product)
                .size(req.getSize())
                .color(req.getColor())
                .sku(req.getSku())
                .price(req.getPrice())
                .build();
        variantRepository.save(variant);

        // Tạo stock record cho variant mới
        Stock stock = Stock.builder()
                .variant(variant)
                .availableQuantity(req.getInitialStock())
                .build();
        stockRepository.save(stock);

        return getById(productId);
    }

    // --- Mapping ---

    private ProductResponse mapToResponse(Product p) {

        List<ProductResponse.ImageInfo> images = p.getImages().stream()
                .map(img -> ProductResponse.ImageInfo.builder()
                        .imageId(img.getImageId())
                        .imageUrl(img.getImageUrl())
                        .isPrimary(img.getIsPrimary())
                        .sortOrder(img.getSortOrder())
                        .build())
                .toList();

        return ProductResponse.builder()
                .productId(p.getProductId())
                .productName(p.getProductName())
                .productSlug(p.getProductSlug())
                .basePrice(p.getBasePrice())
                .status(p.getStatus())
                .isFeatured(p.getIsFeatured())
                .description(p.getDescription())
                .metaTitle(p.getMetaTitle())
                .metaDescription(p.getMetaDescription())
                .categoryName(
                        p.getCategory() != null
                                ? p.getCategory().getCategoryName()
                                : null
                )
                .brandName(
                        p.getBrand() != null
                                ? p.getBrand().getBrandName()
                                : null
                )
                .images(images)
                .createdAt(p.getCreatedAt())
                .build();
    }

    private ProductResponse mapToResponseWithVariants(Product p) {
        List<ProductResponse.VariantInfo> variants = p.getVariants().stream()
                .filter(v -> v.getIsActive() && v.getDeletedAt() == null)
                .map(v -> ProductResponse.VariantInfo.builder()
                        .variantId(v.getVariantId())
                        .size(v.getSize())
                        .color(v.getColor())
                        .sku(v.getSku())
                        .price(v.getPrice())
                        .isActive(v.getIsActive())
                        .availableQuantity(v.getStock() != null ? v.getStock().getAvailableQuantity() : 0)
                        .build())
                .toList();

        List<ProductResponse.ImageInfo> images = p.getImages().stream()
                .map(img -> ProductResponse.ImageInfo.builder()
                        .imageId(img.getImageId())
                        .imageUrl(img.getImageUrl())
                        .isPrimary(img.getIsPrimary())
                        .sortOrder(img.getSortOrder())
                        .build())
                .toList();

        ProductResponse response = mapToResponse(p);
        response.setVariants(variants);
        response.setImages(images);
        return response;
    }
}