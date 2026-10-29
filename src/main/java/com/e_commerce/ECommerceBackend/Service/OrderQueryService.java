package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.Order;
import com.e_commerce.ECommerceBackend.Entity.OrderStatus;
import com.e_commerce.ECommerceBackend.Repository.OrderRepository;
import com.e_commerce.ECommerceBackend.dto.response.OrderResponse;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import com.e_commerce.ECommerceBackend.exception.CannotPerformActionException;
import com.e_commerce.ECommerceBackend.exception.NotFoundException;
import com.e_commerce.ECommerceBackend.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderQueryService {

    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public OrderResponse get(UUID userId, UUID orderId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .map(OrderResponse::from)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " not found"));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> list(UUID userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID orderId){
        return orderRepository.findById(orderId)
                .map(OrderResponse::from)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " not found"));

    }

    @Transactional
    public PageResponse<OrderResponse> getAllOrder(Pageable pageable) {
        Page<Order> page = orderRepository.findAll(pageable);
        return PageResponse.from(page.map(OrderResponse::from));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getAllConfirmedOrders(Pageable pageable) {
        Page<Order> page = orderRepository.findByStatus(
                OrderStatus.CONFIRMED, pageable
        );

        return PageResponse.from(page.map(OrderResponse::from));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getAllCancelledOrders(Pageable pageable) {
        Page<Order> page = orderRepository.findByStatus(
                OrderStatus.CANCELLED, pageable
        );

        return PageResponse.from(page.map(OrderResponse::from));
    }

    @Transactional
    public OrderResponse cancelOrder(UUID orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new NotFoundException("Order " + orderId + " not found"));
        if (order.getStatus().equals(OrderStatus.CANCELLED)) {
            throw new CannotPerformActionException(orderId, "Can't cancel the order, order is already cancelled ");
        }
        if (order.getStatus().equals(OrderStatus.SHIPPED)) {
            throw new CannotPerformActionException(orderId, "Can't cancel the order, order is shipped ");
        }

        if (order.getStatus().equals(OrderStatus.DELIVERED)) {
            throw new CannotPerformActionException(orderId, "Can't cancel the order, order is delivered ");
        }

        order.cancel("No reason found");
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse cancelOrderByCustomer(UUID userId, UUID orderId, String reason) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId).orElseThrow(() -> new NotFoundException("Order " + orderId + " not found"));
        if (order.getStatus().equals(OrderStatus.CANCELLED)) {
            throw new CannotPerformActionException(orderId, "Can't cancel the order, order is already cancelled ");
        }
        if (order.getStatus().equals(OrderStatus.SHIPPED)) {
            throw new CannotPerformActionException(orderId, "Can't cancel the order, order is shipped ");
        }

        if (order.getStatus().equals(OrderStatus.DELIVERED)) {
            throw new CannotPerformActionException(orderId, "Can't cancel the order, order is delivered ");
        }

        order.cancel(reason);
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(UUID orderId, OrderStatus orderStatus) {

        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order not found for id: "+ orderId));
        if (order.getStatus().equals(orderStatus)) {
            throw  new CannotPerformActionException(orderId, "Cannot update the product status as it was already "+ orderStatus+" " );
        }

        order.updateOrderStatus(orderStatus);
        return OrderResponse.from(order);

    }
}
