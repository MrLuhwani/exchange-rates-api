package dev.luhwani.exchangerateapi.service;

import java.util.List;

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

    public List<ApiResponse<?>> getRates(String currency) {
        return exchangeRateProvider.fetchRate(currency);
    }
    
}
