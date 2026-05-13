package com.hanhbao.cms.service;

import com.hanhbao.cms.dto.AppException;
import com.hanhbao.cms.dto.CreateOrderRequest;
import com.hanhbao.cms.dto.OrderResponse;
import com.hanhbao.cms.dto.UpdateOrderStatusRequest;
import com.hanhbao.cms.entity.*;
import com.hanhbao.cms.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository variantRepository;
    private final StockRepository stockRepository;
    private final CouponRepository couponRepository;
    private final AddressRepository addressRepository;

    @Transactional(readOnly = true)
    public Page<OrderResponse> getMyOrders(Integer userId, OrderStatus status, Pageable pageable) {
        return orderRepository.filter(userId, status, pageable).map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getByCode(String orderCode, Integer currentUserId, boolean isAdmin) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> AppException.notFound("Order not found: " + orderCode));
        if (!isAdmin && !order.getUser().getUserId().equals(currentUserId))
            throw AppException.forbidden("Access denied");
        return mapToResponse(order);
    }

    @Transactional
    public OrderResponse createOrder(Integer userId, CreateOrderRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AppException.notFound("User not found"));

        // --- 1. Xác định địa chỉ giao hàng ---
        String shippingName, shippingPhone, shippingAddress;
        if (req.getAddressId() != null) {
            Address address = addressRepository.findById(req.getAddressId())
                    .orElseThrow(() -> AppException.notFound("Address not found"));
            if (!address.getUser().getUserId().equals(userId))
                throw AppException.forbidden("Address does not belong to user");
            shippingName = address.getFullName();
            shippingPhone = address.getPhone();
            shippingAddress = address.getDetail(); // có thể format đầy đủ hơn
        } else {
            if (req.getShippingFullName() == null || req.getShippingAddress() == null)
                throw AppException.badRequest("Shipping info is required");
            shippingName = req.getShippingFullName();
            shippingPhone = req.getShippingPhone();
            shippingAddress = req.getShippingAddress();
        }

        // --- 2. Reserve stock cho từng item (optimistic lock) ---
        List<OrderItem> items = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (var itemReq : req.getItems()) {
            ProductVariant variant = variantRepository.findById(itemReq.getVariantId())
                    .orElseThrow(() -> AppException.notFound("Variant not found: " + itemReq.getVariantId()));

            if (!variant.getIsActive())
                throw AppException.badRequest("Variant is not available: " + variant.getSku());

            Stock stock = stockRepository.findByVariantVariantId(variant.getVariantId())
                    .orElseThrow(() -> AppException.notFound("Stock not found for variant: " + variant.getVariantId()));

            // Atomic reserve với optimistic lock
            int affected = stockRepository.reserveStock(
                    variant.getVariantId(), itemReq.getQuantity(), stock.getVersion()
            );
            if (affected == 0)
                throw AppException.badRequest("Insufficient stock for: " + variant.getSku());

            BigDecimal lineTotal = variant.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            subtotal = subtotal.add(lineTotal);

            items.add(OrderItem.builder()
                    .variant(variant)
                    .productName(variant.getProduct().getProductName())
                    .variantInfo(variant.getSize() + " / " + variant.getColor())
                    .sku(variant.getSku())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(variant.getPrice())
                    .totalPrice(lineTotal)
                    .build());
        }

        // --- 3. Áp dụng coupon (atomic) ---
        BigDecimal discountAmount = BigDecimal.ZERO;
        Coupon coupon = null;
        if (req.getCouponCode() != null) {
            coupon = couponRepository.findByCode(req.getCouponCode())
                    .orElseThrow(() -> AppException.notFound("Coupon not found: " + req.getCouponCode()));

            if (subtotal.compareTo(coupon.getMinOrderValue()) < 0)
                throw AppException.badRequest("Order does not meet minimum value for coupon");

            int applied = couponRepository.atomicApply(req.getCouponCode());
            if (applied == 0)
                throw AppException.badRequest("Coupon is expired or quota exceeded");

            discountAmount = calculateDiscount(coupon, subtotal);
        }

        // --- 4. Tính shipping fee (có thể tích hợp API vận chuyển) ---
        BigDecimal shippingFee = BigDecimal.valueOf(30000); // placeholder

        BigDecimal totalAmount = subtotal.subtract(discountAmount).add(shippingFee);

        // --- 5. Tạo đơn hàng ---
        Order order = Order.builder()
                .user(user)
                .coupon(coupon)
                .orderCode(generateOrderCode())
                .shippingFullName(shippingName)
                .shippingPhone(shippingPhone)
                .shippingAddress(shippingAddress)
                .subtotal(subtotal)
                .discountAmount(discountAmount)
                .shippingFee(shippingFee)
                .totalAmount(totalAmount)
                .paymentMethod(req.getPaymentMethod())
                .note(req.getNote())
                .build();

        orderRepository.save(order);

        // Liên kết items với order
        items.forEach(item -> item.setOrder(order));
        orderItemRepository.saveAll(items);
        order.setItems(items);

        // --- 6. Ghi log khởi tạo ---
        logStatusChange(order, null, OrderStatus.PENDING, userId, "Order created");

        return mapToResponse(order);
    }

    @Transactional
    public OrderResponse updateStatus(Integer orderId, UpdateOrderStatusRequest req, Integer changedBy) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> AppException.notFound("Order not found"));

        validateStatusTransition(order.getStatus(), req.getStatus());

        OrderStatus fromStatus = order.getStatus();
        order.setStatus(req.getStatus());

        // Khi hủy đơn — hoàn lại stock đã reserved
        if (req.getStatus() == OrderStatus.CANCELLED) {
            releaseStockForOrder(order);
            if (order.getCoupon() != null) {
                // Không roll back used_count vì coupon đã được apply
                // Tuỳ policy, có thể tạo refund coupon riêng
            }
        }

        // Khi hoàn thành — confirm sold (trừ reserved)
        if (req.getStatus() == OrderStatus.COMPLETED) {
            confirmStockSold(order);
        }

        orderRepository.save(order);
        logStatusChange(order, fromStatus, req.getStatus(), changedBy, req.getNote());

        return mapToResponse(order);
    }

    @Transactional
    public void cancelMyOrder(Integer orderId, Integer userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> AppException.notFound("Order not found"));

        if (!order.getUser().getUserId().equals(userId))
            throw AppException.forbidden("Access denied");

        if (order.getStatus() != OrderStatus.PENDING)
            throw AppException.badRequest("Only pending orders can be cancelled");

        order.setStatus(OrderStatus.CANCELLED);
        releaseStockForOrder(order);
        orderRepository.save(order);
        logStatusChange(order, OrderStatus.PENDING, OrderStatus.CANCELLED, userId, "Cancelled by customer");
    }

    // --- Private helpers ---

    private void releaseStockForOrder(Order order) {
        order.getItems().forEach(item ->
                stockRepository.releaseReserved(item.getVariant().getVariantId(), item.getQuantity())
        );
    }

    private void confirmStockSold(Order order) {
        order.getItems().forEach(item ->
                stockRepository.confirmSold(item.getVariant().getVariantId(), item.getQuantity())
        );
    }

    private void logStatusChange(Order order, OrderStatus from, OrderStatus to,
                                 Integer changedBy, String note) {
        historyRepository.save(OrderStatusHistory.builder()
                .order(order)
                .fromStatus(from)
                .toStatus(to)
                .changedBy(changedBy)
                .note(note)
                .build());
    }

    private BigDecimal calculateDiscount(Coupon coupon, BigDecimal subtotal) {
        BigDecimal discount;
        if (coupon.getType() == CouponType.PERCENT) {
            discount = subtotal.multiply(coupon.getValue())
                    .divide(BigDecimal.valueOf(100));
            if (coupon.getMaxDiscount() != null && discount.compareTo(coupon.getMaxDiscount()) > 0)
                discount = coupon.getMaxDiscount();
        } else {
            discount = coupon.getValue();
        }
        return discount.min(subtotal); // không giảm hơn subtotal
    }

    private void validateStatusTransition(OrderStatus from, OrderStatus to) {
        boolean valid = switch (from) {
            case PENDING -> to == OrderStatus.CONFIRMED || to == OrderStatus.CANCELLED;
            case CONFIRMED -> to == OrderStatus.SHIPPING || to == OrderStatus.CANCELLED;
            case SHIPPING -> to == OrderStatus.COMPLETED || to == OrderStatus.CANCELLED;
            default -> false;
        };
        if (!valid)
            throw AppException.badRequest("Invalid status transition: " + from + " → " + to);
    }

    private String generateOrderCode() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int random = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "ORD-" + date + "-" + random;
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderResponse.ItemInfo> items = order.getItems().stream()
                .map(i -> OrderResponse.ItemInfo.builder()
                        .orderItemId(i.getOrderItemId())
                        .productName(i.getProductName())
                        .variantInfo(i.getVariantInfo())
                        .sku(i.getSku())
                        .quantity(i.getQuantity())
                        .unitPrice(i.getUnitPrice())
                        .totalPrice(i.getTotalPrice())
                        .build())
                .toList();

        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .orderCode(order.getOrderCode())
                .shippingFullName(order.getShippingFullName())
                .shippingPhone(order.getShippingPhone())
                .shippingAddress(order.getShippingAddress())
                .subtotal(order.getSubtotal())
                .discountAmount(order.getDiscountAmount())
                .shippingFee(order.getShippingFee())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .note(order.getNote())
                .createdAt(order.getCreatedAt())
                .items(items)
                .build();
    }
}