package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Integer> {
    Optional<Stock> findByVariantVariantId(Integer variantId);


    @Modifying
    @Transactional
    @Query("""
        UPDATE Stock s SET
            s.availableQuantity = s.availableQuantity - :qty,
            s.reservedQuantity  = s.reservedQuantity  + :qty,
            s.version = s.version + 1
        WHERE s.variant.variantId = :variantId
          AND s.version = :version
          AND s.availableQuantity >= :qty
        """)
    int reserveStock(@Param("variantId") Integer variantId,
                     @Param("qty") Integer qty,
                     @Param("version") Integer version);
    @Modifying
    @Query("""
        UPDATE Stock s SET
            s.reservedQuantity  = s.reservedQuantity  - :qty,
            s.availableQuantity = s.availableQuantity + :qty,
            s.version = s.version + 1
        WHERE s.variant.variantId = :variantId AND s.reservedQuantity >= :qty
        """)
    int releaseReserved(@Param("variantId") Integer variantId, @Param("qty") Integer qty);
    @Modifying
    @Query("""
        UPDATE Stock s SET
            s.reservedQuantity = s.reservedQuantity - :qty,
            s.version = s.version + 1
        WHERE s.variant.variantId = :variantId AND s.reservedQuantity >= :qty
        """)
    int confirmSold(@Param("variantId") Integer variantId, @Param("qty") Integer qty);
}