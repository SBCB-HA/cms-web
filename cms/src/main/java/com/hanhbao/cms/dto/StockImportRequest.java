package com.hanhbao.cms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StockImportRequest {
    @NotNull
    private Integer variantId;

    @NotNull @Min(1)
    private Integer quantity;

    private String note;

}
