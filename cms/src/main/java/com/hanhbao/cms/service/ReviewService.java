package com.hanhbao.cms.service;

import com.hanhbao.cms.dto.AppException;
import com.hanhbao.cms.dto.ReviewRequest;
import com.hanhbao.cms.dto.ReviewResponse;
import com.hanhbao.cms.entity.Review;
import com.hanhbao.cms.entity.ReviewStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hanhbao.cms.repository.OrderRepository;
import com.hanhbao.cms.repository.ProductRepository;
import com.hanhbao.cms.repository.ReviewRepository;
import com.hanhbao.cms.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getApprovedByProduct(Integer productId, Pageable pageable) {
        return reviewRepository
                .findByProductProductIdAndStatus(productId, ReviewStatus.APPROVED, pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public ReviewResponse create(Integer userId, ReviewRequest req) {
        if (reviewRepository.existsByUserUserIdAndProductProductId(userId, req.getProductId()))
            throw AppException.conflict("You have already reviewed this product");

        Review.ReviewBuilder builder = Review.builder()
                .user(userRepository.getReferenceById(userId))
                .product(productRepository.getReferenceById(req.getProductId()))
                .rating(req.getRating())
                .comment(req.getComment())
                .status(ReviewStatus.APPROVED); // Tự động duyệt để test

        // Chỉ xử lý order nếu có orderId
        if (req.getOrderId() != null) {
            try {
                var order = orderRepository.findById(req.getOrderId())
                        .orElse(null);

                if (order != null && order.getUser().getUserId().equals(userId)) {
                    boolean hasBought = order.getItems().stream()
                            .anyMatch(i -> i.getVariant().getProduct().getProductId().equals(req.getProductId()));
                    if (hasBought) {
                        builder.order(order);
                    }
                }
            } catch (Exception e) {
                // Log lỗi nhưng vẫn cho phép tạo review
                System.out.println("Order validation failed: " + e.getMessage());
            }
        }

        Review review = builder.build();
        return mapToResponse(reviewRepository.save(review));
    }

    @Transactional
    public ReviewResponse moderate(Integer reviewId, ReviewStatus status) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> AppException.notFound("Review not found"));
        review.setStatus(status);
        return mapToResponse(reviewRepository.save(review));
    }

    private ReviewResponse mapToResponse(Review r) {
        return ReviewResponse.builder()
                .reviewId(r.getReviewId())
                .userId(r.getUser().getUserId())
                .userName(r.getUser().getUserName())
                .productId(r.getProduct().getProductId())
                .rating(r.getRating())
                .comment(r.getComment())
                .status(r.getStatus())
                .createdAt(r.getCreatedAt())
                .build();
    }
}