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
                        - After that written answer, append exactly one fenced code block tagged bestdeal-scores.
                          The block contains only JSON, no commentary. Use 4 to 6 criteria that match the products and the user's use case.
                          Scores are integers from 1 to 10, where 10 is better, in the same order as products.
                          Example content:
                          {"products":["Sony WH-1000XM5","Bose QC Ultra"],"criteria":[{"name":"Value","scores":[8,6]},{"name":"Comfort","scores":[9,8]},{"name":"Noise cancelling","scores":[9,8]},{"name":"Battery","scores":[8,7]}]}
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
