package dev.luhwani.exchangerateapi.client.impl;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.github.tomakehurst.wiremock.WireMockServer;

import dev.luhwani.exchangerateapi.dto.ApiResponse;
import dev.luhwani.exchangerateapi.exception.RateProviderException;

/**
 * Tests for {@link FrankFurterExchangeRateProvider}.
 */
class FrankFurterExchangeRateProviderTest {

        private WireMockServer wireMockServer;

        private FrankFurterExchangeRateProvider provider;

        /**
         * Sets up the test environment by starting a WireMock server and creating an instance of
         * {@link FrankFurterExchangeRateProvider}. It also sets up the required dependencies for the provider.
         * 
         */
        @BeforeEach
        void setUp() {
                wireMockServer = new WireMockServer(0);
                wireMockServer.start();
                RestClient restClient = RestClient.create();
                provider = new FrankFurterExchangeRateProvider(
                                restClient,
                                wireMockServer.baseUrl());
        }

        @AfterEach
        void stop() {
                wireMockServer.stop();
        }

        /**
         * Tests that the {@link FrankFurterExchangeRateProvider#fetchRate(String)} method returns successful responses when the
         * API returns valid data.
         */
    @Test
        void fetchRate_returnsSuccessfulResponses() {
                wireMockServer.stubFor(get(urlEqualTo("/v2/rates?base=USD"))
                        .willReturn(okJson("""
                                [
                                        {
                                                "date":"2026-07-13",
                                                "base":"USD",
                                                "quote":"EUR",
                                                "rate":0.92
                                        },
                                        {
                                                "date":"2026-07-13",
                                                "base":"USD",
                                                "quote":"GBP",
                                                "rate":0.79
                                        }
                                ]
                                """)));

                List<ApiResponse<?>> result = provider.fetchRate("USD");
                assertThat(result).hasSize(2);
                assertThat(result).allSatisfy(r -> assertThat(r.success()).isTrue());
        }

        /**
         * Tests that the {@link FrankFurterExchangeRateProvider#fetchRate(String)} method builds the correct URL for the API request.
         * Mocks an empty response from the API and verifies that the request URL is correct.
         */
        @Test
        void fetchRate_buildsCorrectUrl() {

                wireMockServer.stubFor(get(anyUrl())
                                .willReturn(okJson("[]")));

                assertThatThrownBy(() -> provider.fetchRate("JPY"))
                                .isInstanceOf(RateProviderException.class);

                wireMockServer.verify(
                                getRequestedFor(
                                                urlEqualTo("/v2/rates?base=JPY")));
        }

        /**
         * Tests that the {@link FrankFurterExchangeRateProvider#fetchRate(String)} method throws a {@link RateProviderException}
         * when the API returns an empty list.
         */
        @Test
        void fetchRate_whenEmptyList_throwsException() {

                wireMockServer.stubFor(get(anyUrl())
                                .willReturn(okJson("[]")));

                assertThatThrownBy(() -> provider.fetchRate("USD"))
                                .isInstanceOf(RateProviderException.class)
                                .hasMessageContaining("empty response");
        }

        /**
         * Tests that the {@link FrankFurterExchangeRateProvider#fetchRate(String)} method throws a {@link RateProviderException}
         * with the correct error message when the API returns a 404 status code. Mocks a 404 response from the API and verifies that
         * the exception is thrown with the expected message.
         */
        @Test
        void fetchRate_when404_returnsProviderMessage() {

                wireMockServer.stubFor(get(anyUrl())
                                .willReturn(aResponse()
                                                .withStatus(404)
                                                .withHeader("Content-Type", "application/json")
                                                .withBody("""
                                                                {
                                                                  "status":404,
                                                                  "message":"Currency not found"
                                                                }
                                                                """)));

                assertThatThrownBy(() -> provider.fetchRate("ABC"))
                                .isInstanceOf(RateProviderException.class)
                                .hasMessage("Currency not found");
        }

         /**
          * Tests that the {@link FrankFurterExchangeRateProvider#fetchRate(String)} method wraps any {@link RestClientException}
          * that occurs during the API request into a {@link RateProviderException}.Stops the WireMock server to simulate an
          * unavailable server and verifies that the exception is thrown with the expected message.
          */
        @Test
        void fetchRate_whenServerUnavailable_wrapsRestClientException() {

                wireMockServer.stop();

                assertThatThrownBy(() -> provider.fetchRate("USD"))
                                .isInstanceOf(RateProviderException.class)
                                .hasMessageContaining("Could not get response")
                                .hasCauseInstanceOf(RestClientException.class);
        }

        /**
         * Tests that the {@link FrankFurterExchangeRateProvider#fetchRate(String)} method preserves the underlying
         * {@link RestClientException} as the cause when the provider returns an error status, so the root cause is
         * not silently swallowed.
         */
        @Test
        void fetchRate_when404_preservesCause() {

                wireMockServer.stubFor(get(anyUrl())
                                .willReturn(aResponse()
                                                .withStatus(404)
                                                .withHeader("Content-Type", "application/json")
                                                .withBody("""
                                                                {
                                                                  "status":404,
                                                                  "message":"Currency not found"
                                                                }
                                                                """)));

                assertThatThrownBy(() -> provider.fetchRate("ABC"))
                                .isInstanceOf(RateProviderException.class)
                                .cause()
                                .isInstanceOf(RestClientException.class);
        }

        /**
         * Tests that the {@link FrankFurterExchangeRateProvider#fetchRate(String)} method falls back to a generic
         * message when the provider returns an error status with a body that cannot be mapped to the expected
         * error shape.
         */
        @Test
        void fetchRate_whenErrorBodyUnparseable_returnsGenericMessage() {

                wireMockServer.stubFor(get(anyUrl())
                                .willReturn(aResponse()
                                                .withStatus(500)
                                                .withHeader("Content-Type", "text/plain")
                                                .withBody("not-json")));

                assertThatThrownBy(() -> provider.fetchRate("USD"))
                                .isInstanceOf(RateProviderException.class)
                                .hasMessage("Unknown error from provider");
        }

}