package com.hanhbao.cms.controller;

import com.hanhbao.cms.dto.ApiResponse;
import com.hanhbao.cms.dto.ReviewRequest;
import com.hanhbao.cms.dto.UserPrincipal;
import com.hanhbao.cms.entity.ReviewStatus;
import com.hanhbao.cms.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<?>> getByProduct(
            @PathVariable Integer productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(reviewService.getApprovedByProduct(productId, pageable)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ReviewRequest req) {
        return ResponseEntity.status(201)
                .body(ApiResponse.created(reviewService.create(principal.getUserId(), req)));
    }

    @PatchMapping("/{id}/moderate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> moderate(
            @PathVariable Integer id,
            @RequestParam ReviewStatus status) {
        return ResponseEntity.ok(ApiResponse.ok(reviewService.moderate(id, status)));
    }
}