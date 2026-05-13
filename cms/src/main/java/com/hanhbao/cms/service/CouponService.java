package com.hanhbao.cms.service;

import com.hanhbao.cms.dto.AppException;
import com.hanhbao.cms.dto.CouponRequest;
import com.hanhbao.cms.dto.CouponResponse;
import com.hanhbao.cms.dto.ValidateCouponResponse;
import com.hanhbao.cms.entity.Coupon;
import com.hanhbao.cms.entity.CouponType;
import com.hanhbao.cms.repository.CouponRepository;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Builder
@Service
@RequiredArgsConstructor
public class CouponService {
    private final CouponRepository couponRepository;

    // ── Admin: xem danh sách ──────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public Page<CouponResponse> getAll(Pageable pageable) {
        return couponRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public CouponResponse getById(Integer id) {
        return mapToResponse(findById(id));
    }

    // ── Admin: tạo coupon ─────────────────────────────────────────────────────
    @Transactional
    public CouponResponse create(CouponRequest req) {
        if (couponRepository.findByCode(req.getCode()).isPresent())
            throw AppException.conflict("Coupon code already exists: " + req.getCode());

        Coupon coupon = Coupon.builder()
                .code(req.getCode().toUpperCase())
                .type(req.getType())
                .value(req.getValue())
                .minOrderValue(req.getMinOrderValue() != null ? req.getMinOrderValue() : BigDecimal.ZERO)
                .maxDiscount(req.getMaxDiscount())
                .maxUses(req.getMaxUses())
                .startsAt(req.getStartsAt())
                .expiresAt(req.getExpiresAt())
                .build();

        return mapToResponse(couponRepository.save(coupon));
    }

    // ── Admin: cập nhật ───────────────────────────────────────────────────────
    @Transactional
    public CouponResponse update(Integer id, CouponRequest req) {
        Coupon coupon = findById(id);

        // Không cho đổi code nếu đã được sử dụng
        if (coupon.getUsedCount() > 0 && !coupon.getCode().equals(req.getCode().toUpperCase()))
            throw AppException.badRequest("Cannot change code of a coupon that has been used");

        coupon.setCode(req.getCode().toUpperCase());
        coupon.setType(req.getType());
        coupon.setValue(req.getValue());
        coupon.setMinOrderValue(req.getMinOrderValue() != null ? req.getMinOrderValue() : BigDecimal.ZERO);
        coupon.setMaxDiscount(req.getMaxDiscount());
        coupon.setMaxUses(req.getMaxUses());
        coupon.setStartsAt(req.getStartsAt());
        coupon.setExpiresAt(req.getExpiresAt());

        return mapToResponse(couponRepository.save(coupon));
    }

    // ── Admin: bật/tắt coupon ─────────────────────────────────────────────────
    @Transactional
    public CouponResponse toggleActive(Integer id) {
        Coupon coupon = findById(id);
        coupon.setIsActive(!coupon.getIsActive());
        return mapToResponse(couponRepository.save(coupon));
    }

    // ── Admin: xóa coupon ─────────────────────────────────────────────────────
    @Transactional
    public void delete(Integer id) {
        Coupon coupon = findById(id);
        if (coupon.getUsedCount() > 0)
            throw AppException.badRequest("Cannot delete a coupon that has been used");
        couponRepository.delete(coupon);
    }

    // ── User: kiểm tra coupon trước khi đặt hàng ─────────────────────────────
    @Transactional(readOnly = true)
    public ValidateCouponResponse validate(String code, BigDecimal subtotal) {
        Coupon coupon = couponRepository.findByCode(code.toUpperCase())
                .orElse(null);

        if (coupon == null)
            return invalid("Coupon not found");
        if (!coupon.getIsActive())
            return invalid("Coupon is inactive");
        if (coupon.getStartsAt() != null && LocalDateTime.now().isBefore(coupon.getStartsAt()))
            return invalid("Coupon has not started yet");
        if (coupon.getExpiresAt() != null && LocalDateTime.now().isAfter(coupon.getExpiresAt()))
            return invalid("Coupon has expired");
        if (coupon.getMaxUses() != null && coupon.getUsedCount() >= coupon.getMaxUses())
            return invalid("Coupon quota exceeded");
        if (subtotal != null && subtotal.compareTo(coupon.getMinOrderValue()) < 0)
            return invalid(String.format("Minimum order value is %.0f₫", coupon.getMinOrderValue()));

        BigDecimal estimated = subtotal != null ? calculateDiscount(coupon, subtotal) : null;

        return ValidateCouponResponse.builder()
                .code(coupon.getCode())
                .type(coupon.getType())
                .value(coupon.getValue())
                .minOrderValue(coupon.getMinOrderValue())
                .maxDiscount(coupon.getMaxDiscount())
                .estimatedDiscount(estimated)
                .valid(true)
                .message("Coupon is valid")
                .build();
    }

// ── Helpers ───────────────────────────────────────────────────────────────

    private Coupon findById(Integer id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Coupon not found: " + id));
    }

    private BigDecimal calculateDiscount(Coupon coupon, BigDecimal subtotal) {
        BigDecimal discount;
        if (coupon.getType() == CouponType.PERCENT) {
            discount = subtotal.multiply(coupon.getValue())
                    .divide(BigDecimal.valueOf(100));
            if (coupon.getMaxDiscount() != null && discount.compareTo(coupon.getMaxDiscount()) > 0)
                discount = coupon.getMaxDiscount();
        } else {
            discount = coupon.getValue();
        }
        return discount.min(subtotal);
    }

    private ValidateCouponResponse invalid(String message) {
        return ValidateCouponResponse.builder()
                .valid(false)
                .message(message)
                .build();
    }

    private CouponResponse mapToResponse(Coupon c) {
        return CouponResponse.builder()
                .couponId(c.getCouponId())
                .code(c.getCode())
                .type(c.getType())
                .value(c.getValue())
                .minOrderValue(c.getMinOrderValue())
                .maxDiscount(c.getMaxDiscount())
                .maxUses(c.getMaxUses())
                .usedCount(c.getUsedCount())
                .isActive(c.getIsActive())
                .startsAt(c.getStartsAt())
                .expiresAt(c.getExpiresAt())
                .createdAt(c.getCreatedAt())
                .build();
    }
}