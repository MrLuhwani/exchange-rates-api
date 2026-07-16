package dev.luhwani.exchangerateapi.client;

import java.util.List;

import dev.luhwani.exchangerateapi.dto.ApiResponse;
import dev.luhwani.exchangerateapi.exception.RateProviderException;

public interface ExchangeRateProvider {
    
    /**
     * Returns a list of exchange rates
     * @param currencyA currency to convert from
     * @param currencyB currency to convert to. Caller is to provide an empty list
     * if no particular currency pair is to be targeted
     * @throws RateProviderException if the provider returns an error
     * @return List of ApiResponse
     */
    List<ApiResponse<?>> fetchRate(String currencyA, String currencyB) throws RateProviderException;
}
