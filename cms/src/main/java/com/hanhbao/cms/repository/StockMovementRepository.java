package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Integer> {
    List<StockMovement> findByVariantVariantIdOrderByCreatedAtDesc(Integer variantId);
    Page<StockMovement> findByOrderOrderId(Integer orderId, Pageable pageable);
}