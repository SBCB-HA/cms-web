package com.hanhbao.cms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddressRequest {
    @NotBlank @Size(max = 100)
    private String fullName;

    @NotBlank @Pattern(regexp = "^\\+?[0-9]{9,15}$")
    private String phone;
    @NotBlank private String provinceCode;
    @NotBlank private String districtCode;
    @NotBlank private String wardCode;
    @NotBlank
    private String detail;

    private Boolean isDefault = false;
}
