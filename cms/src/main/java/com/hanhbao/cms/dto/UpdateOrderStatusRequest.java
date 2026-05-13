package com.hanhbao.cms.dto;

import com.hanhbao.cms.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateOrderStatusRequest {
    @NotNull
    private OrderStatus status;
    private String note;
}
