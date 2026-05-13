package com.hanhbao.cms.entity;



import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_item_id")
    private Integer orderItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    // Snapshot tại thời điểm mua — không JOIN để lấy
    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    @Column(name = "variant_info", nullable = false, length = 100)
    private String variantInfo;

    @Column(name = "sku", length = 100)
    private String sku;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 12)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 12)
    private BigDecimal totalPrice;
}
