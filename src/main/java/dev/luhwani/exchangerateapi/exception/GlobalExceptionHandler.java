package dev.luhwani.exchangerateapi.exception;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import dev.luhwani.exchangerateapi.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 
 * Class for handling exceptions thrown across our app
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * For handling errors thrown from the exchangeRateProvider implementations
     * 
     */
    @ExceptionHandler(RateProviderException.class)
    public ResponseEntity<ApiResponse<Void>> handleRateProviderException(RateProviderException ex,
            HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(ApiResponse.failure(List.of(Map.of(
                "statusCode", HttpStatus.BAD_GATEWAY.value(),
                "message", ex.getMessage(),
                "path", request.getRequestURI()))));
    }

    /**
     * For handling simple bad requests from the client
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex,
            HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.failure(List.of(Map.of(
                "statusCode", HttpStatus.BAD_REQUEST.value(),
                "message", ex.getMessage(),
                "path", request.getRequestURI()))));
    }
}
