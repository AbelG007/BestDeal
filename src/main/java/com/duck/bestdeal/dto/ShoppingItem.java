package com.duck.bestdeal.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShoppingItem(
        String title,
        String source,      // Store name (Amazon.in, Flipkart, Croma, etc.)
        String price,       // e.g., "₹29,990.00"
        Double rating,
        Integer ratingCount,
        String delivery,
        String link
) {}
