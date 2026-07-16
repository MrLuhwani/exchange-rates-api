package dev.luhwani.exchangerateapi.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import dev.luhwani.exchangerateapi.client.ExchangeRateProvider;
import dev.luhwani.exchangerateapi.dto.ApiResponse;

/**
 * 
 * Service class for handling exchange rate operations.
 * Makes use of the ExchangeRateProvider interface to fetch exchange rates.
 * @see ExchangeRateProvider
 */
@Service
public class ExchangeRateService {

    private final ExchangeRateProvider exchangeRateProvider;

    public ExchangeRateService(ExchangeRateProvider exchangeRateProvider) {
        this.exchangeRateProvider = exchangeRateProvider;
    }

    /**
     * 
     * @param currencyA the currency you want to convert from
     * @param currencyB the currency you want to convert to. An empty optional should be provided if a particular
     * currency pair is not needed
     * @return List of {@code ApiResponse}
     */
    public List<ApiResponse<?>> getRates(String currencyA, Optional<String> currencyB) {
        validateCurrency(currencyA);
        if (currencyB.isPresent()) {
            validateCurrency(currencyB.get());
            return exchangeRateProvider.fetchRate(currencyA.toUpperCase(), currencyB.get().toUpperCase());
        }
        return exchangeRateProvider.fetchRate(currencyA.toUpperCase(), "");
    }


    /**
     * Helper method to validate currency length.
     * @param currency
     * @throws IllegalArgumentException if the currency length is invalid
     */
    private void validateCurrency(String currency) {
        if (currency.length() != 3) {
            throw new IllegalArgumentException("Currency code must be 3 characters long");
        }
    }
    
}
