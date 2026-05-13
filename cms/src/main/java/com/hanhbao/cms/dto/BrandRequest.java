package com.hanhbao.cms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BrandRequest {
    @NotBlank
    @Size(max=100) private String brandName;
    @NotBlank @Size(max=120) private String brandSlug;
}
