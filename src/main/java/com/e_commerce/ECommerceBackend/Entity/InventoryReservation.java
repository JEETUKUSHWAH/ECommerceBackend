package com.e_commerce.ECommerceBackend.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_reservations")
@Getter
@Setter
@NoArgsConstructor
public class InventoryReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ReservationStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public static InventoryReservation held(UUID orderId, UUID productId, int quantity) {
        InventoryReservation r = new InventoryReservation();
        r.orderId = orderId;
        r.productId = productId;
        r.quantity = quantity;
        r.status = ReservationStatus.HELD;
        r.createdAt = Instant.now();
        return r;
    }
}
