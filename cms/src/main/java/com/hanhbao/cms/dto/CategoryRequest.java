package com.hanhbao.cms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {

        private Integer parentId;
        @NotBlank
        @Size(max=100) private String categoryName;
        @NotBlank @Size(max=120) private String categorySlug;
        private Integer sortOrder = 0;
}
