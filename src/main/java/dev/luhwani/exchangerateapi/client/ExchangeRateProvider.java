package dev.luhwani.exchangerateapi.client;

import java.util.List;

import dev.luhwani.exchangerateapi.dto.ApiResponse;

public interface ExchangeRateProvider {
    
    List<ApiResponse<?>> fetchRate(String currency);
    
}
