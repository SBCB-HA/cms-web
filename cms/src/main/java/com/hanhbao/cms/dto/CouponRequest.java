package com.hanhbao.cms.dto;

import com.hanhbao.cms.entity.CouponType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponRequest {

    @NotBlank
    @Size(max = 50)
    private String code;

    @NotNull
    private CouponType type;

    @NotNull @DecimalMin("0")
    private BigDecimal value;

    @DecimalMin("0")
    private BigDecimal minOrderValue = BigDecimal.ZERO;

    private BigDecimal maxDiscount;

    private Integer maxUses;

    private LocalDateTime startsAt;
    private LocalDateTime expiresAt;
}
