package com.test.allobank.backend.finance.service;

import com.test.allobank.backend.finance.model.ResourceType;
import com.test.allobank.backend.finance.strategy.HistoricalIDRUsdFetcher;
import com.test.allobank.backend.finance.strategy.LatestIDRRatesFetcher;
import com.test.allobank.backend.finance.strategy.SupportedCurrenciesFetcher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock; // Ensure mock is imported

// Import the necessary configuration and service classes
@Import({FinanceDataService.class, FinanceDataInitializer.class,
        LatestIDRRatesFetcher.class, HistoricalIDRUsdFetcher.class, SupportedCurrenciesFetcher.class})
@SpringBootTest(classes = FinanceDataInitializerIntegrationTest.TestConfig.class)
class FinanceDataInitializerIntegrationTest {

    // Define a minimal configuration for the test context
    @org.springframework.context.annotation.Configuration
    static class TestConfig {
        // No beans needed here, as they are imported or mocked
    }

    @Autowired
    private FinanceDataService financeDataService;

    @MockBean
    private WebClient webClient;

    @Test
    void applicationRunner_shouldLoadAllDataOnStartup() {
        // Create separate mocks for each step of the fluent API chain for each fetcher
        WebClient.RequestHeadersUriSpec latestUriSpec = mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec latestHeadersSpec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec latestResponseSpec = mock(WebClient.ResponseSpec.class);

        WebClient.RequestHeadersUriSpec historicalUriSpec = mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec historicalHeadersSpec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec historicalResponseSpec = mock(WebClient.ResponseSpec.class);

        WebClient.RequestHeadersUriSpec currenciesUriSpec = mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec currenciesHeadersSpec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec currenciesResponseSpec = mock(WebClient.ResponseSpec.class);

        // Configure webClient.get() to return these *distinct* mocks in sequence
        // This is the crucial change: each call to webClient.get() gets its own mock object
        when(webClient.get())
                .thenReturn(latestUriSpec)      // First call to webClient.get()
                .thenReturn(historicalUriSpec)  // Second call to webClient.get()
                .thenReturn(currenciesUriSpec); // Third call to webClient.get()

        // Stub the fluent chain for Latest Rates
        when(latestUriSpec.uri(eq("/latest?base=IDR"))).thenReturn(latestHeadersSpec);
        when(latestHeadersSpec.retrieve()).thenReturn(latestResponseSpec);
        when(latestResponseSpec.onStatus(any(), any())).thenReturn(latestResponseSpec);
        when(latestResponseSpec.bodyToMono(any(Class.class))).thenReturn(Mono.just(createLatestRatesResponse()));

        // Stub the fluent chain for Historical Rates
        when(historicalUriSpec.uri(eq("/2024-01-01..2024-01-05?from=IDR&to=USD"))).thenReturn(historicalHeadersSpec);
        when(historicalHeadersSpec.retrieve()).thenReturn(historicalResponseSpec);
        when(historicalResponseSpec.onStatus(any(), any())).thenReturn(historicalResponseSpec);
        when(historicalResponseSpec.bodyToMono(any(Class.class))).thenReturn(Mono.just(createHistoricalRatesResponse()));

        // Stub the fluent chain for Supported Currencies
        when(currenciesUriSpec.uri(eq("/currencies"))).thenReturn(currenciesHeadersSpec);
        when(currenciesHeadersSpec.retrieve()).thenReturn(currenciesResponseSpec);
        when(currenciesResponseSpec.onStatus(any(), any())).thenReturn(currenciesResponseSpec);
        when(currenciesResponseSpec.bodyToMono(any(Class.class))).thenReturn(Mono.just(createCurrenciesResponse()));

        // The ApplicationRunner (FinanceDataInitializer) should have run by now
        // Verify data is present in the FinanceDataService
        assertNotNull(financeDataService.getData(ResourceType.LATEST_IDR_RATES));
        assertNotNull(financeDataService.getData(ResourceType.HISTORICAL_IDR_USD));
        assertNotNull(financeDataService.getData(ResourceType.SUPPORTED_CURRENCIES));

        // Optionally, verify content
        Map<String, Object> latestRates = (Map<String, Object>) financeDataService.getData(ResourceType.LATEST_IDR_RATES);
        assertTrue(latestRates.containsKey("USD_BuySpread_IDR"));

        Map<String, Object> historicalRates = (Map<String, Object>) financeDataService.getData(ResourceType.HISTORICAL_IDR_USD);
        assertEquals("IDR", historicalRates.get("base"));

        Map<String, String> currencies = (Map<String, String>) financeDataService.getData(ResourceType.SUPPORTED_CURRENCIES);
        assertTrue(currencies.containsKey("USD"));
    }

    private Map<String, Object> createLatestRatesResponse() {
        Map<String, Object> ratesResponse = new HashMap<>();
        ratesResponse.put("base", "IDR");
        Map<String, Double> rates = new HashMap<>();
        rates.put("USD", 15000.0);
        ratesResponse.put("rates", rates);
        return ratesResponse;
    }

    private Map<String, Object> createHistoricalRatesResponse() {
        Map<String, Object> historicalResponse = new HashMap<>();
        historicalResponse.put("amount", 1.0);
        historicalResponse.put("base", "IDR");
        historicalResponse.put("start_date", "2024-01-01");
        historicalResponse.put("end_date", "2024-01-05");

        Map<String, Object> rates = new HashMap<>();
        Map<String, Double> day1Rates = new HashMap<>();
        day1Rates.put("USD", 0.000067);
        rates.put("2024-01-01", day1Rates);

        historicalResponse.put("rates", rates);
        return historicalResponse;
    }

    private Map<String, String> createCurrenciesResponse() {
        Map<String, String> currenciesResponse = new HashMap<>();
        currenciesResponse.put("USD", "United States Dollar");
        currenciesResponse.put("IDR", "Indonesian Rupiah");
        return currenciesResponse;
    }
}
