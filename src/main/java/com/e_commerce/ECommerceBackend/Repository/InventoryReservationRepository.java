package com.e_commerce.ECommerceBackend.Repository;

import com.e_commerce.ECommerceBackend.Entity.InventoryReservation;
import com.e_commerce.ECommerceBackend.Entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, UUID> {
    List<InventoryReservation> findByOrderId(UUID orderId);
    List<InventoryReservation> findByOrderIdAndStatus(UUID orderId, ReservationStatus status);
}
