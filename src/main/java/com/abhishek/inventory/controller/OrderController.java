package com.abhishek.inventory.controller;

import com.abhishek.inventory.entity.Order;
import com.abhishek.inventory.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Place a new order
    @PostMapping
    public Order placeOrder(@RequestBody Order orderRequest) {
        return orderService.placeOrder(orderRequest.getProductId(), orderRequest.getQuantity());
    }

    // View all orders
    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }
}