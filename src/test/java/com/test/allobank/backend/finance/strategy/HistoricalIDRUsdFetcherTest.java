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

class HistoricalIDRUsdFetcherTest {

    @Mock
    private WebClient webClient;
    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;
    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;
    @Mock
    private WebClient.ResponseSpec responseSpec;

    private HistoricalIDRUsdFetcher historicalIDRUsdFetcher;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        historicalIDRUsdFetcher = new HistoricalIDRUsdFetcher(webClient);
    }

    @Test
    void getResourceType_shouldReturnHistoricalIdrUsd() {
        assertEquals(ResourceType.HISTORICAL_IDR_USD, historicalIDRUsdFetcher.getResourceType());
    }

    @Test
    void fetchData_shouldReturnHistoricalData() {
        // Mocking WebClient response
        Map<String, Object> historicalResponse = new HashMap<>();
        historicalResponse.put("amount", 1.0);
        historicalResponse.put("base", "IDR");
        historicalResponse.put("start_date", "2024-01-01");
        historicalResponse.put("end_date", "2024-01-05");

        Map<String, Object> ratesMap = new HashMap<>();
        Map<String, Double> rateEntry1 = new HashMap<>();
        rateEntry1.put("USD", 0.000067);
        ratesMap.put("2024-01-01", rateEntry1);

        Map<String, Double> rateEntry2 = new HashMap<>();
        rateEntry2.put("USD", 0.000068);
        ratesMap.put("2024-01-02", rateEntry2);

        historicalResponse.put("rates", ratesMap);

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec); // Mock onStatus
        when(responseSpec.bodyToMono(Object.class)).thenReturn(Mono.just(historicalResponse));

        // Execute
        Object result = historicalIDRUsdFetcher.fetchData();

        // Verify
        assertNotNull(result);
        assertTrue(result instanceof Map);
        Map<String, Object> resultMap = (Map<String, Object>) result;
        assertEquals("IDR", resultMap.get("base"));
        assertTrue(resultMap.containsKey("rates"));
    }

    @Test
    void fetchData_shouldHandleApiErrorGracefully() {
        // Mocking WebClient to throw an error
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec); // Mock onStatus
        when(responseSpec.bodyToMono(Object.class)).thenReturn(Mono.error(new WebClientResponseException(
                "Error", 404, "Not Found", null, null, null)));

        // Execute
        Object result = historicalIDRUsdFetcher.fetchData();

        // Verify
        assertNotNull(result);
        assertTrue(result instanceof Map);
        assertTrue(((Map) result).isEmpty());
    }
}
