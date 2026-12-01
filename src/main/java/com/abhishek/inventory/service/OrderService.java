package com.abhishek.inventory.service;

import com.abhishek.inventory.entity.Order;
import com.abhishek.inventory.entity.Product;
import com.abhishek.inventory.repository.OrderRepository;
import com.abhishek.inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Order placeOrder(Order orderRequest) {
        if (orderRequest.getQuantity() == null || orderRequest.getQuantity() <= 0) {
            throw new RuntimeException("Order quantity must be greater than zero");
        }

        Product product = productRepository.findById(orderRequest.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + orderRequest.getProductId()));

        if (product.getQuantity() < orderRequest.getQuantity()) {
            throw new RuntimeException("Not enough stock! Available: " + product.getQuantity());
        }

        // Deduct stock (triggers @Version optimistic lock check on save)
        product.setQuantity(product.getQuantity() - orderRequest.getQuantity());
        productRepository.save(product);

        Order order = new Order();
        order.setProductId(product.getId());
        order.setProductName(product.getName());
        order.setQuantity(orderRequest.getQuantity());
        order.setTotalPrice(product.getPrice() * orderRequest.getQuantity());
        order.setStatus("PLACED");

        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Page<Order> getAllOrders(int page, int size) {
        return orderRepository.findAll(PageRequest.of(page, size, Sort.by("id").descending()));
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatusIgnoreCase(status);
    }

    @Transactional
    public Order completeOrder(Long id) {
        Order order = getOrderById(id);
        if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {
            throw new RuntimeException("Cannot complete a cancelled order");
        }
        order.setStatus("COMPLETED");
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long id) {
        Order order = getOrderById(id);
        if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {
            throw new RuntimeException("Order is already cancelled");
        }

        // Restore stock atomically on cancellation
        Product product = productRepository.findById(order.getProductId())
                .orElseThrow(() -> new RuntimeException("Associated product not found"));
        product.setQuantity(product.getQuantity() + order.getQuantity());
        productRepository.save(product);

        order.setStatus("CANCELLED");
        return orderRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        orderRepository.delete(order);
    }
}