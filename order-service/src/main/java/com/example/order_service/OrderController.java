package com.example.order_service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private ProductFeignClient productFeignClient;
    
    private final Map<Long, Order> orders = new HashMap<>();

    public OrderController() {
        // 初始化一些測試數據
        orders.put(1L, new Order(1L, 1L, 2, "PENDING"));
        orders.put(2L, new Order(2L, 2L, 1, "COMPLETED"));
        orders.put(3L, new Order(3L, 3L, 1, "PENDING"));
    }

    @GetMapping("/{id}")
    @CircuitBreaker(name = "productService", fallbackMethod = "getOrderFallback")
    @Retry(name = "productService")
    public CompletableFuture<OrderWithProduct> getOrder(@PathVariable Long id) {
        logger.info("Getting order with id: {}", id);
        
        return CompletableFuture.supplyAsync(() -> {
            Order order = orders.get(id);
            if (order == null) {
                throw new RuntimeException("Order not found with id: " + id);
            }
            
            // 通過 Feign 調用 product-service
            Product product = productFeignClient.getProduct(order.getProductId());
            
            return new OrderWithProduct(order, product);
        });
    }

    public CompletableFuture<OrderWithProduct> getOrderFallback(Long id, Exception ex) {
        logger.warn("Fallback method called for order id: {}, error: {}", id, ex.getMessage());
        
        Order order = orders.get(id);
        if (order == null) {
            order = new Order(id, 0L, 0, "UNKNOWN");
        }
        
        Product fallbackProduct = new Product(
            order.getProductId(), "Product unavailable", 0.0, "Unknown"
        );
        
        return CompletableFuture.completedFuture(new OrderWithProduct(order, fallbackProduct));
    }

    @GetMapping
    public Map<Long, Order> getAllOrders() {
        logger.info("Getting all orders");
        return orders;
    }

    @PostMapping
    public Order createOrder(@RequestBody CreateOrderRequest request) {
        logger.info("Creating new order for product id: {}", request.getProductId());
        
        Long newId = (long) (orders.size() + 1);
        Order newOrder = new Order(newId, request.getProductId(), request.getQuantity(), "PENDING");
        orders.put(newId, newOrder);
        
        return newOrder;
    }


    // 內部類別
    public static class Order {
        private Long id;
        private Long productId;
        private Integer quantity;
        private String status;

        public Order() {}

        public Order(Long id, Long productId, Integer quantity, String status) {
            this.id = id;
            this.productId = productId;
            this.quantity = quantity;
            this.status = status;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class OrderWithProduct {
        private Order order;
        private Product product;

        public OrderWithProduct() {}

        public OrderWithProduct(Order order, Product product) {
            this.order = order;
            this.product = product;
        }

        // Getters and Setters
        public Order getOrder() { return order; }
        public void setOrder(Order order) { this.order = order; }
        public Product getProduct() { return product; }
        public void setProduct(Product product) { this.product = product; }
    }

    public static class CreateOrderRequest {
        private Long productId;
        private Integer quantity;

        public CreateOrderRequest() {}

        public CreateOrderRequest(Long productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }

        // Getters and Setters
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
}