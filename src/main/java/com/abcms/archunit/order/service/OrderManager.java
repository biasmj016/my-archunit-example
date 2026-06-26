package com.abcms.archunit.order.service;

import com.abcms.archunit.order.model.Order;
import com.abcms.archunit.order.repository.OrderRepository;
import org.springframework.stereotype.Service;

// 서비스 클래스 네이밍 위반
@Service
public class OrderManager {

    private final OrderRepository orderRepository;

    public OrderManager(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order reorder(Long previousOrderId) {
        Order prev = orderRepository.findById(previousOrderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + previousOrderId));
        long id = System.nanoTime();
        return orderRepository.save(new Order(id, prev.getUserId(), prev.getProduct(), prev.getQuantity()));
    }
}
