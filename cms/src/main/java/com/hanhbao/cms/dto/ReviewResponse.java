package com.hanhbao.cms.dto;

import com.hanhbao.cms.entity.ReviewStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ReviewResponse {
    private Integer reviewId;
    private Integer userId;
    private String userName;
    private Integer productId;
    private Byte rating;
    private String comment;
    private ReviewStatus status;
    private LocalDateTime createdAt;
}
