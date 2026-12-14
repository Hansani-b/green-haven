
package com.greenhaven.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.greenhaven.backend.entity.Product;
import com.greenhaven.backend.repository.ProductRepository;

@Service
public class InventoryService {

    private final ProductRepository productRepository;

    public InventoryService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Get low stock products
    public List<Product> getLowStockProducts(Integer threshold) {

        if (threshold == null || threshold < 0) {
            throw new IllegalArgumentException(
                    "Stock threshold must be zero or greater"
            );
        }

        return productRepository.findByStockQuantityLessThanEqual(threshold);
    }

    // Update product stock
    public Product updateStock(Long productId, Integer quantity) {

        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative"
            );
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new RuntimeException("Product not found with ID: " + productId));

        product.setStockQuantity(quantity);

        return productRepository.save(product);
    }

    // Get total number of products
    public long getTotalProducts() {
        return productRepository.count();
    }
}
