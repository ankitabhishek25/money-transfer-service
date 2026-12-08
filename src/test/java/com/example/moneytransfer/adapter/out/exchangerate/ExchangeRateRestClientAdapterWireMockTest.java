package com.example.moneytransfer.adapter.out.exchangerate;

import com.example.moneytransfer.adapter.out.exchangerate.client.ExchangeRateRestClientAdapter;
import com.example.moneytransfer.application.exception.ExchangeRateUnavailableException;
import com.example.moneytransfer.config.ExchangeRateProperties;
import com.example.moneytransfer.domain.valueobject.CurrencyCode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.github.tomakehurst.wiremock.WireMockServer;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExchangeRateRestClientAdapterWireMockTest {

    private WireMockServer wireMock;
    private ExchangeRateRestClientAdapter adapter;

    @BeforeEach
    void setUp() {
        wireMock = new WireMockServer(wireMockConfig().dynamicPort());
        wireMock.start();
        adapter = new ExchangeRateRestClientAdapter(
                new ExchangeRateProperties(
                        "http://localhost:" + wireMock.port(),
                        1000));
    }

    @AfterEach
    void tearDown() {
        wireMock.stop();
    }

    @Test
    void fetchesSuccessfulRate() {
        wireMock.stubFor(get(urlEqualTo("/rates/EUR/USD"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "sourceCurrency": "EUR",
                                  "destinationCurrency": "USD",
                                  "rate": 1.10
                                }
                                """)));

        var result = adapter.getRate(CurrencyCode.of("EUR"), CurrencyCode.of("USD"));

        assertEquals("1.10", result.value().toPlainString());
    }

    @Test
    void rejectsHttpServerError() {
        wireMock.stubFor(get(urlEqualTo("/rates/EUR/USD"))
                .willReturn(aResponse().withStatus(503)));

        assertThrows(ExchangeRateUnavailableException.class,
                () -> adapter.getRate(CurrencyCode.of("EUR"), CurrencyCode.of("USD")));
    }

    @Test
    void rejectsHttpClientError() {
        wireMock.stubFor(get(urlEqualTo("/rates/EUR/USD"))
                .willReturn(aResponse().withStatus(404)));

        assertThrows(ExchangeRateUnavailableException.class,
                () -> adapter.getRate(CurrencyCode.of("EUR"), CurrencyCode.of("USD")));
    }

    @Test
    void rejectsTimeout() {
        wireMock.stubFor(get(urlEqualTo("/rates/EUR/USD"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withFixedDelay(1500)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "sourceCurrency": "EUR",
                                  "destinationCurrency": "USD",
                                  "rate": 1.10
                                }
                                """)));

        assertThrows(ExchangeRateUnavailableException.class,
                () -> adapter.getRate(CurrencyCode.of("EUR"), CurrencyCode.of("USD")));
    }

    @Test
    void rejectsInvalidRate() {
        wireMock.stubFor(get(urlEqualTo("/rates/EUR/USD"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "sourceCurrency": "EUR",
                                  "destinationCurrency": "USD",
                                  "rate": 0
                                }
                                """)));

        assertThrows(ExchangeRateUnavailableException.class,
                () -> adapter.getRate(CurrencyCode.of("EUR"), CurrencyCode.of("USD")));
    }

    @Test
    void rejectsMalformedResponse() {
        wireMock.stubFor(get(urlEqualTo("/rates/EUR/USD"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{not-json")));

        assertThrows(ExchangeRateUnavailableException.class,
                () -> adapter.getRate(CurrencyCode.of("EUR"), CurrencyCode.of("USD")));
    }

    @Test
    void rejectsMissingCurrencyPair() {
        wireMock.stubFor(get(urlEqualTo("/rates/EUR/USD"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "sourceCurrency": "EUR",
                                  "destinationCurrency": "GBP",
                                  "rate": 1.10
                                }
                                """)));

        assertThrows(ExchangeRateUnavailableException.class,
                () -> adapter.getRate(CurrencyCode.of("EUR"), CurrencyCode.of("USD")));
    }

    @Test
    void rejectsConnectionFailure() {
        wireMock.stop();

        assertThrows(ExchangeRateUnavailableException.class,
                () -> adapter.getRate(CurrencyCode.of("EUR"), CurrencyCode.of("USD")));
    }
}
