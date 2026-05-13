package com.hanhbao.cms.controller;

import com.hanhbao.cms.dto.ApiResponse;
import com.hanhbao.cms.dto.ProductRequest;
import com.hanhbao.cms.dto.VariantRequest;
import com.hanhbao.cms.entity.ProductStatus;
import com.hanhbao.cms.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // --- Public ---

    @GetMapping
    public ResponseEntity<ApiResponse<?>> search(
            @RequestParam(required = false) String        keyword,
            @RequestParam(required = false) Integer       categoryId,
            @RequestParam(required = false) String        categorySlug,  // ← thêm
            @RequestParam(required = false) Integer       brandId,
            @RequestParam(required = false) ProductStatus status,
            @RequestParam(defaultValue = "0")    int    page,
            @RequestParam(defaultValue = "20")   int    size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc")      String sortDir) {

        var pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.fromString(sortDir), sortBy));
        return ResponseEntity.ok(ApiResponse.ok(
                productService.search(keyword, categoryId, categorySlug,
                        brandId, status, pageable)));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<?>> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getBySlug(slug)));
    }



    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody ProductRequest req) {
        return ResponseEntity.status(201).body(ApiResponse.created(productService.create(req)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<?>> update(@PathVariable Integer id,
                                                 @Valid @RequestBody ProductRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(productService.update(id, req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Integer id) {
        productService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Deleted successfully", null));
    }

    @PostMapping("/{id}/variants")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<?>> addVariant(@PathVariable Integer id,
                                                     @Valid @RequestBody VariantRequest req) {
        return ResponseEntity.status(201).body(ApiResponse.created(productService.addVariant(id, req)));
    }
}
