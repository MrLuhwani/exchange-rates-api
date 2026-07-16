package dev.luhwani.exchangerateapi.client.impl;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import dev.luhwani.exchangerateapi.client.ExchangeRateProvider;
import dev.luhwani.exchangerateapi.dto.ApiResponse;
import dev.luhwani.exchangerateapi.exception.RateProviderException;

@Component
public class FrankFurterExchangeRateProvider implements ExchangeRateProvider {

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
        URI url = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/v2/rates")
                .queryParam("base", currency)
                .build()
                .encode()
                .toUri();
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
            FrankfurterErrorResponse error = e.getResponseBodyAs(FrankfurterErrorResponse.class);
            String errorMessage = (error != null) ? error.message() : "Unknown error from provider";
            throw new RateProviderException(errorMessage);
        } catch (RestClientException e) {
            throw new RateProviderException("Could not get response for " + currency);
        }
    }

    private ApiResponse<FrankfurterRateResponse> convertToApiResponse(FrankfurterRateResponse target) {
        return ApiResponse.success(target);
    }

}
