package com.duck.bestdeal.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SerperShoppingResponse(List<ShoppingItem> shopping) {}
