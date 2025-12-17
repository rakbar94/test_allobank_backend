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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class LatestIDRRatesFetcherTest {

    @Mock
    private WebClient webClient;
    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;
    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;
    @Mock
    private WebClient.ResponseSpec responseSpec;

    private LatestIDRRatesFetcher latestIDRRatesFetcher;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        latestIDRRatesFetcher = new LatestIDRRatesFetcher(webClient);
    }

    @Test
    void getResourceType_shouldReturnLatestIdrRates() {
        assertEquals(ResourceType.LATEST_IDR_RATES, latestIDRRatesFetcher.getResourceType());
    }

    @Test
    void fetchData_shouldReturnRatesWithSpread() {
        // Mocking WebClient response
        Map<String, Object> ratesResponse = new HashMap<>();
        ratesResponse.put("base", "IDR");
        Map<String, Double> rates = new HashMap<>();
        rates.put("USD", 15000.0);
        rates.put("EUR", 16000.0);
        ratesResponse.put("rates", rates);

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec); // Mock onStatus
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.just(ratesResponse));

        // Execute
        Map<String, Object> result = (Map<String, Object>) latestIDRRatesFetcher.fetchData();

        // Verify
        assertNotNull(result);
        assertTrue(result.containsKey("USD_BuySpread_IDR"));
        Map<String, Double> returnedRates = (Map<String, Double>) result.get("rates");
        assertEquals(15000.0, returnedRates.get("USD"));

        // Calculate expected spread manually for verification
        String githubUsername = "rizki";
        int sum = githubUsername.toLowerCase().chars().sum();
        double spreadFactor = (sum % 1000) / 100000.0;
        double expectedUsdBuySpreadIdr = (1 / 15000.0) * (1 + spreadFactor);
        assertEquals(expectedUsdBuySpreadIdr, (Double) result.get("USD_BuySpread_IDR"), 0.0000001);
    }

    @Test
    void fetchData_shouldHandleApiErrorGracefully() {
        // Mocking WebClient to throw an error
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec); // Mock onStatus
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.error(new WebClientResponseException(
                "Error", 500, "Internal Server Error", null, null, null)));

        // Execute
        Object result = latestIDRRatesFetcher.fetchData();

        // Verify
        assertNotNull(result);
        assertTrue(result instanceof Map);
        assertTrue(((Map) result).isEmpty());
    }

    @Test
    void fetchData_shouldHandleEmptyRatesGracefully() {
        // Mocking WebClient response with empty rates
        Map<String, Object> ratesResponse = new HashMap<>();
        ratesResponse.put("base", "IDR");
        ratesResponse.put("rates", Collections.emptyMap());

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec); // Mock onStatus
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.just(ratesResponse));

        // Execute
        Map<String, Object> result = (Map<String, Object>) latestIDRRatesFetcher.fetchData();

        // Verify
        assertNotNull(result);
        assertFalse(result.containsKey("USD_BuySpread_IDR"));
        assertTrue(((Map) result.get("rates")).isEmpty());
    }

    @Test
    void fetchData_shouldHandleMissingUsdRateGracefully() {
        // Mocking WebClient response with missing USD rate
        Map<String, Object> ratesResponse = new HashMap<>();
        ratesResponse.put("base", "IDR");
        Map<String, Double> rates = new HashMap<>();
        rates.put("EUR", 16000.0);
        ratesResponse.put("rates", rates);

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec); // Mock onStatus
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.just(ratesResponse));

        // Execute
        Map<String, Object> result = (Map<String, Object>) latestIDRRatesFetcher.fetchData();

        // Verify
        assertNotNull(result);
        assertFalse(result.containsKey("USD_BuySpread_IDR"));
        assertTrue(((Map) result.get("rates")).containsKey("EUR"));
        assertFalse(((Map) result.get("rates")).containsKey("USD"));
    }
}
