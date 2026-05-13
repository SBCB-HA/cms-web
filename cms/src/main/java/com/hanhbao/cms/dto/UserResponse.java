package com.hanhbao.cms.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
public class UserResponse {
    private Integer userId;
    private String userName;
    private String userEmail;
    private String userPhone;
    private Boolean isActive;
    private Set<String> roles;
    private LocalDateTime createdAt;

}
