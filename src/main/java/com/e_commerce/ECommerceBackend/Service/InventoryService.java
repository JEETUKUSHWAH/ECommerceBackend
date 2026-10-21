package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.InventoryReservation;
import com.e_commerce.ECommerceBackend.Entity.OrderItem;
import com.e_commerce.ECommerceBackend.Entity.ReservationStatus;
import com.e_commerce.ECommerceBackend.Repository.InventoryRepository;
import com.e_commerce.ECommerceBackend.Repository.InventoryReservationRepository;
import com.e_commerce.ECommerceBackend.exception.OutOfStockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryReservationRepository reservationRepository;

    /**
     * Holds stock without moving it. Runs inside the order-creation transaction, so
     * if anything later fails the holds disappear with the rollback.
     */
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void reserve(UUID orderId, List<OrderItem> items) {
        for (OrderItem item : items) {
            int updated = inventoryRepository.tryReserve(item.getProductId(), item.getQuantity());
            if (updated == 0) {
                throw new OutOfStockException(
                        "Not enough stock for %s (requested %d)".formatted(item.getSku(), item.getQuantity()));
            }
            reservationRepository.save(
                    InventoryReservation.held(orderId, item.getProductId(), item.getQuantity()));
        }
    }

    /** Payment confirmed. Idempotent: reservations already COMMITTED are skipped. */
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void commit(UUID orderId) {
        for (InventoryReservation r : reservationRepository.findByOrderIdAndStatus(orderId, ReservationStatus.HELD)) {
            int updated = inventoryRepository.commitReservation(r.getProductId(), r.getQuantity());
            if (updated == 0) {
                // Should be impossible; surfaces a real accounting bug rather than hiding it.
                throw new IllegalStateException(
                        "Reservation %s for order %s could not be committed".formatted(r.getId(), orderId));
            }
            r.setStatus(ReservationStatus.COMMITTED);
            reservationRepository.save(r);
        }
    }

    /** Order cancelled, failed or swept. Idempotent for the same reason. */
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void release(UUID orderId) {
        for (InventoryReservation r : reservationRepository.findByOrderIdAndStatus(orderId, ReservationStatus.HELD)) {
            inventoryRepository.releaseReservation(r.getProductId(), r.getQuantity());
            r.setStatus(ReservationStatus.RELEASED);
            reservationRepository.save(r);
        }
    }
}
