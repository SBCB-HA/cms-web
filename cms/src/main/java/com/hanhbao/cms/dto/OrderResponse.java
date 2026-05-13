package com.hanhbao.cms.dto;

import com.hanhbao.cms.entity.OrderStatus;
import com.hanhbao.cms.entity.PaymentMethod;
import com.hanhbao.cms.entity.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@Builder
@Data
public class OrderResponse {
    private Integer orderId;
    private String orderCode;
    private String shippingFullName;
    private String shippingPhone;
    private String shippingAddress;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private String note;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private LocalDateTime createdAt;
    private List<ItemInfo> items;

    @Data
    @Builder
    public static class OrderItemResponse {
        private Integer orderItemId;
        private String productName;
        private String variantInfo;
        private String sku;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
    }

    @Data
    @Builder
    public static class ItemInfo {
        private Integer orderItemId;
        private String productName;
        private String variantInfo;
        private String sku;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
    }
}