package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.Order;
import com.e_commerce.ECommerceBackend.Entity.OrderStatus;
import com.e_commerce.ECommerceBackend.Repository.OrderRepository;
import com.e_commerce.ECommerceBackend.config.AppProperties;
import com.e_commerce.ECommerceBackend.dto.response.OrderResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Without this, every abandoned checkout would hold stock forever and the shop
 * would look sold out while nothing was actually sold.
 *
 * In a multi-instance deployment, wrap this in ShedLock or an advisory lock so
 * only one node sweeps at a time.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderSweeper {

    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;
    private final OutboxService outboxService;
    private final AppProperties properties;

    @Scheduled(fixedDelayString = "PT1M")
    @Transactional
    public void cancelUnpaidOrders() {
        Instant cutoff = Instant.now().minus(properties.order().paymentWindow());
        List<Order> stale = orderRepository.findStale(OrderStatus.PENDING_PAYMENT.name(), cutoff);

        for (Order order : stale) {
            if (order.cancel("Payment not completed within the allowed window")) {
                inventoryService.release(order.getId());
                outboxService.record("ORDER", order.getId().toString(),
                        "ORDER_CANCELLED", OrderResponse.from(order));
                log.info("Swept unpaid order {}", order.getId());
            }
        }
    }
}
