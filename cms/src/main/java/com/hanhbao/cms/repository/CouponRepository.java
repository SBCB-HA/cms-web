package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Integer> {
    Optional<Coupon> findByCode(String code);

    @Modifying
    @Query("""
            UPDATE Coupon c SET c.usedCount = c.usedCount + 1
            WHERE c.code = :code
              AND c.isActive = true
              AND (c.startsAt IS NULL OR c.startsAt <= CURRENT_TIMESTAMP)
              AND (c.expiresAt IS NULL OR c.expiresAt > CURRENT_TIMESTAMP)
              AND (c.maxUses IS NULL OR c.usedCount < c.maxUses)
            """)
    int atomicApply(@Param("code") String code);
}