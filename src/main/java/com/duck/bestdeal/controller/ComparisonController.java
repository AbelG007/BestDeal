package com.duck.bestdeal.controller;

import com.duck.bestdeal.dto.CompareRequest;
import com.duck.bestdeal.dto.CompareResponse;
import com.duck.bestdeal.service.ProductComparisonService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/compare")
public class ComparisonController {

    private final ProductComparisonService comparisonService;

    public ComparisonController(ProductComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    @PostMapping
    public CompareResponse compare(@RequestBody @Valid CompareRequest request) {
        return new CompareResponse(comparisonService.compare(request.query()));
    }
}
