package dev.luhwani.exchangerateapi.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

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
 * The service just delegates requests to the provider, so these tests focus on making sure
 * it
 * <p>
 * (a) passes the currency through untouched and
 * <p>
 * (b) propagates whatever the provider returns or throws, without swallowing anything.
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
    void getRates_delegatesToProviderWithSameCurrency() {
        String currency = "USD";
        List<ApiResponse<?>> providerResponse = List.of(ApiResponse.success("some-rate"));
        when(exchangeRateProvider.fetchRate(currency)).thenReturn(providerResponse);

        List<ApiResponse<?>> result = exchangeRateService.getRates(currency);

        assertThat(result).isSameAs(providerResponse);
        verify(exchangeRateProvider, times(1)).fetchRate(eq(currency));
    }

    @Test
    void getRates_returnsEmptyListWhenProviderReturnsEmptyList() {
        when(exchangeRateProvider.fetchRate(anyString())).thenReturn(List.of());

        List<ApiResponse<?>> result = exchangeRateService.getRates("EUR");

        assertThat(result).isEmpty();
    }

    @Test
    void getRates_propagatesProviderExceptionUnchanged() {
        when(exchangeRateProvider.fetchRate("GBP"))
                .thenThrow(new RateProviderException("provider is down"));

        try {
            exchangeRateService.getRates("GBP");
        } catch (RateProviderException ex) {
            assertThat(ex.getMessage()).isEqualTo("provider is down");
            return;
        }
        throw new AssertionError("Expected RateProviderException to propagate");
    }

}
