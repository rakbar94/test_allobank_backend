package com.test.allobank.backend.finance.service;

import com.test.allobank.backend.finance.model.ResourceType;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FinanceDataService {

    private final Map<ResourceType, Object> dataStore = new ConcurrentHashMap<>();

    public void storeData(ResourceType resourceType, Object data) {
        dataStore.put(resourceType, data);
    }

    public Object getData(ResourceType resourceType) {
        return dataStore.get(resourceType);
    }

    public Map<ResourceType, Object> getAllData() {
        return Collections.unmodifiableMap(dataStore);
    }
}
