package com.test.allobank.backend.finance.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FinanceDataStore {

    private final Map<String, List<Map<String, Object>>> store =
            new ConcurrentHashMap<String, List<Map<String, Object>>>();

    public void put(String key, List<Map<String, Object>> value) {
        store.put(key, value);
    }

    public List<Map<String, Object>> get(String key) {
        List<Map<String, Object>> result = store.get(key);
        return result == null ? Collections.<Map<String, Object>>emptyList() : result;
    }
}
