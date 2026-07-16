package dev.luhwani.exchangerateapi.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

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

    private static final Pattern CURRENCY_CODE_PATTERN = Pattern.compile("^[A-Za-z]{3}$");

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

    public ApiResponse<?> calculateRate(ApiResponse<?> response, BigDecimal amount) {
    Map<String, Object> data = new HashMap<>((Map<String, Object>) response.data());
    BigDecimal rate = (BigDecimal) data.get("rate");
    BigDecimal convertedAmount = rate.multiply(amount);
    data.put("amount", amount);
    data.put("convertedAmount", convertedAmount);
    return ApiResponse.of(data);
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
        if (!CURRENCY_CODE_PATTERN.matcher(currency).matches()) {
            throw new IllegalArgumentException("Currency code must contain only letters");
        }
    }
    
}
