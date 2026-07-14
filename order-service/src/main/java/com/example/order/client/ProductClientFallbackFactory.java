package com.example.order.client;

import com.example.order.dto.ProductResponse;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Circuit-breaker fallback: if product-service is unreachable, fail fast with a clear
 * exception instead of hanging or throwing a raw Feign exception up the stack.
 */
@Component
public class ProductClientFallbackFactory implements FallbackFactory<ProductClient> {

    @Override
    public ProductClient create(Throwable cause) {
        return new ProductClient() {
            @Override
            public ProductResponse getProductById(Long id) {
                throw new IllegalStateException("product-service is unavailable, cannot fetch product " + id, cause);
            }

            @Override
            public ProductResponse reserveStock(Long id, Map<String, Integer> body) {
                throw new IllegalStateException("product-service is unavailable, cannot reserve stock for product " + id, cause);
            }
        };
    }
}
