package com.cezicola.currencyconverter.domain.exception;

/**
 * Exception thrown when a requested currency is not supported by the system.
 */
public class UnsupportedCurrencyException extends CurrencyConverterException {
    
    public UnsupportedCurrencyException(String currencyCode) {
        super(String.format("Currency '%s' is not supported", currencyCode));
    }
}