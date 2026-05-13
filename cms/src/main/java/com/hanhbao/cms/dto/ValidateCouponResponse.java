package com.hanhbao.cms.dto;

import com.hanhbao.cms.entity.CouponType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
@Data
@Builder
public class ValidateCouponResponse {
    private String code;
    private CouponType type;
    private BigDecimal value;
    private BigDecimal minOrderValue;
    private BigDecimal maxDiscount;
    private BigDecimal estimatedDiscount; // tính sẵn dựa trên subtotal user truyền vào
    private boolean valid;
    private String message;
}
