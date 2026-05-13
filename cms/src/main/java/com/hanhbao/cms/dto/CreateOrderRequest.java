package com.hanhbao.cms.dto;

import com.hanhbao.cms.entity.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {
    private Integer addressId;           // nếu dùng địa chỉ đã lưu
    private String shippingFullName;     // hoặc nhập trực tiếp
    private String shippingPhone;
    private String shippingAddress;

    private String couponCode;
    @NotNull
    private PaymentMethod paymentMethod;

    private String note;
    @NotEmpty
    @Valid
    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        @NotNull
        private Integer variantId;
        @NotNull
        @Min(1)
        private Integer quantity;
    }
}
