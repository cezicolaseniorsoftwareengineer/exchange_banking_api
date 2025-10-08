package com.cezicola.currencyconverter.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Value object representing a monetary amount with currency.
 * 
 * This class encapsulates an amount and its associated currency,
 * providing validation and arithmetic operations while maintaining
 * precision for financial calculations.
 */
public final class Money {
    
    private static final int DEFAULT_SCALE = 4;
    private static final RoundingMode DEFAULT_ROUNDING_MODE = RoundingMode.HALF_UP;
    
    private final BigDecimal amount;
    private final Currency currency;
    
    /**
     * Creates a new Money instance.
     * 
     * @param amount The monetary amount
     * @param currency The currency of the amount
     * @throws IllegalArgumentException if amount is null or negative, or currency is null
     */
    public Money(BigDecimal amount, Currency currency) {
        validateAmount(amount);
        validateCurrency(currency);
        
        this.amount = amount.setScale(DEFAULT_SCALE, DEFAULT_ROUNDING_MODE);
        this.currency = currency;
    }
    
    /**
     * Static factory method for creating Money instances.
     * 
     * @param amount The monetary amount
     * @param currency The currency
     * @return A new Money instance
     */
    public static Money of(BigDecimal amount, Currency currency) {
        return new Money(amount, currency);
    }
    
    /**
     * Static factory method for creating Money instances from double.
     * 
     * @param amount The monetary amount as double
     * @param currency The currency
     * @return A new Money instance
     */
    public static Money of(double amount, Currency currency) {
        return new Money(BigDecimal.valueOf(amount), currency);
    }
    
    /**
     * Static factory method for creating Money instances from string.
     * 
     * @param amount The monetary amount as string
     * @param currency The currency
     * @return A new Money instance
     */
    public static Money of(String amount, Currency currency) {
        return new Money(new BigDecimal(amount), currency);
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public Currency getCurrency() {
        return currency;
    }
    
    /**
     * Multiplies this money by the given exchange rate.
     * 
     * @param rate The exchange rate to multiply by
     * @return A new Money instance with the multiplied amount and same currency
     * @throws IllegalArgumentException if rate is null or negative
     */
    public Money multiply(ExchangeRate rate) {
        if (rate == null) {
            throw new IllegalArgumentException("Exchange rate cannot be null");
        }
        
        BigDecimal convertedAmount = amount.multiply(rate.getRate())
            .setScale(DEFAULT_SCALE, DEFAULT_ROUNDING_MODE);
        
        return new Money(convertedAmount, rate.getToCurrency());
    }
    
    /**
     * Validates that the amount is not null and not negative.
     */
    private void validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
    }
    
    /**
     * Validates that the currency is not null.
     */
    private void validateCurrency(Currency currency) {
        if (currency == null) {
            throw new IllegalArgumentException("Currency cannot be null");
        }
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Money money = (Money) obj;
        return Objects.equals(amount, money.amount) && 
               Objects.equals(currency, money.currency);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }
    
    @Override
    public String toString() {
        return String.format("%s %s", amount.toPlainString(), currency.getCode());
    }
}