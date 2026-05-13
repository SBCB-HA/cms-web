package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Integer> {
    List<OrderStatusHistory> findByOrderOrderIdOrderByChangedAtAsc(Integer orderId);
}