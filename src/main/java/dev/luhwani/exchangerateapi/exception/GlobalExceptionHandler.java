package dev.luhwani.exchangerateapi.exception;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * For handling errors thrown from the exchangeRateProvider implementations
     * 
     */
    @ExceptionHandler(RateProviderException.class)
    public ResponseEntity<ApiResponse<Void>> handleRateProviderException(RateProviderException ex,
            HttpServletRequest request) {
        log.warn("Upstream provider failure on {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return buildResponse(HttpStatus.BAD_GATEWAY, ex.getMessage(), request);
    }

    /**
     * For handling simple bad requests from the client
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex,
            HttpServletRequest request) {
        log.debug("Bad request on {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    /**
     * Fallback for any otherwise-unhandled exception. Without this, unexpected
     * errors bypass the {@link ApiResponse} envelope and their stack traces are
     * never logged - effectively swallowing them.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(Exception ex,
            HttpServletRequest request) {
        log.error("Unexpected error on {}", request.getRequestURI(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", request);
    }

    private ResponseEntity<ApiResponse<Void>> buildResponse(HttpStatus status, String message,
            HttpServletRequest request) {
        return ResponseEntity.status(status).body(ApiResponse.failure(List.of(Map.of(
                "statusCode", status.value(),
                "message", (message != null) ? message : status.getReasonPhrase(),
                "path", request.getRequestURI()))));
    }
}
