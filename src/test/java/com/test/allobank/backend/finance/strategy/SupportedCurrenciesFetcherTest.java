package com.test.allobank.backend.finance.strategy;

import com.test.allobank.backend.finance.model.ResourceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class SupportedCurrenciesFetcherTest {

    @Mock
    private WebClient webClient;
    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;
    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;
    @Mock
    private WebClient.ResponseSpec responseSpec;

    private SupportedCurrenciesFetcher supportedCurrenciesFetcher;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        supportedCurrenciesFetcher = new SupportedCurrenciesFetcher(webClient);
    }

    @Test
    void getResourceType_shouldReturnSupportedCurrencies() {
        assertEquals(ResourceType.SUPPORTED_CURRENCIES, supportedCurrenciesFetcher.getResourceType());
    }

    @Test
    void fetchData_shouldReturnCurrenciesData() {
        // Mocking WebClient response
        Map<String, String> currenciesResponse = new HashMap<>();
        currenciesResponse.put("USD", "United States Dollar");
        currenciesResponse.put("EUR", "Euro");
        currenciesResponse.put("IDR", "Indonesian Rupiah");

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec); // Mock onStatus
        when(responseSpec.bodyToMono(Object.class)).thenReturn(Mono.just(currenciesResponse));

        // Execute
        Object result = supportedCurrenciesFetcher.fetchData();

        // Verify
        assertNotNull(result);
        assertTrue(result instanceof Map);
        Map<String, String> resultMap = (Map<String, String>) result;
        assertTrue(resultMap.containsKey("USD"));
        assertEquals("Indonesian Rupiah", resultMap.get("IDR"));
    }

    @Test
    void fetchData_shouldHandleApiErrorGracefully() {
        // Mocking WebClient to throw an error
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec); // Mock onStatus
        when(responseSpec.bodyToMono(Object.class)).thenReturn(Mono.error(new WebClientResponseException(
                "Error", 500, "Internal Server Error", null, null, null)));

        // Execute
        Object result = supportedCurrenciesFetcher.fetchData();

        // Verify
        assertNotNull(result);
        assertTrue(result instanceof Map);
        assertTrue(((Map) result).isEmpty());
    }
}
