package com.e_commerce.ECommerceBackend.Repository;

import com.e_commerce.ECommerceBackend.Entity.Inventory;
import com.e_commerce.ECommerceBackend.Entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    /**
     * Conditional UPDATE: the check and the write are one atomic statement, so two
     * concurrent buyers of the last unit cannot both succeed. Returns rows affected
     * (1 = reserved, 0 = not enough stock). Never read-modify-write in Java here.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE inventory
               SET reserved = reserved + :qty,
                   version  = version + 1
             WHERE product_id = :productId
               AND available - reserved >= :qty
            """, nativeQuery = true)
    int tryReserve(@Param("productId") UUID productId, @Param("qty") int qty);

    /** Payment succeeded: the held units leave the warehouse for real. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE inventory
               SET available = available - :qty,
                   reserved  = reserved  - :qty,
                   version   = version + 1
             WHERE product_id = :productId
               AND reserved  >= :qty
               AND available >= :qty
            """, nativeQuery = true)
    int commitReservation(@Param("productId") UUID productId, @Param("qty") int qty);

    /** Order abandoned or failed: give the hold back, stock never actually moved. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE inventory
               SET reserved = reserved - :qty,
                   version  = version + 1
             WHERE product_id = :productId
               AND reserved >= :qty
            """, nativeQuery = true)
    int releaseReservation(@Param("productId") UUID productId, @Param("qty") int qty);

    Optional<Inventory> findByProductId(UUID uuid);
}
