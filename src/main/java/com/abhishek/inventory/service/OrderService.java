package com.abhishek.inventory.service;

import com.abhishek.inventory.entity.Order;
import com.abhishek.inventory.entity.Product;
import com.abhishek.inventory.repository.OrderRepository;
import com.abhishek.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public OrderService(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order placeOrder(Long productId, Integer quantity) {
        // 1. Find the product in the database
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));

        // 2. Check if we have enough stock
        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Not enough stock! Available: " + product.getStockQuantity());
        }

        // 3. Subtract the ordered quantity from stock and save the product
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        // 4. Calculate total price and save the order
        Order order = new Order();
        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.setOrderDate(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}