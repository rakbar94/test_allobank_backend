package com.test.allobank.backend.finance.service;

import com.test.allobank.backend.finance.model.ResourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.reactive.function.client.WebClient;

public class SupportedCurrenciesFetcher implements IDRDataFetcher {

    private final WebClient webClient;

    @Autowired
    public SupportedCurrenciesFetcher(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public ResourceType getResourceType() {
        return ResourceType.SUPPORTED_CURRENCIES;
    }

    @Override
    public Object fetchData() {
        return webClient.get()
                .uri("/currencies")
                .retrieve()
                .bodyToMono(Object.class)
                .block();
    }
}
