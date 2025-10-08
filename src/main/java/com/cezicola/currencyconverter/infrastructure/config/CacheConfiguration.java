package com.cezicola.currencyconverter.infrastructure.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for caching functionality.
 * 
 * Enables caching for exchange rate data to reduce external API calls
 * and improve performance. Uses in-memory caching for simplicity,
 * but can be extended to use Redis or other cache providers.
 */
@Configuration
@EnableCaching
public class CacheConfiguration {
    
    /**
     * Configures the cache manager for the application.
     * 
     * @return CacheManager instance for managing application caches
     */
    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("exchangeRates", "currencyRates");
    }
}