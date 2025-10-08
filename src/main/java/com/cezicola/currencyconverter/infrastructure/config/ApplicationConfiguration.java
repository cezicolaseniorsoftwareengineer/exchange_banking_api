package com.cezicola.currencyconverter.infrastructure.config;

import com.cezicola.currencyconverter.domain.repository.ExchangeRateRepository;
import com.cezicola.currencyconverter.domain.service.CurrencyConversionService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuration class for application beans and dependencies.
 * 
 * This configuration wires together the domain services with
 * their infrastructure dependencies following dependency
 * injection principles.
 */
@Configuration
public class ApplicationConfiguration {
    
    /**
     * Configures the domain service for currency conversion.
     * 
     * @param exchangeRateRepository The repository for exchange rate data
     * @return Configured currency conversion service
     */
    @Bean
    public CurrencyConversionService currencyConversionService(
            ExchangeRateRepository exchangeRateRepository) {
        return new CurrencyConversionService(exchangeRateRepository);
    }
    
    /**
     * Configures WebClient for external API calls.
     * 
     * @return WebClient builder with common configuration
     */
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(1024 * 1024)) // 1MB buffer
                .defaultHeader("User-Agent", "CurrencyConverter/1.0")
                .defaultHeader("Accept", "application/json");
    }
}