package com.e_commerce.ECommerceBackend.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

/** A frozen price snapshot of one product, taken when checkout started. */
@Entity
@Table(name = "checkout_lines")
@Getter
@Setter
@NoArgsConstructor
public class CheckoutLine {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private CheckoutSession session;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "line_total", nullable = false, precision = 19, scale = 2)
    private BigDecimal lineTotal;

    public static CheckoutLine of(Product product, int quantity) {
        CheckoutLine line = new CheckoutLine();
        line.productId = product.getProductId();
        line.sku = product.getSku();
        line.name = product.getName();
        line.unitPrice = product.getPrice();
        line.quantity = quantity;
        line.lineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        return line;
    }
}
