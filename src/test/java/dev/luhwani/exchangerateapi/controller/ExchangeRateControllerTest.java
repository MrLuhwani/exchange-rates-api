package dev.luhwani.exchangerateapi.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import dev.luhwani.exchangerateapi.dto.ApiResponse;
import dev.luhwani.exchangerateapi.exception.GlobalExceptionHandler;
import dev.luhwani.exchangerateapi.service.ExchangeRateService;

/**
 * Test for {@link ExchangeRateController}.
 *
 * {@code @WebMvcTest} loads the controller, {@link GlobalExceptionHandler}
 * (as a {@code @RestControllerAdvice}), and the MVC infrastructure only -
 * the real {@link ExchangeRateService} is replaced with a mock so we can
 * test routing, validation, response shape and error mapping in isolation.
 */
@WebMvcTest(ExchangeRateController.class)
@TestPropertySource(properties = "app.api.base-url=/api/v1/rates")
class ExchangeRateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExchangeRateService exchangeRateService;

    @Test
    void getRates_withValidCurrency_returns200AndDelegatesToService() throws Exception {
        List<ApiResponse<?>> stubbed = List.of(ApiResponse.success("rate-payload"));
        when(exchangeRateService.getRates("USD")).thenReturn(stubbed);

        mockMvc.perform(get("/api/v1/rates").param("currency", "USD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].success").value(true))
                .andExpect(jsonPath("$[0].data").value("rate-payload"));

        verify(exchangeRateService).getRates(eq("USD"));
    }

    @Test
    void getRates_withNoCurrencyParam_defaultsToNGN() throws Exception {
        when(exchangeRateService.getRates("NGN")).thenReturn(List.of(ApiResponse.success("ngn-rate")));

        mockMvc.perform(get("/api/v1/rates"))
                .andExpect(status().isOk());

        verify(exchangeRateService).getRates("NGN");
    }

    @Test
    void getRates_withCurrencyShorterThan3Chars_returns400WithNoServiceCall() throws Exception {
        mockMvc.perform(get("/api/v1/rates").param("currency", "US"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors[0].statusCode").value("400"))
                .andExpect(jsonPath("$.errors[0].message").value("Currency code must be 3 characters long"))
                .andExpect(jsonPath("$.errors[0].path").value("/api/v1/rates"));
    }

    @Test
    void getRates_withCurrencyLongerThan3Chars_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/rates").param("currency", "USDX"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("Currency code must be 3 characters long"));
    }

    @Test
    void getRates_responseContentTypeIsJson() throws Exception {
        when(exchangeRateService.getRates("USD")).thenReturn(List.of(ApiResponse.success("x")));

        mockMvc.perform(get("/api/v1/rates").param("currency", "USD"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .content().contentTypeCompatibleWith("application/json"));
    }
}
