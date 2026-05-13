package com.hanhbao.cms.controller;

import com.hanhbao.cms.dto.ApiResponse;
import com.hanhbao.cms.dto.PaymentCallbackRequest;
import com.hanhbao.cms.dto.UserPrincipal;
import com.hanhbao.cms.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // ─────────────────────────────────────────────────────────────
    //  USER: xem lịch sử thanh toán của đơn hàng
    // ─────────────────────────────────────────────────────────────

    /**
     * GET /api/payments/order/{orderId}
     * Lịch sử thanh toán của một đơn hàng.
     * User chỉ xem được đơn của mình, Admin xem được tất cả.
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<?>> getByOrder(
            @PathVariable Integer orderId,
            @AuthenticationPrincipal UserPrincipal principal) {

        boolean isAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        return ResponseEntity.ok(ApiResponse.ok(
                paymentService.getByOrderId(orderId, principal.getUserId(), isAdmin)));
    }

    // ─────────────────────────────────────────────────────────────
    //  CALLBACK: cổng thanh toán gọi vào (VNPay, MoMo, ZaloPay...)
    //  Không cần JWT — bảo mật bằng chữ ký (signature) của từng cổng
    // ─────────────────────────────────────────────────────────────

    /**
     * POST /api/payments/callback/vnpay
     * POST /api/payments/callback/momo
     * POST /api/payments/callback/zalopay
     * <p>
     * {provider} là tên cổng: vnpay | momo | zalopay | bank_transfer
     * Trong thực tế cần verify chữ ký của từng cổng trước khi xử lý.
     */
    @PostMapping("/callback/{provider}")
    public ResponseEntity<ApiResponse<?>> callback(
            @PathVariable String provider,
            @RequestBody PaymentCallbackRequest req) {
        paymentService.handleCallback(provider, req);
        return ResponseEntity.ok(ApiResponse.ok("Callback processed", null));
    }

    // ─────────────────────────────────────────────────────────────
    //  ADMIN / STAFF: thao tác thủ công
    // ─────────────────────────────────────────────────────────────

    /**
     * POST /api/payments/cod/{orderId}/confirm
     * Xác nhận đã thu tiền mặt (COD) khi giao hàng xong.
     */
    @PostMapping("/cod/{orderId}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<?>> confirmCod(
            @PathVariable Integer orderId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                paymentService.confirmCodPayment(orderId, principal.getUserId())));
    }

    /**
     * POST /api/payments/{paymentId}/refund
     * Hoàn tiền cho một giao dịch đã thành công.
     */
    @PostMapping("/{paymentId}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> refund(
            @PathVariable Integer paymentId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                paymentService.refund(paymentId, principal.getUserId())));
    }
}