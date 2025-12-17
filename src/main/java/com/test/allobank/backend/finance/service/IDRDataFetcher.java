package com.test.allobank.backend.finance.service;

import com.test.allobank.backend.finance.model.ResourceType;

public interface IDRDataFetcher {
    ResourceType getResourceType();
    Object fetchData();
}
