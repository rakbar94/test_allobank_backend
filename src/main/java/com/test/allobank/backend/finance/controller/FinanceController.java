package com.test.allobank.backend.finance.controller;

import com.test.allobank.backend.finance.model.ResourceType;
import com.test.allobank.backend.finance.service.FinanceDataService;
import com.test.allobank.backend.finance.strategy.IDRDataFetcher;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    private final FinanceDataService financeDataService;
    private final Map<ResourceType, IDRDataFetcher> dataFetcherMap;

    public FinanceController(FinanceDataService financeDataService, Map<ResourceType, IDRDataFetcher> dataFetcherMap) {
        this.financeDataService = financeDataService;
        this.dataFetcherMap = dataFetcherMap;
    }

    @GetMapping("/data/{resourceType}")
    public Object getFinanceData(@PathVariable String resourceType) {
        ResourceType type = ResourceType.fromValue(resourceType);
        return financeDataService.getData(type);
    }
}
