package com.hanhbao.cms.controller;

import com.hanhbao.cms.dto.ApiResponse;
import com.hanhbao.cms.dto.CreateOrderRequest;
import com.hanhbao.cms.dto.UpdateOrderStatusRequest;
import com.hanhbao.cms.dto.UserPrincipal;
import com.hanhbao.cms.entity.OrderStatus;
import com.hanhbao.cms.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getMyOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.getMyOrders(principal.getUserId(), status, pageable)));
    }

    @GetMapping("/{orderCode}")
    public ResponseEntity<ApiResponse<?>> getOrder(
            @PathVariable String orderCode,
            @AuthenticationPrincipal UserPrincipal principal) {

        boolean isAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.getByCode(orderCode, principal.getUserId(), isAdmin)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateOrderRequest req) {
        return ResponseEntity.status(201).body(ApiResponse.created(
                orderService.createOrder(principal.getUserId(), req)));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<?>> cancelOrder(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserPrincipal principal) {
        orderService.cancelMyOrder(id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Order cancelled", null));
    }

    // --- Admin ---

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<?>> updateStatus(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateOrderStatusRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.updateStatus(id, req, principal.getUserId())));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<?>> getAllOrders(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.getMyOrders(userId, status, pageable)));
    }
}