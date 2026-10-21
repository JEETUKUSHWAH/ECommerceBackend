package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderUpdater {

    private final OrderRepository orderRepository;

    /** Runs after the creating transaction has committed, in its own transaction. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void attachPaymentIntent(UUID orderId, String paymentIntentId) {
        orderRepository.findById(orderId).ifPresent(order -> order.attachPaymentIntent(paymentIntentId));
    }
}
