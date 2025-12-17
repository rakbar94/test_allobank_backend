package com.test.allobank.backend.finance.util;

import org.springframework.stereotype.Component;

@Component
public class SpreadFactorCalculator {


    private static final String GITHUB_USERNAME = "rakbar94";

    public double spreadFactor() {
        int sum = 0;
        char[] chars = GITHUB_USERNAME.toLowerCase().toCharArray();
        for (char c : chars) {
            sum += c;
        }
        return (sum % 1000) / 100000.0;
    }
}
