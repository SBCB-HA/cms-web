package com.hanhbao.cms.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReviewRequest {
    @NotNull
    private Integer productId;


    private Integer orderId;

    @NotNull @Min(1) @Max(5)
    private Byte rating;

    @Size(max = 2000)
    private String comment;
}

