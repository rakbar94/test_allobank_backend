package com.test.allobank.backend.finance.service;

import com.test.allobank.backend.finance.model.ResourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.reactive.function.client.WebClient;

public class HistoricalIdrUsdFetcher implements IDRDataFetcher {

    private final WebClient webClient;

    @Autowired
    public HistoricalIdrUsdFetcher(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public ResourceType getResourceType() {
        return ResourceType.HISTORICAL_IDR_USD;
    }

    @Override
    public Object fetchData() {
        return webClient.get()
                .uri("/2024-01-01..2024-01-05?from=IDR&to=USD")
                .retrieve()
                .bodyToMono(Object.class)
                .block();
    }
}
