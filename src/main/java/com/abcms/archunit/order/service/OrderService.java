package com.abcms.archunit.order.service;

import com.abcms.archunit.order.model.Order;
import com.abcms.archunit.order.notification.OrderNotificationService;
import com.abcms.archunit.order.repository.OrderRepository;
import org.springframework.stereotype.Service;

// service → notification 참조. notification 이 다시 service 를 순환참조
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderNotificationService notificationService;

    public OrderService(OrderRepository orderRepository, OrderNotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.notificationService = notificationService;
    }

    public Order placeOrder(Long userId, String product, int quantity) {
        long id = System.nanoTime();
        Order order = orderRepository.save(new Order(id, userId, product, quantity));
        notificationService.notifyOrderPlaced(order);
        return order;
    }

    public Order findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
    }

    public void cancel(Long id) {
    }
}
