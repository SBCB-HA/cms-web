package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.Review;
import com.hanhbao.cms.entity.ReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    Page<Review> findByProductProductIdAndStatus(Integer productId, ReviewStatus status, Pageable pageable);

    Optional<Review> findByUserUserIdAndProductProductId(Integer userId, Integer productId);

    boolean existsByUserUserIdAndProductProductId(Integer userId, Integer productId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.productId = :productId AND r.status = 'approved'")
    Double avgRatingByProduct(@Param("productId") Integer productId);
}