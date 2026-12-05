package com.duck.bestdeal;



import com.duck.bestdeal.service.ProductComparisonService;
import com.duck.bestdeal.tool.ProductSearchTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductComparisonServiceTest {

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    @Mock
    private ProductSearchTools productSearchTools;

    private ProductComparisonService service;

    @BeforeEach
    void setUp() {
        when(chatClientBuilder.defaultSystem(anyString())).thenReturn(chatClientBuilder);
        when(chatClientBuilder.defaultTools(productSearchTools)).thenReturn(chatClientBuilder);
        when(chatClientBuilder.build()).thenReturn(chatClient);

        service = new ProductComparisonService(chatClientBuilder, productSearchTools);
    }

    @Test
    void compareReturnsChatClientContent() {
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.user("iPhone 16 vs Galaxy S25")).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn("Galaxy S25 offers better value.");

        String result = service.compare("iPhone 16 vs Galaxy S25");

        assertThat(result).isEqualTo("Galaxy S25 offers better value.");
    }
}
