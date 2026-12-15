
package com.greenhaven.backend.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.greenhaven.backend.entity.Order;
import com.greenhaven.backend.entity.OrderItem;
import com.greenhaven.backend.entity.OrderStatus;
import com.greenhaven.backend.entity.Product;
import com.greenhaven.backend.repository.OrderItemRepository;
import com.greenhaven.backend.repository.OrderRepository;
import com.greenhaven.backend.repository.ProductRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductRepository productRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Order not found with ID: " + id));
    }

    @Transactional
    public Order createOrder(Order order, List<OrderItem> items) {

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must contain at least one product");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItem item : items) {

            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new IllegalArgumentException(
                        "Product quantity must be greater than zero");
            }

            if (item.getProduct() == null ||
                    item.getProduct().getId() == null) {
                throw new IllegalArgumentException(
                        "Product ID is required");
            }

            Product product = productRepository.findById(
                    item.getProduct().getId()
            ).orElseThrow(() ->
                    new RuntimeException("Product not found"));

            if (!product.isActive()) {
                throw new RuntimeException(
                        product.getName() + " is not available");
            }

            if (product.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient stock for " + product.getName());
            }

            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            totalAmount = totalAmount.add(itemTotal);

            item.setProduct(product);
            item.setPrice(product.getPrice());
        }

        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.PENDING);

        Order savedOrder = orderRepository.save(order);

        for (OrderItem item : items) {

            Product product = item.getProduct();

            product.setStockQuantity(
                    product.getStockQuantity() - item.getQuantity()
            );

            productRepository.save(product);

            item.setOrder(savedOrder);
            orderItemRepository.save(item);
        }

        return savedOrder;
    }

    public List<OrderItem> getOrderItems(Long orderId) {

        getOrderById(orderId);

        return orderItemRepository.findByOrderId(orderId);
    }

    public Order updateOrderStatus(Long id, OrderStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Order status is required");
        }

        Order order = getOrderById(id);

        order.setStatus(status);

        return orderRepository.save(order);
    }


    @Transactional
    public Order cancelOrder(Long id) {

        Order order = getOrderById(id);

        if (order.getStatus() != OrderStatus.PENDING &&
                order.getStatus() != OrderStatus.CONFIRMED) {

            throw new RuntimeException(
                    "Only pending or confirmed orders can be cancelled");
        }

        List<OrderItem> items = orderItemRepository.findByOrderId(id);

        // Restore product stock
        for (OrderItem item : items) {

            Product product = item.getProduct();

            product.setStockQuantity(
                    product.getStockQuantity() + item.getQuantity()
            );

            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);

        return orderRepository.save(order);
    }

}
