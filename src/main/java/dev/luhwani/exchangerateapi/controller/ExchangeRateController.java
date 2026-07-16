package dev.luhwani.exchangerateapi.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dev.luhwani.exchangerateapi.dto.ApiResponse;
import dev.luhwani.exchangerateapi.dto.ConvertRateRequest;
import dev.luhwani.exchangerateapi.service.ExchangeRateService;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


/**
 * 
 * Controller for handling exchange rate requests
 */
@RestController
@RequestMapping("${app.api.base-url}")
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    public ExchangeRateController(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    /** 
     * 
     * Returns a list of exchange rates when only one currency is provided
     * @param currency
     */
    @GetMapping
    public ResponseEntity<List<ApiResponse<?>>> getRates(@RequestParam(defaultValue = "NGN") String currency) {
        return ResponseEntity.ok(exchangeRateService.getRates(currency, Optional.empty()));
    }


    /**
     * 
     * Returns a list of exchange rates for two currency pairs
     * @param fromCurrency
     * @param toCurrency
     * @return ResponseEntity of ApiResponse
     */
    @GetMapping("/{fromCurrency}/{toCurrency}")
    public ResponseEntity<ApiResponse<?>> getRates(@PathVariable String fromCurrency, @PathVariable String toCurrency) {
        List<ApiResponse<?>> response = exchangeRateService.getRates(fromCurrency, Optional.of(toCurrency));
        return ResponseEntity.ok(response.get(0));
    }

    @PostMapping("/convert")
    public ResponseEntity<ApiResponse<?>> convertRate(@RequestBody @Valid ConvertRateRequest request) {
        List<ApiResponse<?>> response = exchangeRateService.getRates(request.fromCurrency(), Optional.of(request.toCurrency()));
        return ResponseEntity.ok().body(exchangeRateService.calculateRate(response.get(0), request.amount()));
    }
    
}
