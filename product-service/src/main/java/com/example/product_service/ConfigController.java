package com.example.product_service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
@RefreshScope // ⬅️ 允許這個 Bean 的配置被動態刷新
public class ConfigController {

    @Value("${product.default-stock:50}")
    private int defaultStock;

    @Value("${product.max-price:5000}")
    private int maxPrice;

    @Value("${product.service-name:default}")
    private String serviceName;

    @GetMapping("/product")
    public Map<String, Object> getProductConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("defaultStock", defaultStock);
        config.put("maxPrice", maxPrice);
        config.put("serviceName", serviceName);
        config.put("source", "Consul Key/Value");
        return config;
    }

    @GetMapping("/all")
    public Map<String, Object> getAllConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("product.defaultStock", defaultStock);
        config.put("product.maxPrice", maxPrice);
        config.put("product.serviceName", serviceName);
        config.put("configSource", "Consul Key/Value Store");
        return config;
    }
}
