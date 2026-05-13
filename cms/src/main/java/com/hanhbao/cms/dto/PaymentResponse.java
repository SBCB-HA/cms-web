package com.hanhbao.cms.dto;

import com.hanhbao.cms.entity.PaymentGatewayStatus;
import com.hanhbao.cms.entity.PaymentMethod;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PaymentResponse {
    private Integer paymentId;
    private Integer orderId;
    private String orderCode;
    private PaymentMethod provider;
    private String transactionCode;
    private BigDecimal amount;
    private PaymentGatewayStatus status;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}
