package com.example.product_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ProductDetailService {

    private static final Logger logger = LoggerFactory.getLogger(ProductDetailService.class);
    private final Map<Long, ProductController.Product> products = new HashMap<>();
    
    @Autowired
    private CircuitBreakerFactory circuitBreakerFactory;

    public ProductDetailService() {
        // 初始化一些測試數據
        products.put(1L, new ProductController.Product(1L, "iPhone 15", 999.99, "Apple"));
        products.put(2L, new ProductController.Product(2L, "Samsung Galaxy S24", 899.99, "Samsung"));
        products.put(3L, new ProductController.Product(3L, "MacBook Pro", 1999.99, "Apple"));
    }

    // 使用 Spring Cloud Circuit Breaker
    public ProductController.Product fetchProductDetails(Long id) {
        logger.info("正在獲取商品詳情，ID: {}", id);
        
        CircuitBreaker circuitBreaker = circuitBreakerFactory.create("productService");
        
        return circuitBreaker.run(() -> {
            // 模擬可能的延遲或故障
            if (id == 999L) {
                logger.error("模擬商品服務故障");
                throw new RuntimeException("模擬商品服務故障");
            }
            
            try {
                // 模擬處理時間
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("處理被中斷", e);
            }
            
            ProductController.Product product = products.get(id);
            if (product == null) {
                logger.error("商品不存在，ID: {}", id);
                throw new RuntimeException("商品不存在，ID: " + id);
            }
            
            logger.info("成功獲取商品: {}", product.getName());
            return product;
        }, throwable -> {
            logger.warn("商品服務降級處理，ID: {}, 錯誤: {}", id, throwable.getMessage());
            return new ProductController.Product(id, "Fallback Product", 0.0, "Unknown");
        });
    }

    // 獲取所有商品
    public Map<Long, ProductController.Product> getAllProducts() {
        return products;
    }
}
