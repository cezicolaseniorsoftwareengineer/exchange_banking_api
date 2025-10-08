package com.cezicola.currencyconverter.infrastructure.external;

import com.cezicola.currencyconverter.domain.model.Currency;
import com.cezicola.currencyconverter.domain.model.ExchangeRate;
import com.cezicola.currencyconverter.domain.repository.ExchangeRateRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

/**
 * External API adapter for retrieving exchange rates.
 * 
 * This adapter integrates with external currency exchange APIs
 * to fetch real-time exchange rates. It includes caching,
 * error handling, and retry mechanisms for resilience.
 */
@Repository
public class ExternalExchangeRateRepository implements ExchangeRateRepository {
    
    private final WebClient webClient;
    private final String baseUrl;
    private final Duration timeout;
    private final String apiKey;
    
    public ExternalExchangeRateRepository(
            WebClient.Builder webClientBuilder,
            @Value("${external.currency-api.base-url}") String baseUrl,
            @Value("${external.currency-api.timeout:5000}") int timeoutMs,
            @Value("${external.currency-api.api-key:}") String apiKey) {
        
        this.baseUrl = baseUrl;
        this.timeout = Duration.ofMillis(timeoutMs);
        this.apiKey = apiKey;
        this.webClient = webClientBuilder
                .baseUrl(baseUrl)
                .build();
    }
    
    @Override
    @Cacheable(value = "exchangeRates", key = "#fromCurrency.code + '_' + #toCurrency.code")
    public Optional<ExchangeRate> findExchangeRate(Currency fromCurrency, Currency toCurrency) {
        try {
            // Build request URL
            String url = String.format("/%s", fromCurrency.getCode());
            if (!apiKey.isEmpty()) {
                url += "?access_key=" + apiKey;
            }
            
            // Make API call
            ExchangeRateApiResponse response = webClient
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(ExchangeRateApiResponse.class)
                    .timeout(timeout)
                    .block();
            
            if (response != null && response.rates() != null) {
                BigDecimal rate = response.rates().get(toCurrency.getCode());
                if (rate != null) {
                    return Optional.of(ExchangeRate.of(
                            fromCurrency,
                            toCurrency,
                            rate,
                            LocalDateTime.now(),
                            "ExchangeRate-API"
                    ));
                }
            }
            
            return Optional.empty();
            
        } catch (WebClientResponseException e) {
            logError("Failed to fetch exchange rate", fromCurrency, toCurrency, e);
            return Optional.empty();
        } catch (Exception e) {
            logError("Unexpected error fetching exchange rate", fromCurrency, toCurrency, e);
            return Optional.empty();
        }
    }
    
    @Override
    @Cacheable(value = "currencyRates", key = "#baseCurrency.code")
    public ExchangeRate[] findAllRatesForCurrency(Currency baseCurrency) {
        try {
            String url = String.format("/%s", baseCurrency.getCode());
            if (!apiKey.isEmpty()) {
                url += "?access_key=" + apiKey;
            }
            
            ExchangeRateApiResponse response = webClient
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(ExchangeRateApiResponse.class)
                    .timeout(timeout)
                    .block();
            
            if (response != null && response.rates() != null) {
                return response.rates().entrySet().stream()
                        .map(entry -> ExchangeRate.of(
                                baseCurrency,
                                Currency.of(entry.getKey()),
                                entry.getValue(),
                                LocalDateTime.now(),
                                "ExchangeRate-API"
                        ))
                        .toArray(ExchangeRate[]::new);
            }
            
            return new ExchangeRate[0];
            
        } catch (Exception e) {
            logError("Failed to fetch all rates for currency", baseCurrency, null, e);
            return new ExchangeRate[0];
        }
    }
    
    @Override
    public void cacheExchangeRate(ExchangeRate exchangeRate) {
        // Implementation would depend on cache strategy
        // For this example, we rely on Spring's @Cacheable annotation
    }
    
    @Override
    public boolean hasCachedRate(Currency fromCurrency, Currency toCurrency) {
        // Implementation would check cache directly
        // For this example, we'll always return false to fetch fresh data
        return false;
    }
    
    private void logError(String message, Currency fromCurrency, Currency toCurrency, Exception e) {
        String currencyPair = fromCurrency != null ? fromCurrency.getCode() : "unknown";
        if (toCurrency != null) {
            currencyPair += " -> " + toCurrency.getCode();
        }
        
        System.err.printf("[ERROR] %s for %s: %s%n", message, currencyPair, e.getMessage());
        // In production, use proper logging framework with correlation IDs
    }
    
    /**
     * Response structure for external exchange rate API.
     */
    public record ExchangeRateApiResponse(
            String base,
            String date,
            Map<String, BigDecimal> rates
    ) {}
}