package com.example.order.client;

import com.example.order.dto.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Declarative REST client for product-service, resolved via Eureka service discovery
 * (the "product-service" name is looked up in the registry - no hardcoded host/port).
 */
@FeignClient(name = "product-service", fallbackFactory = ProductClientFallbackFactory.class)
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    ProductResponse getProductById(@PathVariable("id") Long id);

    @PostMapping("/api/products/{id}/reserve")
    ProductResponse reserveStock(@PathVariable("id") Long id, @RequestBody Map<String, Integer> body);
}
