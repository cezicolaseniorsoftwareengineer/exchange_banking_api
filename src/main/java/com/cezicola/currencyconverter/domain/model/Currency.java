package com.cezicola.currencyconverter.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value object representing a currency code.
 * 
 * Ensures that currency codes follow ISO 4217 standard (3-letter uppercase codes).
 * This class is immutable and provides validation for currency codes.
 */
public final class Currency {
    
    private static final Pattern CURRENCY_CODE_PATTERN = Pattern.compile("^[A-Z]{3}$");
    
    private final String code;
    
    /**
     * Creates a new Currency instance.
     * 
     * @param code The 3-letter ISO currency code (e.g., USD, BRL, EUR)
     * @throws IllegalArgumentException if the code is null, empty, or doesn't match ISO 4217 format
     */
    public Currency(String code) {
        validateCurrencyCode(code);
        this.code = code.toUpperCase();
    }
    
    /**
     * Static factory method for creating Currency instances.
     * 
     * @param code The currency code
     * @return A new Currency instance
     */
    public static Currency of(String code) {
        return new Currency(code);
    }
    
    /**
     * Common currency constants for convenience.
     */
    public static final Currency USD = Currency.of("USD");
    public static final Currency BRL = Currency.of("BRL");
    public static final Currency EUR = Currency.of("EUR");
    public static final Currency GBP = Currency.of("GBP");
    
    public String getCode() {
        return code;
    }
    
    /**
     * Validates that the currency code follows ISO 4217 standard.
     */
    private void validateCurrencyCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Currency code cannot be null or empty");
        }
        
        String trimmedCode = code.trim().toUpperCase();
        if (!CURRENCY_CODE_PATTERN.matcher(trimmedCode).matches()) {
            throw new IllegalArgumentException(
                String.format("Currency code '%s' must be a 3-letter ISO 4217 code", code)
            );
        }
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Currency currency = (Currency) obj;
        return Objects.equals(code, currency.code);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
    
    @Override
    public String toString() {
        return code;
    }
}