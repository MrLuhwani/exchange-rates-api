package dev.luhwani.exchangerateapi.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.luhwani.exchangerateapi.dto.ApiResponse;

/**
 * 
 * Returns a list of request formats for the client and uris
 */
@RestController
public class HomeController {

    @Value("${app.api.base-url}")
    private String API_BASE_URL;

    @GetMapping("/")
    public ResponseEntity<ApiResponse<?>> apiLinks() {
        List<Object> uris = List.of(
                Map.of("rel", "rates",
                        "href", API_BASE_URL,
                        "action", "GET",
                        "params", "currency (optional, default: NGN)"),
                Map.of("rel", "pairedRates",
                        "href", API_BASE_URL + "/{from}/{to}",
                        "action", "GET"),
                Map.of("rel", "convert",
                        "href", API_BASE_URL + "/convert",
                        "action", "POST",
                        "type", "application/json",
                        "params", "fromCurrency, toCurrency, amount"));

        Map<String, Object> links = Map.of("apiLinks", uris);
        ApiResponse<?> response = ApiResponse.of(links);

        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(response);
    }
}
