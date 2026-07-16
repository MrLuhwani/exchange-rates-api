
package dev.luhwani.exchangerateapi.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import dev.luhwani.exchangerateapi.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Tests {@link GlobalExceptionHandler}
 * 
 */
@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock
    private HttpServletRequest request;

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleRateProviderException_returns502WithMessageAndPath() {
        when(request.getRequestURI()).thenReturn("/api/v1/rates");
        RateProviderException ex = new RateProviderException("provider exploded");

        ResponseEntity<ApiResponse<Void>> response = handler.handleRateProviderException(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        ApiResponse<Void> body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.success()).isFalse();
        assertThat(body.data()).isNull();

        @SuppressWarnings("unchecked")
        Map<String, Object> error = (Map<String, Object>) body.errors().get(0);
        assertThat(error.get("statusCode")).isEqualTo(HttpStatus.BAD_GATEWAY.value());
        assertThat(error.get("message")).isEqualTo("provider exploded");
        assertThat(error.get("path")).isEqualTo("/api/v1/rates");
    }

    @Test
    void handleIllegalArgumentException_returns400WithMessageAndPath() {
        when(request.getRequestURI()).thenReturn("/api/v1/rates");
        IllegalArgumentException ex = new IllegalArgumentException("Currency code must be 3 characters long");

        ResponseEntity<ApiResponse<Void>> response = handler.handleIllegalArgumentException(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        ApiResponse<Void> body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.success()).isFalse();

        @SuppressWarnings("unchecked")
        Map<String, Object> error = (Map<String, Object>) body.errors().get(0);
        assertThat(error.get("statusCode")).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(error.get("message")).isEqualTo("Currency code must be 3 characters long");
        assertThat(error.get("path")).isEqualTo("/api/v1/rates");
    }

    @Test
    void handleRateProviderException_bodyHasExactlyOneError() {
        when(request.getRequestURI()).thenReturn("/api/v1/rates");

        ResponseEntity<ApiResponse<Void>> response = handler
                .handleRateProviderException(new RateProviderException("x"), request);

        assertThat(response.getBody().errors()).hasSize(1);
    }

    @Test
    void handleUnexpectedException_returns500WithGenericMessageAndPath() {
        when(request.getRequestURI()).thenReturn("/api/v1/rates");

        ResponseEntity<ApiResponse<Void>> response = handler
                .handleUnexpectedException(new RuntimeException("boom"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        ApiResponse<Void> body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.success()).isFalse();

        @SuppressWarnings("unchecked")
        Map<String, Object> error = (Map<String, Object>) body.errors().get(0);
        assertThat(error.get("statusCode")).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(error.get("message")).isEqualTo("An unexpected error occurred");
        assertThat(error.get("path")).isEqualTo("/api/v1/rates");
    }

    @Test
    void handleException_withNullMessage_fallsBackToReasonPhrase() {
        when(request.getRequestURI()).thenReturn("/api/v1/rates");

        ResponseEntity<ApiResponse<Void>> response = handler
                .handleIllegalArgumentException(new IllegalArgumentException(), request);

        @SuppressWarnings("unchecked")
        Map<String, Object> error = (Map<String, Object>) response.getBody().errors().get(0);
        assertThat(error.get("message")).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
    }
}

