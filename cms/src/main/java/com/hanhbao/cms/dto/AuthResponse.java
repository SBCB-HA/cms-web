package com.hanhbao.cms.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data

public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    @Builder.Default private String tokenType = "Bearer";
    private UserResponse user;
}
