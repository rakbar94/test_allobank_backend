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
@Order(3) // Set order to 3
public class SupportedCurrenciesFetcher implements IDRDataFetcher {

    private static final Logger LOGGER = Logger.getLogger(SupportedCurrenciesFetcher.class.getName());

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
        try {
            Object fetchedData = webClient.get()
                    .uri("/currencies")
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), clientResponse ->
                            Mono.error(new WebClientResponseException(
                                    "Error fetching supported currencies: " + clientResponse.statusCode(),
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
            LOGGER.severe("WebClient error fetching supported currencies: " + e.getMessage());
            return Collections.emptyMap(); // Return empty map on error
        } catch (Exception e) {
            LOGGER.severe("Unexpected error fetching supported currencies: " + e.getMessage());
            return Collections.emptyMap(); // Return empty map on other errors
        }
    }
}
