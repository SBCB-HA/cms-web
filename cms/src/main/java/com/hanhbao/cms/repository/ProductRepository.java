package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.Product;
import com.hanhbao.cms.entity.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    Optional<Product> findByProductSlug(String slug);

    @Query("""
            SELECT p FROM Product p
            WHERE (:keyword      IS NULL OR LOWER(p.productName) LIKE LOWER(CONCAT('%',:keyword,'%')))
            AND   (:categoryId   IS NULL OR p.category.categoryId   = :categoryId)
            AND   (:categorySlug IS NULL OR p.category.categorySlug = :categorySlug)
            AND   (:brandId      IS NULL OR p.brand.brandId         = :brandId)
            AND   (:status       IS NULL OR p.status                = :status)
            AND   p.deletedAt IS NULL
            """)
    Page<Product> search(@Param("keyword")      String        keyword,
                         @Param("categoryId")   Integer       categoryId,
                         @Param("categorySlug") String        categorySlug,
                         @Param("brandId")      Integer       brandId,
                         @Param("status")       ProductStatus status,
                         Pageable pageable);

    Page<Product> findByIsFeaturedTrueAndStatus(ProductStatus status, Pageable pageable);

    boolean existsByProductSlug(String slug);
}