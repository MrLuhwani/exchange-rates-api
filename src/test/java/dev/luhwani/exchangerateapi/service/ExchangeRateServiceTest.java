package dev.luhwani.exchangerateapi.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.luhwani.exchangerateapi.client.ExchangeRateProvider;
import dev.luhwani.exchangerateapi.dto.ApiResponse;
import dev.luhwani.exchangerateapi.exception.RateProviderException;

/**
 * Pure unit tests for {@link ExchangeRateService}.
 *
 * The exchangeRateService just delegates requests to the exchangeRateProvider,
 * so these tests focus on making sure
 * it
 * <p>
 * (a) passes the currency through untouched and
 * <p>
 * (b) propagates whatever the exchangeRateProvider returns or throws, without
 * swallowing anything.
 * 
 */
@ExtendWith(MockitoExtension.class)
class ExchangeRateServiceTest {

    @Mock
    private ExchangeRateProvider exchangeRateProvider;

    private ExchangeRateService exchangeRateService;

    @BeforeEach
    void setUp() {
        exchangeRateService = new ExchangeRateService(exchangeRateProvider);
    }

    @Test
    void getRates_returnsAllRatesWhenTargetCurrencyMissing() {
        ApiResponse<String> response = ApiResponse.of("dummy");
        when(exchangeRateProvider.fetchRate("USD", "")).thenReturn(List.of(response));
        exchangeRateService.getRates("usd", Optional.empty());
        verify(exchangeRateProvider).fetchRate("USD", "");
    }

    @Test
    void getRates_shouldReturnRateForCurrencyPair() {
        ApiResponse<String> response = ApiResponse.of("dummy");
        when(exchangeRateProvider.fetchRate("USD", "EUR")).thenReturn(List.of(response));
        List<ApiResponse<?>> result = exchangeRateService.getRates("usd", Optional.of("eur"));
        assertThat(result).containsExactly(response);
        verify(exchangeRateProvider).fetchRate("USD", "EUR");
    }

    @Test
    void getRates_propagatesProviderExceptionUnchanged() {
        when(exchangeRateProvider.fetchRate("GBP", "AED"))
                .thenThrow(new RateProviderException("exchangeRateProvider is down"));

        try {
            exchangeRateService.getRates("GBP", Optional.of("aed"));
        } catch (RateProviderException ex) {
            assertThat(ex.getMessage()).isEqualTo("exchangeRateProvider is down");
            return;
        }
        throw new AssertionError("Expected RateProviderException to propagate");
    }

    @Test
    void getRates_shouldRejectInvalidTargetCurrency() {
        assertThatThrownBy(() -> exchangeRateService.getRates("USD", Optional.of("EU")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getRates_shouldRejectInvalidBaseCurrency() {
        assertThatThrownBy(() -> exchangeRateService.getRates("USDA", Optional.empty()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("3 characters");
    }

    @Test
    void calculateRate_shouldReturnCorrectApiResponse() {
        Map<String, Object> data = Map.of(
            "rate", new BigDecimal("0.91"), 
            "base", "EUR", 
            "quote",  "USD", 
            "date", "2021-01-01");
        ApiResponse<Map<String, Object>> response = ApiResponse.of(data);
        BigDecimal amount = new BigDecimal("10");

        ApiResponse<?> result = exchangeRateService.calculateRate(response, amount);

        assertThat(result).isInstanceOf(response.getClass());
        assertThat(result.data()).isNotNull();
    }
}
