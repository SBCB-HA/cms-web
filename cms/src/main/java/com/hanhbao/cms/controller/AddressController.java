package com.hanhbao.cms.controller;

import com.hanhbao.cms.dto.AddressRequest;
import com.hanhbao.cms.dto.ApiResponse;
import com.hanhbao.cms.dto.AppException;
import com.hanhbao.cms.dto.UserPrincipal;
import com.hanhbao.cms.entity.Address;
import com.hanhbao.cms.repository.AddressRepository;
import com.hanhbao.cms.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getMine(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                addressRepository.findByUserUserId(principal.getUserId())));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<ApiResponse<?>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddressRequest req) {

        if (Boolean.TRUE.equals(req.getIsDefault()))
            addressRepository.clearDefaultByUserId(principal.getUserId());

        Address address = Address.builder()
                .user(userRepository.getReferenceById(principal.getUserId()))
                .fullName(req.getFullName())
                .phone(req.getPhone())
                .provinceCode(req.getProvinceCode())
                .districtCode(req.getDistrictCode())
                .wardCode(req.getWardCode())
                .detail(req.getDetail())
                .isDefault(req.getIsDefault())
                .build();

        return ResponseEntity.status(201).body(ApiResponse.created(addressRepository.save(address)));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<?>> update(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddressRequest req) {

        Address address = addressRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Address not found"));
        if (!address.getUser().getUserId().equals(principal.getUserId()))
            throw AppException.forbidden("Access denied");

        if (Boolean.TRUE.equals(req.getIsDefault()))
            addressRepository.clearDefaultByUserId(principal.getUserId());

        address.setFullName(req.getFullName());
        address.setPhone(req.getPhone());
        address.setProvinceCode(req.getProvinceCode());
        address.setDistrictCode(req.getDistrictCode());
        address.setWardCode(req.getWardCode());
        address.setDetail(req.getDetail());
        address.setIsDefault(req.getIsDefault());

        return ResponseEntity.ok(ApiResponse.ok(addressRepository.save(address)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserPrincipal principal) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Address not found"));
        if (!address.getUser().getUserId().equals(principal.getUserId()))
            throw AppException.forbidden("Access denied");
        addressRepository.delete(address);
        return ResponseEntity.ok(ApiResponse.ok("Deleted", null));
    }
}