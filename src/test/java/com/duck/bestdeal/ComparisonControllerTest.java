package com.duck.bestdeal;


import com.duck.bestdeal.controller.ComparisonController;
import com.duck.bestdeal.service.ProductComparisonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ComparisonController.class)
class ComparisonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductComparisonService comparisonService;

    @Test
    void compareEndpointReturnsRecommendation() throws Exception {
        String query = "Sony WH-1000XM5 vs Bose QC Ultra";
        String mockAnswer = "Sony WH-1000XM5 is cheaper at ₹29,990 on Amazon.in.";

        when(comparisonService.compare(query)).thenReturn(mockAnswer);

        mockMvc.perform(post("/api/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "query": "Sony WH-1000XM5 vs Bose QC Ultra" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recommendation").value(mockAnswer));
    }
}
