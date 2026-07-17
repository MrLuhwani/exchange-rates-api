package dev.luhwani.exchangerateapi.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import dev.luhwani.exchangerateapi.dto.ApiResponse;
import dev.luhwani.exchangerateapi.service.ExchangeRateService;

/**
 * Test for {@link ExchangeRateController}.
 */
@WebMvcTest(ExchangeRateController.class)
@TestPropertySource(properties = "app.api.base-url=/api/v1/rates")
class ExchangeRateControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private ExchangeRateService exchangeRateService;

        @Test
        void getRates_shouldReturnOkResponse() throws Exception {

                ApiResponse<String> response = ApiResponse.of("rate");

                when(exchangeRateService.getRates("USD", Optional.of("EUR")))
                                .thenReturn(List.of(response));

                mockMvc.perform(get("/api/v1/rates/USD/EUR"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        void getRates_withNoCurrencyParam_defaultsToNGN() throws Exception {
                when(exchangeRateService.getRates("NGN", Optional.empty()))
                                .thenReturn(List.of(ApiResponse.of("ngn-rate")));

                mockMvc.perform(get("/api/v1/rates"))
                                .andExpect(status().isOk());

                verify(exchangeRateService).getRates("NGN", Optional.empty());
        }

        @Test
        void getRates_responseContentTypeIsJson() throws Exception {
                when(exchangeRateService.getRates("USD", Optional.of("NGN")))
                                .thenReturn(List.of(ApiResponse.of("x")));
                mockMvc.perform(get("/api/v1/rates").param("currency", "USD"))
                                .andExpect(status().isOk())
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                                                .content().contentTypeCompatibleWith("application/json"));
        }

        @Test
        void convertRate_shouldReturnOkResponse() throws Exception {
                ApiResponse<String> response = ApiResponse.of("dummy");
                when(exchangeRateService.getRates("USD", Optional.of("EUR"))).thenReturn(List.of(response));
                when(exchangeRateService.calculateRate(response, BigDecimal.ONE)).thenReturn(ApiResponse.of(null));

                mockMvc.perform(post("/api/v1/rates/convert")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"fromCurrency\": \"USD\", \"toCurrency\": \"EUR\", \"amount\": 1}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.success").value(true));
                verify(exchangeRateService).getRates("USD", Optional.of("EUR"));
                verify(exchangeRateService).calculateRate(response, BigDecimal.ONE);
        }

        @Test
        void convertRate_invalidRequestBody_shouldReturnBadRequest() throws Exception {
                mockMvc.perform(post("/api/v1/rates/convert")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                                .andExpect(status().isBadRequest());
        }

}
