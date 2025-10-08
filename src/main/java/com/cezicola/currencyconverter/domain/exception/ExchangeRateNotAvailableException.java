package com.cezicola.currencyconverter.domain.exception;

/**
 * Exception thrown when exchange rate data is not available.
 */
public class ExchangeRateNotAvailableException extends CurrencyConverterException {
    
    public ExchangeRateNotAvailableException(String fromCurrency, String toCurrency) {
        super(String.format("Exchange rate from '%s' to '%s' is not available", 
                          fromCurrency, toCurrency));
    }
    
    public ExchangeRateNotAvailableException(String fromCurrency, String toCurrency, Throwable cause) {
        super(String.format("Exchange rate from '%s' to '%s' is not available", 
                          fromCurrency, toCurrency), cause);
    }
}