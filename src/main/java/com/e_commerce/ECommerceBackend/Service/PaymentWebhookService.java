package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.Order;
import com.e_commerce.ECommerceBackend.Entity.ProcessedEvent;
import com.e_commerce.ECommerceBackend.Repository.OrderRepository;
import com.e_commerce.ECommerceBackend.Repository.ProcessedEventRepository;
import com.e_commerce.ECommerceBackend.dto.response.OrderResponse;
import com.e_commerce.ECommerceBackend.dto.Requests.PaymentWebhookRequest;
import com.e_commerce.ECommerceBackend.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gateways deliver at-least-once. Three independent guards here:
 *
 *   1. processed_events insert  -> same event id is dropped on the floor
 *   2. SELECT ... FOR UPDATE    -> two deliveries cannot interleave
 *   3. order state machine      -> a second confirmation is a silent no-op
 *
 * Guard 3 is the one that saves you when 1 and 2 are misconfigured.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookService {

    private final ProcessedEventRepository processedEventRepository;
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;
    private final CartService cartService;
    private final OutboxService outboxService;

    @Transactional
    public void handle(PaymentWebhookRequest event) {

        if (processedEventRepository.existsById(event.eventId())) {
            log.info("Ignoring duplicate webhook {}", event.eventId());
            return;
        }
        try {
            processedEventRepository.saveAndFlush(new ProcessedEvent(event.eventId(), event.type()));
        } catch (DataIntegrityViolationException concurrentDelivery) {
            log.debug("Concurrent duplicate webhook {}", event.eventId());
            return;
        }

        orderRepository.lockRow(event.orderId())
                .orElseThrow(() -> new NotFoundException("Order " + event.orderId() + " not found"));
        Order order = orderRepository.findById(event.orderId())
                .orElseThrow(() -> new NotFoundException("Order " + event.orderId() + " not found"));

        switch (event.type()) {
            case "payment.succeeded" -> confirm(order, event);
            case "payment.failed" -> fail(order, event);
            default -> log.warn("Unhandled webhook type {}", event.type());
        }
    }

    private void confirm(Order order, PaymentWebhookRequest event) {
        if (!order.confirmPayment(event.paymentId())) {
            log.info("Order {} already confirmed; nothing to do", order.getId());
            return;
        }
        inventoryService.commit(order.getId());
        cartService.clearOrderedItems(order);   // no-op for BUY_NOW
        outboxService.record("ORDER", order.getId().toString(), "ORDER_CONFIRMED", OrderResponse.from(order));
        log.info("Order {} confirmed with payment {}", order.getId(), event.paymentId());
    }

    private void fail(Order order, PaymentWebhookRequest event) {
        if (!order.failPayment(event.failureReason())) {
            return;
        }
        inventoryService.release(order.getId());
        outboxService.record("ORDER", order.getId().toString(), "ORDER_PAYMENT_FAILED", OrderResponse.from(order));
        log.info("Order {} payment failed: {}", order.getId(), event.failureReason());
    }
}

