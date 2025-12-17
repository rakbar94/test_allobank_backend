package com.test.allobank.backend.finance.config;

import com.test.allobank.backend.finance.model.ResourceType;
import com.test.allobank.backend.finance.strategy.IDRDataFetcher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Configuration
public class FinanceDataConfig {

    @Bean
    public Map<ResourceType, IDRDataFetcher> dataFetcherMap(List<IDRDataFetcher> dataFetchers) {
        return dataFetchers.stream()
                .collect(Collectors.toMap(IDRDataFetcher::getResourceType, Function.identity()));
    }
}
