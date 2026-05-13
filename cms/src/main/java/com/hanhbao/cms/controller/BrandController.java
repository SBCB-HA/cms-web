package com.hanhbao.cms.controller;

import com.hanhbao.cms.dto.ApiResponse;
import com.hanhbao.cms.dto.AppException;
import com.hanhbao.cms.dto.BrandRequest;
import com.hanhbao.cms.entity.Brand;
import com.hanhbao.cms.repository.BrandRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandRepository brandRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(brandRepository.findAll()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody BrandRequest req) {
        if (brandRepository.existsByBrandSlug(req.getBrandSlug()))
            throw AppException.conflict("Brand slug already exists");
        Brand brand = Brand.builder()
                .brandName(req.getBrandName())
                .brandSlug(req.getBrandSlug())
                .build();
        return ResponseEntity.status(201).body(ApiResponse.created(brandRepository.save(brand)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> update(@PathVariable Integer id,
                                                 @Valid @RequestBody BrandRequest req) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Brand not found"));
        brand.setBrandName(req.getBrandName());
        brand.setBrandSlug(req.getBrandSlug());
        return ResponseEntity.ok(ApiResponse.ok(brandRepository.save(brand)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Integer id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Brand not found"));
        brandRepository.delete(brand);
        return ResponseEntity.ok(ApiResponse.ok("Deleted", null));
    }
}