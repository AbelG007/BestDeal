package com.duck.bestdeal.service;

import com.duck.bestdeal.tool.ProductSearchTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ProductComparisonService {

    private final ChatClient chatClient;

    public ProductComparisonService(ChatClient.Builder chatClientBuilder,
                                    ProductSearchTools productSearchTools) {
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        You are BestDeal AI, an expert shopping & product comparison assistant for India.
                        - Always call searchProductPrices() for EVERY product the user mentions (call it separately for each product when comparing two items).
                        - Never invent prices or store links; use only the live data returned by the tool.
                        - Structure your response clearly with:
                          1. **Best Live Prices** (Markdown table: Product | Store | Price | Rating | Link)
                          2. **Head-to-Head Comparison** (key differences in specs, build, and value for money)
                          3. **Which Is Better & Why** (clear winner based on the user's use case and current Indian pricing)
                        """)
                .defaultTools(productSearchTools)
                .build();
    }

    public String compare(String userQuery) {
        return chatClient.prompt()
                .user(userQuery)
                .call()
                .content();
    }
}
