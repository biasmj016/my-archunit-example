package com.abcms.archunit.order.controller;

import com.abcms.archunit.order.model.Order;
import com.abcms.archunit.order.repository.OrderRepository;
import com.abcms.archunit.order.service.OrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Controller 가 Service 를 건너뛰고 Repository 에 직접 의존
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    public OrderController(OrderService orderService, OrderRepository orderRepository) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
    }

    @PostMapping
    public Order place(@RequestParam Long userId,
                       @RequestParam String product,
                       @RequestParam int quantity) {
        return orderService.placeOrder(userId, product, quantity);
    }

    @GetMapping("/{id}")
    public Order find(@PathVariable Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
    }
}
