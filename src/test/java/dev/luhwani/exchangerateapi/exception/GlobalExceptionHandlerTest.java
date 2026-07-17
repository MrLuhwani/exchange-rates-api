
package dev.luhwani.exchangerateapi.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import dev.luhwani.exchangerateapi.controller.ExchangeRateController;
import dev.luhwani.exchangerateapi.dto.ApiResponse;
import dev.luhwani.exchangerateapi.dto.ConvertRateRequest;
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

        Map<String, Object> error = (Map<String, Object>) body.errors();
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
        assertThat(body.data()).isNull();
        Map<String, Object> error = (Map<String, Object>) body.errors();
        assertThat(error.get("statusCode")).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(error.get("message")).isEqualTo("Currency code must be 3 characters long");
        assertThat(error.get("path")).isEqualTo("/api/v1/rates");
    }

    @Test
    void handleRateProviderException_bodyHasExactlyOneError() {
        when(request.getRequestURI()).thenReturn("/api/v1/rates");

        ResponseEntity<ApiResponse<Void>> response = handler
                .handleRateProviderException(new RateProviderException("x"), request);

        assertThat(response.getBody().errors()).hasSize(3);
    }

    @Test
void shouldHandleValidationException() throws NoSuchMethodException {

    ConvertRateRequest request = new ConvertRateRequest(BigDecimal.ONE, "NGN", "USD");

    BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(request, "userRequest");

    bindingResult.addError(
            new FieldError(
                    "request",
                    "fromCurrency",
                    "Currency code is to be 3 characters long"));

    MethodParameter parameter = new MethodParameter(
            ExchangeRateController.class.getMethod("convertRate", ConvertRateRequest.class), 0);
    MethodArgumentNotValidException exception = new MethodArgumentNotValidException(parameter, bindingResult);
    GlobalExceptionHandler handler = new GlobalExceptionHandler();
    ResponseEntity<ApiResponse<Void>> response = handler.handleMethodArgumentNotValidException(exception);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals(
            "Currency code is to be 3 characters long",
            response.getBody().errors().get("fromCurrency"));
}
}
