package com.duck.bestdeal.tool;

import com.duck.bestdeal.dto.SerperShoppingResponse;
import com.duck.bestdeal.dto.ShoppingItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ProductSearchTools {

    private static final Logger log = LoggerFactory.getLogger(ProductSearchTools.class);
    private static final long CACHE_TTL_SECONDS = 1800; // 30 minutes

    private final RestClient restClient;
    private final Map<String, CachedResult> cache = new ConcurrentHashMap<>();

    public ProductSearchTools(@Value("${bestdeal.serper.api-key}") String apiKey) {
        this.restClient = RestClient.builder()
                .baseUrl("https://google.serper.dev")
                .defaultHeader("X-API-KEY", apiKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    private record CachedResult(List<ShoppingItem> items, Instant expiresAt) {}

    @Tool(description = "Search live product prices, store names, ratings, and purchase links across Indian e-commerce websites (Amazon, Flipkart, Croma, Reliance Digital, etc.).")
    public List<ShoppingItem> searchProductPrices(
            @ToolParam(description = "Exact product name to search, e.g., 'Sony WH-1000XM5' or 'iPhone 16 128GB'") String productName) {

        if (productName == null || productName.isBlank()) {
            return List.of();
        }

        String key = productName.trim().toLowerCase();
        CachedResult cached = cache.get(key);
        if (cached != null && Instant.now().isBefore(cached.expiresAt())) {
            log.info(">>> Cache HIT for product: {}", productName);
            return cached.items();
        }

        log.info(">>> LLM invoked tool searchProductPrices() for: {}", productName);

        Map<String, Object> body = Map.of(
                "q", productName,
                "gl", "in",   // India store results & INR pricing
                "hl", "en",
                "num", 8      // Top 8 store listings
        );

        SerperShoppingResponse response = restClient.post()
                .uri("/shopping")
                .body(body)
                .retrieve()
                .body(SerperShoppingResponse.class);

        List<ShoppingItem> items = (response != null && response.shopping() != null)
                ? response.shopping()
                : List.of();

        cache.put(key, new CachedResult(items, Instant.now().plusSeconds(CACHE_TTL_SECONDS)));
        return items;
    }
}
