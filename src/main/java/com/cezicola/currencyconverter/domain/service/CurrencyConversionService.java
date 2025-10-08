package com.cezicola.currencyconverter.domain.service;

import com.cezicola.currencyconverter.domain.model.Currency;
import com.cezicola.currencyconverter.domain.model.ExchangeRate;
import com.cezicola.currencyconverter.domain.model.Money;
import com.cezicola.currencyconverter.domain.repository.ExchangeRateRepository;
import com.cezicola.currencyconverter.domain.exception.ExchangeRateNotAvailableException;

import java.util.Optional;

/**
 * Domain service for currency conversion operations.
 * 
 * This service encapsulates the core business logic for converting
 * currencies using exchange rates. It coordinates between the Money
 * value objects and ExchangeRate entities to perform conversions.
 */
public class CurrencyConversionService {
    
    private final ExchangeRateRepository exchangeRateRepository;
    
    public CurrencyConversionService(ExchangeRateRepository exchangeRateRepository) {
        this.exchangeRateRepository = exchangeRateRepository;
    }
    
    /**
     * Converts money from one currency to another.
     * 
     * @param money The money to convert
     * @param targetCurrency The target currency for conversion
     * @return The converted money in the target currency
     * @throws ExchangeRateNotAvailableException if no exchange rate is available
     */
    public Money convertCurrency(Money money, Currency targetCurrency) {
        // If same currency, return original money
        if (money.getCurrency().equals(targetCurrency)) {
            return money;
        }
        
        // Get exchange rate
        Optional<ExchangeRate> exchangeRateOpt = exchangeRateRepository
            .findExchangeRate(money.getCurrency(), targetCurrency);
        
        if (exchangeRateOpt.isEmpty()) {
            throw new ExchangeRateNotAvailableException(
                money.getCurrency().getCode(), 
                targetCurrency.getCode()
            );
        }
        
        // Perform conversion using the Money multiply method
        return money.multiply(exchangeRateOpt.get());
    }
    
    /**
     * Gets the current exchange rate between two currencies.
     * 
     * @param fromCurrency The source currency
     * @param toCurrency The target currency
     * @return The exchange rate if available
     * @throws ExchangeRateNotAvailableException if no exchange rate is available
     */
    public ExchangeRate getExchangeRate(Currency fromCurrency, Currency toCurrency) {
        Optional<ExchangeRate> exchangeRateOpt = exchangeRateRepository
            .findExchangeRate(fromCurrency, toCurrency);
        
        return exchangeRateOpt.orElseThrow(() -> 
            new ExchangeRateNotAvailableException(fromCurrency.getCode(), toCurrency.getCode())
        );
    }
    
    /**
     * Gets all exchange rates for a base currency.
     * 
     * @param baseCurrency The base currency
     * @return Array of exchange rates for the base currency
     */
    public ExchangeRate[] getAllRatesForCurrency(Currency baseCurrency) {
        return exchangeRateRepository.findAllRatesForCurrency(baseCurrency);
    }
}