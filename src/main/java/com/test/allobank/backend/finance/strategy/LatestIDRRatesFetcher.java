package com.test.allobank.backend.finance.strategy;

import com.test.allobank.backend.finance.model.ResourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order; // Import Order
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger; // Using java.util.logging for simplicity

@Component
@Order(1) // Set order to 1
public class LatestIDRRatesFetcher implements IDRDataFetcher {

    private static final Logger LOGGER = Logger.getLogger(LatestIDRRatesFetcher.class.getName());

    private final WebClient webClient;

    @Autowired
    public LatestIDRRatesFetcher(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public ResourceType getResourceType() {
        return ResourceType.LATEST_IDR_RATES;
    }

    @Override
    public Object fetchData() {
        Map<String, Object> latestRates = Collections.emptyMap(); // Initialize to empty map
        try {
            Map<String, Object> fetchedRates = webClient.get()
                    .uri("/latest?base=IDR")
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), clientResponse ->
                            Mono.error(new WebClientResponseException(
                                    "Error fetching latest IDR rates: " + clientResponse.statusCode(),
                                    clientResponse.statusCode().value(),
                                    clientResponse.statusCode().getReasonPhrase(),
                                    clientResponse.headers().asHttpHeaders(),
                                    null, // body
                                    null  // charset
                            )))
                    .bodyToMono(Map.class)
                    .block();

            // Ensure fetchedRates is not null before processing
            if (fetchedRates != null) {
                latestRates = new HashMap<>(fetchedRates); // Create a mutable copy
                if (latestRates.containsKey("rates")) {
                    Map<String, Double> rates = (Map<String, Double>) latestRates.get("rates");
                    if (rates != null && rates.containsKey("USD")) {
                        double rateUsd = rates.get("USD");
                        double spreadFactor = calculateSpreadFactor("rizki"); // Replace with your GitHub username
                        double usdBuySpreadIdr = (1 / rateUsd) * (1 + spreadFactor);
                        latestRates.put("USD_BuySpread_IDR", usdBuySpreadIdr);
                    }
                }
            } else {
                LOGGER.warning("Fetched rates were null for /latest?base=IDR");
            }

        } catch (WebClientResponseException e) {
            LOGGER.severe("WebClient error fetching latest IDR rates: " + e.getMessage());
            return Collections.emptyMap(); // Return empty map on error
        } catch (Exception e) {
            LOGGER.severe("Unexpected error fetching latest IDR rates: " + e.getMessage());
            return Collections.emptyMap(); // Return empty map on other errors
        }

        return latestRates;
    }

    private double calculateSpreadFactor(String githubUsername) {
        int sum = githubUsername.toLowerCase().chars().sum();
        return (sum % 1000) / 100000.0;
    }
}
