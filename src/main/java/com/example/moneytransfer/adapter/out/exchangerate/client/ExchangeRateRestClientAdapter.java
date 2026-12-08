package com.example.moneytransfer.adapter.out.exchangerate.client;

import com.example.moneytransfer.adapter.out.exchangerate.dto.ExchangeRateResponse;
import com.example.moneytransfer.application.exception.ExchangeRateUnavailableException;
import com.example.moneytransfer.application.port.out.ExchangeRatePort;
import com.example.moneytransfer.config.ExchangeRateProperties;
import com.example.moneytransfer.domain.valueobject.CurrencyCode;
import com.example.moneytransfer.domain.valueobject.ExchangeRate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class ExchangeRateRestClientAdapter implements ExchangeRatePort {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateRestClientAdapter.class);

    private final RestClient restClient;

    @Autowired
    public ExchangeRateRestClientAdapter(ExchangeRateProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(properties.timeoutMillis()))
                .build();
        JdkClientHttpRequestFactory requestFactory =
                new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(properties.timeoutMillis()));
        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();
    }

    ExchangeRateRestClientAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public ExchangeRate getRate(CurrencyCode sourceCurrency, CurrencyCode destinationCurrency) {
        if (sourceCurrency.equals(destinationCurrency)) {
            throw new IllegalArgumentException("Exchange-rate API must not be called for same-currency transfers");
        }
        try {
            ExchangeRateResponse response = restClient.get()
                    .uri("/rates/{source}/{destination}",
                            sourceCurrency.value(),
                            destinationCurrency.value())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, clientResponse) -> {
                        throw new RestClientResponseException(
                                "Exchange-rate HTTP error",
                                clientResponse.getStatusCode().value(),
                                clientResponse.getStatusText(),
                                clientResponse.getHeaders(),
                                null,
                                null);
                    })
                    .body(ExchangeRateResponse.class);

            validateResponse(response, sourceCurrency, destinationCurrency);
            return new ExchangeRate(
                    response.rate(),
                    sourceCurrency,
                    destinationCurrency);
        } catch (RestClientResponseException exception) {
            log.warn("Exchange-rate provider returned HTTP status {}",
                    exception.getStatusCode().value());
            throw new ExchangeRateUnavailableException("Exchange-rate provider returned an invalid response");
        } catch (RestClientException | IllegalArgumentException exception) {
            log.warn("Exchange-rate provider call failed: {}", exception.getClass().getSimpleName());
            throw new ExchangeRateUnavailableException("Exchange-rate provider is unavailable");
        }
    }

    private void validateResponse(
            ExchangeRateResponse response,
            CurrencyCode sourceCurrency,
            CurrencyCode destinationCurrency) {
        if (response == null
                || response.rate() == null
                || response.rate().signum() <= 0
                || !sourceCurrency.value().equalsIgnoreCase(response.sourceCurrency())
                || !destinationCurrency.value().equalsIgnoreCase(response.destinationCurrency())) {
            throw new IllegalArgumentException("Invalid exchange-rate response");
        }
    }
}
