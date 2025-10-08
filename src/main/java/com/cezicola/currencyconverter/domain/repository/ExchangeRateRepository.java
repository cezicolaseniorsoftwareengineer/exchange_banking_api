package com.cezicola.currencyconverter.domain.repository;

import com.cezicola.currencyconverter.domain.model.Currency;
import com.cezicola.currencyconverter.domain.model.ExchangeRate;

import java.util.Optional;

/**
 * Repository interface for accessing exchange rate data.
 * 
 * This interface defines the contract for retrieving exchange rates
 * from external sources or cached data. Implementations should handle
 * error scenarios and provide appropriate fallback mechanisms.
 */
public interface ExchangeRateRepository {
    
    /**
     * Retrieves the current exchange rate between two currencies.
     * 
     * @param fromCurrency The source currency
     * @param toCurrency The target currency
     * @return An Optional containing the exchange rate if available
     */
    Optional<ExchangeRate> findExchangeRate(Currency fromCurrency, Currency toCurrency);
    
    /**
     * Retrieves all current exchange rates for a base currency.
     * 
     * @param baseCurrency The base currency to get rates for
     * @return An array of exchange rates for the base currency
     */
    ExchangeRate[] findAllRatesForCurrency(Currency baseCurrency);
    
    /**
     * Caches an exchange rate for future use.
     * 
     * @param exchangeRate The exchange rate to cache
     */
    void cacheExchangeRate(ExchangeRate exchangeRate);
    
    /**
     * Checks if cached data is available for the specified currency pair.
     * 
     * @param fromCurrency The source currency
     * @param toCurrency The target currency
     * @return true if cached data is available and valid
     */
    boolean hasCachedRate(Currency fromCurrency, Currency toCurrency);
}