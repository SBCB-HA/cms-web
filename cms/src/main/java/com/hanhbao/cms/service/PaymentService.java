package com.hanhbao.cms.service;

import com.hanhbao.cms.dto.AppException;
import com.hanhbao.cms.dto.PaymentCallbackRequest;
import com.hanhbao.cms.dto.PaymentResponse;
import com.hanhbao.cms.entity.*;
import com.hanhbao.cms.repository.OrderRepository;
import com.hanhbao.cms.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    // ── Lấy lịch sử thanh toán của một đơn hàng ──────────────────────────────
    @Transactional(readOnly = true)
    public List<PaymentResponse> getByOrderId(Integer orderId, Integer currentUserId, boolean isAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> AppException.notFound("Order not found"));

        if (!isAdmin && !order.getUser().getUserId().equals(currentUserId))
            throw AppException.forbidden("Access denied");

        return paymentRepository.findByOrderOrderId(orderId)
                .stream().map(p -> mapToResponse(p, order.getOrderCode()))
                .toList();
    }

    // ── Callback từ cổng thanh toán (VNPay / MoMo / ...) ────────────────────
    // Endpoint này thường là public (cổng gọi vào) — bảo mật bằng chữ ký riêng
    @Transactional
    public void handleCallback(String provider, PaymentCallbackRequest req) {
        log.info("Payment callback from [{}] for order [{}] — status: {}",
                provider, req.getOrderCode(), req.getStatus());

        Order order = orderRepository.findByOrderCode(req.getOrderCode())
                .orElseThrow(() -> AppException.notFound("Order not found: " + req.getOrderCode()));

        // Idempotency: bỏ qua nếu transaction đã xử lý
        if (paymentRepository.findByTransactionCode(req.getTransactionCode()).isPresent()) {
            log.warn("Duplicate callback for transaction: {}", req.getTransactionCode());
            return;
        }

        PaymentGatewayStatus gatewayStatus = parseGatewayStatus(req.getStatus());

        Payment payment = Payment.builder()
                .order(order)
                .provider(PaymentMethod.valueOf(provider.toUpperCase()))
                .transactionCode(req.getTransactionCode())
                .amount(BigDecimal.valueOf(req.getAmount()))
                .status(gatewayStatus)
                .rawResponse(req.getRawResponse())
                .paidAt(gatewayStatus == PaymentGatewayStatus.SUCCESS ? LocalDateTime.now() : null)
                .build();

        paymentRepository.save(payment);

        // Đồng bộ payment_status trên orders (denormalized cache)
        // Cùng transaction để đảm bảo nhất quán
        // Thay đổi mapping
        if (gatewayStatus == PaymentGatewayStatus.SUCCESS) {
            order.setPaymentStatus(PaymentStatus.PAID);  // SUCCESS -> PAID
            orderRepository.save(order);
            log.info("Order [{}] marked as PAID", req.getOrderCode());
        } else if (gatewayStatus == PaymentGatewayStatus.FAILED) {
            order.setPaymentStatus(PaymentStatus.UNPAID);  // FAILED -> UNPAID (hoặc giữ nguyên)
            orderRepository.save(order);
            log.warn("Payment FAILED for order [{}]", req.getOrderCode());
        }
    }

    // ── Tạo payment record cho COD (xác nhận thủ công khi giao hàng xong) ───
    @Transactional
    public PaymentResponse confirmCodPayment(Integer orderId, Integer staffId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> AppException.notFound("Order not found"));

        if (order.getPaymentMethod() != PaymentMethod.COD)
            throw AppException.badRequest("Order is not COD");
        if (order.getPaymentStatus() == PaymentStatus.PAID)
            throw AppException.badRequest("Order already paid");

        Payment payment = Payment.builder()
                .order(order)
                .provider(PaymentMethod.COD)
                .transactionCode("COD-" + orderId + "-" + System.currentTimeMillis())
                .amount(order.getTotalAmount())
                .status(PaymentGatewayStatus.SUCCESS)
                .paidAt(LocalDateTime.now())
                .rawResponse("Confirmed by staff " + staffId)
                .build();

        paymentRepository.save(payment);

        order.setPaymentStatus(PaymentStatus.PAID);
        orderRepository.save(order);

        return mapToResponse(payment, order.getOrderCode());
    }

    // ── Refund ────────────────────────────────────────────────────────────────
    @Transactional
    public PaymentResponse refund(Integer paymentId, Integer adminId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> AppException.notFound("Payment not found"));

        if (payment.getStatus() != PaymentGatewayStatus.SUCCESS)
            throw AppException.badRequest("Only successful payments can be refunded");

        payment.setStatus(PaymentGatewayStatus.REFUNDED);
        paymentRepository.save(payment);

        Order order = payment.getOrder();
        order.setPaymentStatus(PaymentStatus.REFUNDED);
        orderRepository.save(order);

        log.info("Payment [{}] refunded by admin [{}]", paymentId, adminId);
        return mapToResponse(payment, order.getOrderCode());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private PaymentGatewayStatus parseGatewayStatus(String status) {
        return switch (status.toLowerCase()) {
            case "success", "00", "0" -> PaymentGatewayStatus.SUCCESS;
            case "failed", "fail"     -> PaymentGatewayStatus.FAILED;
            default                   -> PaymentGatewayStatus.PENDING;
        };
    }

    private PaymentResponse mapToResponse(Payment p, String orderCode) {
        return PaymentResponse.builder()
                .paymentId(p.getPaymentId())
                .orderId(p.getOrder().getOrderId())
                .orderCode(orderCode)
                .provider(p.getProvider())
                .transactionCode(p.getTransactionCode())
                .amount(p.getAmount())
                .status(p.getStatus())
                .paidAt(p.getPaidAt())
                .createdAt(p.getCreatedAt())
                .build();
    }
}