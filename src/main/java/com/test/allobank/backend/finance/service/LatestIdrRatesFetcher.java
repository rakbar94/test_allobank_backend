package com.test.allobank.backend.finance.service;

import com.test.allobank.backend.finance.model.ResourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

public class LatestIdrRatesFetcher implements IDRDataFetcher {

    private final WebClient webClient;

    @Autowired
    public LatestIdrRatesFetcher(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public ResourceType getResourceType() {
        return ResourceType.LATEST_IDR_RATES;
    }

    @Override
    public Object fetchData() {
        Map<String, Object> latestRates = webClient.get()
                .uri("/latest?base=IDR")
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (latestRates != null && latestRates.containsKey("rates")) {
            Map<String, Double> rates = (Map<String, Double>) latestRates.get("rates");
            if (rates.containsKey("USD")) {
                double rateUsd = rates.get("USD");
                double spreadFactor = calculateSpreadFactor("rizki"); // Replace with your GitHub username
                double usdBuySpreadIdr = (1 / rateUsd) * (1 + spreadFactor);
                latestRates.put("USD_BuySpread_IDR", usdBuySpreadIdr);
            }
        }

        return latestRates;
    }

    private double calculateSpreadFactor(String githubUsername) {
        int sum = githubUsername.toLowerCase().chars().sum();
        return (sum % 1000) / 100000.0;
    }
}
