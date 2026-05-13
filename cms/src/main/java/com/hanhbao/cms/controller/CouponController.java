package com.hanhbao.cms.controller;

import com.hanhbao.cms.dto.ApiResponse;
import com.hanhbao.cms.dto.CouponRequest;
import com.hanhbao.cms.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    // ─────────────────────────────────────────────────────────────
    //  PUBLIC: user kiểm tra coupon trước khi đặt hàng
    // ─────────────────────────────────────────────────────────────

    /**
     * GET /api/coupons/validate?code=SALE10&subtotal=500000
     * Trả về thông tin coupon và số tiền giảm ước tính.
     * Không apply — chỉ dùng để hiển thị preview trên UI.
     */
    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<?>> validate(
            @RequestParam String code,
            @RequestParam(required = false) BigDecimal subtotal) {
        return ResponseEntity.ok(ApiResponse.ok(couponService.validate(code, subtotal)));
    }

    // ─────────────────────────────────────────────────────────────
    //  ADMIN: quản lý coupon
    // ─────────────────────────────────────────────────────────────

    /**
     * GET /api/coupons?page=0&size=20
     * Danh sách tất cả coupon (phân trang).
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(couponService.getAll(pageable)));
    }

    /**
     * GET /api/coupons/{id}
     * Chi tiết một coupon.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.ok(couponService.getById(id)));
    }

    /**
     * POST /api/coupons
     * Tạo coupon mới.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody CouponRequest req) {
        return ResponseEntity.status(201).body(ApiResponse.created(couponService.create(req)));
    }

    /**
     * PUT /api/coupons/{id}
     * Cập nhật coupon.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> update(
            @PathVariable Integer id,
            @Valid @RequestBody CouponRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(couponService.update(id, req)));
    }

    /**
     * PATCH /api/coupons/{id}/toggle
     * Bật / tắt coupon (is_active).
     */
    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> toggle(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.ok(couponService.toggleActive(id)));
    }

    /**
     * DELETE /api/coupons/{id}
     * Xóa coupon (chỉ được xóa nếu chưa có lượt dùng).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Integer id) {
        couponService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Deleted successfully", null));
    }
}