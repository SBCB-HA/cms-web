package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Integer> {
    List<ProductVariant> findByProductProductIdAndIsActiveTrue(Integer productId);
    Optional<ProductVariant> findBySku(String sku);
    boolean existsBySkuAndVariantIdNot(String sku, Integer variantId);
}