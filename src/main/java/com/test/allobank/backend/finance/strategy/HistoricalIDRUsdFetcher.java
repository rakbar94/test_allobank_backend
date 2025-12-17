package com.test.allobank.backend.finance.strategy;

import com.test.allobank.backend.finance.model.ResourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order; // Import Order
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.logging.Logger; // Using java.util.logging for simplicity

@Component
@Order(2) // Set order to 2
public class HistoricalIDRUsdFetcher implements IDRDataFetcher {

    private static final Logger LOGGER = Logger.getLogger(HistoricalIDRUsdFetcher.class.getName());

    private final WebClient webClient;

    @Autowired
    public HistoricalIDRUsdFetcher(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public ResourceType getResourceType() {
        return ResourceType.HISTORICAL_IDR_USD;
    }

    @Override
    public Object fetchData() {
        try {
            Object fetchedData = webClient.get()
                    .uri("/2024-01-01..2024-01-05?from=IDR&to=USD")
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), clientResponse ->
                            Mono.error(new WebClientResponseException(
                                    "Error fetching historical IDR-USD data: " + clientResponse.statusCode(),
                                    clientResponse.statusCode().value(),
                                    clientResponse.statusCode().getReasonPhrase(),
                                    clientResponse.headers().asHttpHeaders(),
                                    null, // body
                                    null  // charset
                            )))
                    .bodyToMono(Object.class)
                    .block();
            return fetchedData != null ? fetchedData : Collections.emptyMap();
        } catch (WebClientResponseException e) {
            LOGGER.severe("WebClient error fetching historical IDR-USD data: " + e.getMessage());
            return Collections.emptyMap(); // Return empty map on error
        } catch (Exception e) {
            LOGGER.severe("Unexpected error fetching historical IDR-USD data: " + e.getMessage());
            return Collections.emptyMap(); // Return empty map on other errors
        }
    }
}
