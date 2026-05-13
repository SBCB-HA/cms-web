package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.Order;
import com.hanhbao.cms.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    Optional<Order> findByOrderCode(String orderCode);

    Page<Order> findByUserUserId(Integer userId, Pageable pageable);

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    @Query("""
            SELECT o FROM Order o
            WHERE (:userId IS NULL OR o.user.userId = :userId)
            AND (:status IS NULL OR o.status = :status)
            ORDER BY o.createdAt DESC
            """)
    Page<Order> filter(@Param("userId") Integer userId,
                       @Param("status") OrderStatus status,
                       Pageable pageable);
}
