package com.hanhbao.cms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank @Size(min = 2, max = 100)
    private String userName;

    @NotBlank
    @Email
    private String userEmail;

    @NotBlank @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "Invalid phone number")
    private String userPhone;

    @NotBlank @Size(min = 6, max = 100)
    private String password;
}
