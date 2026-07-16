package dev.luhwani.exchangerateapi.client.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import dev.luhwani.exchangerateapi.client.ExchangeRateProvider;
import dev.luhwani.exchangerateapi.dto.ApiResponse;
import dev.luhwani.exchangerateapi.exception.RateProviderException;

@Component
public class FrankFurterExchangeRateProvider implements ExchangeRateProvider {

    private static final Logger log = LoggerFactory.getLogger(FrankFurterExchangeRateProvider.class);

    record FrankfurterRateResponse(
            String date,
            String base,
            String quote,
            BigDecimal rate) {
    }

    record FrankfurterErrorResponse(
            Integer status,
            String message) {
    }

    private final RestClient restClient;

    private String baseUrl;

    public FrankFurterExchangeRateProvider(
            RestClient restClient,
            @Value("${app.provider.frankfurter.base-url}") String baseUrl) {

        this.restClient = restClient;
        this.baseUrl = baseUrl;
    }

    /**
     * Returns a list of exchange rates
     * 
     * @throws RateProviderException if the provider returns an error
     */
    @Override
    public List<ApiResponse<?>> fetchRate(String currency) {
        String url = baseUrl + "/v2/rates?base=" + currency;
        try {
            List<FrankfurterRateResponse> externalRates = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<FrankfurterRateResponse>>() {
                    });

            if (externalRates == null || externalRates.isEmpty()) {
                throw new RateProviderException("Provider returned an empty response for currency " + currency);
            }
            return externalRates.stream()
                    .map(this::convertToApiResponse)
                    .collect(Collectors.toList());
        } catch (RestClientResponseException e) {
            String errorMessage = extractErrorMessage(e);
            log.warn("Provider returned error status {} for currency {}: {}",
                    e.getStatusCode(), currency, errorMessage, e);
            throw new RateProviderException(errorMessage, e);
        } catch (RestClientException e) {
            log.warn("Could not reach exchange rate provider for currency {}", currency, e);
            throw new RateProviderException("Could not get response for " + currency, e);
        }
    }

    private String extractErrorMessage(RestClientResponseException e) {
        try {
            FrankfurterErrorResponse error = e.getResponseBodyAs(FrankfurterErrorResponse.class);
            if (error != null && error.message() != null && !error.message().isBlank()) {
                return error.message();
            }
        } catch (RestClientException ex) {
            log.debug("Failed to deserialize provider error body", ex);
        }
        return "Unknown error from provider";
    }

    private ApiResponse<FrankfurterRateResponse> convertToApiResponse(FrankfurterRateResponse target) {
        return ApiResponse.success(target);
    }

}
