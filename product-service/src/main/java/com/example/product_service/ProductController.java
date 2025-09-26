package com.example.product_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);
    private final Map<Long, Product> products = new HashMap<>();
    
    @Autowired
    private CircuitBreakerFactory circuitBreakerFactory;
    
    public ProductController() {
        // 初始化一些測試數據
        products.put(1L, new Product(1L, "iPhone 15", 999.99, "Apple"));
        products.put(2L, new Product(2L, "Samsung Galaxy S24", 899.99, "Samsung"));
        products.put(3L, new Product(3L, "MacBook Pro", 1999.99, "Apple"));
    }


    @GetMapping("/{id}")
    public Product getProduct(@PathVariable Long id) {
        logger.info("Getting product with id: {}", id);
        
        CircuitBreaker circuitBreaker = circuitBreakerFactory.create("productService");
        
        return circuitBreaker.run(() -> {
            // 模擬可能的延遲或錯誤
            if (id == 999L) {
                logger.error("模擬商品服務故障");
                throw new RuntimeException("模擬商品服務故障");
            }
            
            try {
                Thread.sleep(50); // 模擬處理時間
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            Product product = products.get(id);
            if (product == null) {
                logger.error("商品不存在，ID: {}", id);
                throw new RuntimeException("商品不存在，ID: " + id);
            }
            return product;
        }, throwable -> {
            logger.warn("Fallback method called for product id: {}, error: {}", id, throwable.getMessage());
            return new Product(id, "Fallback Product", 0.0, "Unknown");
        });
    }

    @GetMapping
    public Map<Long, Product> getAllProducts() {
        logger.info("Getting all products");
        return products;
    }

    @GetMapping("/test-fallback")
    public String testFallbackMethod() {
        logger.info("Testing fallback method");
        
        CircuitBreaker circuitBreaker = circuitBreakerFactory.create("productService");
        
        return circuitBreaker.run(() -> {
            throw new RuntimeException("Test error for fallback");
        }, throwable -> {
            logger.warn("Test fallback method called, error: {}", throwable.getMessage());
            return "Fallback response: " + throwable.getMessage();
        });
    }


    // 內部類別
    public static class Product {
        private Long id;
        private String name;
        private Double price;
        private String brand;

        public Product() {}

        public Product(Long id, String name, Double price, String brand) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.brand = brand;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Double getPrice() { return price; }
        public void setPrice(Double price) { this.price = price; }
        public String getBrand() { return brand; }
        public void setBrand(String brand) { this.brand = brand; }
    }
}