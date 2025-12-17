package com.test.allobank.backend.finance.service;

import com.test.allobank.backend.finance.strategy.IDRDataFetcher;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FinanceDataInitializer implements ApplicationRunner {

    private final List<IDRDataFetcher> dataFetchers;
    private final FinanceDataService financeDataService;

    public FinanceDataInitializer(List<IDRDataFetcher> dataFetchers, FinanceDataService financeDataService) {
        this.dataFetchers = dataFetchers;
        this.financeDataService = financeDataService;
    }

    @Override
    public void run(ApplicationArguments args) {
        dataFetchers.forEach(fetcher -> {
            try {
                Object data = fetcher.fetchData();
                financeDataService.storeData(fetcher.getResourceType(), data);
            } catch (Exception e) {
                // In a real application, you would handle this more gracefully
                // (e.g., log the error, retry, or prevent the application from starting)
                e.printStackTrace();
            }
        });
    }
}
