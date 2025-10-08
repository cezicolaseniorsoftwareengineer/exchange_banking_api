package com.cezicola.currencyconverter.domain.exception;

/**
 * Base exception for all domain-related errors in the currency converter.
 * 
 * This exception serves as the parent class for all business logic
 * exceptions within the domain layer.
 */
public abstract class CurrencyConverterException extends RuntimeException {
    
    protected CurrencyConverterException(String message) {
        super(message);
    }
    
    protected CurrencyConverterException(String message, Throwable cause) {
        super(message, cause);
    }
}