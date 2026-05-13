package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    Optional<Payment> findByTransactionCode(String transactionCode);
    List<Payment> findByOrderOrderId(Integer orderId);
}