package dev.luhwani.exchangerateapi.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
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
        return buildErrorResponse(HttpStatus.BAD_GATEWAY, ex.getMessage(), request);
    }

    /**
     * For handling simple bad requests from the client
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex,
            HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        
        Map<String, Object> response = new HashMap<>();
        response.put("statusCode", HttpStatus.BAD_REQUEST.value());
        response.put("customMessage", "Validation failed for one or more fields");
        ex.getBindingResult().getFieldErrors().forEach(err-> response.put(err.getField(), err.getDefaultMessage()));
        return ResponseEntity.badRequest().body(ApiResponse.failure(response));
    }

    /**
     * Builds a uniform error response for the given status, message and request
     * path.
     */
    private ResponseEntity<ApiResponse<Void>> buildErrorResponse(HttpStatus status, String message,
            HttpServletRequest request) {
        return ResponseEntity.status(status)
                .body(ApiResponse.failure(status.value(), message, request.getRequestURI()));
    }
}
