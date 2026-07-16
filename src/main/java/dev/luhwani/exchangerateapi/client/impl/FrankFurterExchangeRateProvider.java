package dev.luhwani.exchangerateapi.client.impl;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;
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

    /**
     * shape of api responses from FrankFurter
     * @param date
     * @param base
     * @param quote
     * @param rate
     */
    record FrankfurterRateResponse(
            String date,
            String base,
            String quote,
            BigDecimal rate) {
    }

    /**
     * 
     * shape of api responses from FrankFurter if an error occurs
     * @param status
     * @param message
     */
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

    @Override
    public List<ApiResponse<?>> fetchRate(String currencyA, String currencyB) {
        try {
            URI url;
            List<FrankfurterRateResponse> externalRates;
            if (currencyB.isEmpty()) {
                url = UriComponentsBuilder.fromUriString(baseUrl)
                        .path("/v2/rates")
                        .queryParam("base", currencyA)
                        .build()
                        .encode()
                        .toUri();
                externalRates = restClient.get()
                        .uri(url)
                        .retrieve()
                        .body(new ParameterizedTypeReference<List<FrankfurterRateResponse>>() {
                        });
            } else {
                url = UriComponentsBuilder.fromUriString(baseUrl)
                        .path("/v2/rate/{from}/{to}")
                        .encode()
                        .buildAndExpand(currencyA, currencyB)
                        .toUri();
                FrankfurterRateResponse externalRate = restClient.get()
                        .uri(url)
                        .retrieve()
                        .body(FrankfurterRateResponse.class);
                externalRates = List.of(externalRate);
            }
            if (externalRates == null || externalRates.isEmpty()) {
                throw new RateProviderException(
                        "Provider returned an empty response for /" + currencyA + "/" + currencyB);
            }
            return externalRates.stream()
                    .map(this::convertToApiResponse)
                    .collect(Collectors.toList());
        } catch (RestClientResponseException e) {
            FrankfurterErrorResponse error = e.getResponseBodyAs(FrankfurterErrorResponse.class);
            String errorMessage = (error != null) ? error.message() : "Unknown error from provider";
            throw new RateProviderException(errorMessage);
        } catch (RestClientException e) {
            System.out.println(e.getMessage());
            throw new RateProviderException("Could not get response for /" + currencyA + "/" + currencyB);
        }
    }

    /**
     * Helper method to convert FrankFurtherResponses to our own api response
     * @param target 
     * @return ApiResponse
     */
    private ApiResponse<Map<String, Object>> convertToApiResponse(FrankfurterRateResponse target) {
        Map<String, Object> data = Map.of(
            "date", target.date(),
            "base", target.base(),
            "quote", target.quote(),
            "rate", target.rate());
        return ApiResponse.of(data);
    }

}
