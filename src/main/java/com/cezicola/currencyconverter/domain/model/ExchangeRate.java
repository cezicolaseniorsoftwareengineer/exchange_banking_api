package com.cezicola.currencyconverter.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing an exchange rate between two currencies.
 * 
 * This class encapsulates the rate, source and target currencies,
 * and timestamp information for currency conversion operations.
 */
public final class ExchangeRate {
    
    private static final int RATE_SCALE = 6;
    private static final RoundingMode RATE_ROUNDING_MODE = RoundingMode.HALF_UP;
    
    private final Currency fromCurrency;
    private final Currency toCurrency;
    private final BigDecimal rate;
    private final LocalDateTime timestamp;
    private final String source;
    
    /**
     * Creates a new ExchangeRate instance.
     * 
     * @param fromCurrency The source currency
     * @param toCurrency The target currency
     * @param rate The exchange rate value
     * @param timestamp When the rate was obtained
     * @param source The source of the rate data
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public ExchangeRate(Currency fromCurrency, Currency toCurrency, 
                       BigDecimal rate, LocalDateTime timestamp, String source) {
        validateCurrencies(fromCurrency, toCurrency);
        validateRate(rate);
        validateTimestamp(timestamp);
        validateSource(source);
        
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
        this.rate = rate.setScale(RATE_SCALE, RATE_ROUNDING_MODE);
        this.timestamp = timestamp;
        this.source = source;
    }
    
    /**
     * Static factory method for creating ExchangeRate instances.
     * 
     * @param fromCurrency The source currency
     * @param toCurrency The target currency
     * @param rate The exchange rate value
     * @param timestamp When the rate was obtained
     * @param source The source of the rate data
     * @return A new ExchangeRate instance
     */
    public static ExchangeRate of(Currency fromCurrency, Currency toCurrency, 
                                 BigDecimal rate, LocalDateTime timestamp, String source) {
        return new ExchangeRate(fromCurrency, toCurrency, rate, timestamp, source);
    }
    
    /**
     * Static factory method with current timestamp.
     * 
     * @param fromCurrency The source currency
     * @param toCurrency The target currency
     * @param rate The exchange rate value
     * @param source The source of the rate data
     * @return A new ExchangeRate instance with current timestamp
     */
    public static ExchangeRate of(Currency fromCurrency, Currency toCurrency, 
                                 BigDecimal rate, String source) {
        return new ExchangeRate(fromCurrency, toCurrency, rate, LocalDateTime.now(), source);
    }
    
    public Currency getFromCurrency() {
        return fromCurrency;
    }
    
    public Currency getToCurrency() {
        return toCurrency;
    }
    
    public BigDecimal getRate() {
        return rate;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public String getSource() {
        return source;
    }
    
    /**
     * Checks if this exchange rate is for the specified currency pair.
     * 
     * @param from The source currency to check
     * @param to The target currency to check
     * @return true if this rate is for the specified currency pair
     */
    public boolean isForCurrencyPair(Currency from, Currency to) {
        return fromCurrency.equals(from) && toCurrency.equals(to);
    }
    
    /**
     * Checks if this exchange rate is still valid based on age.
     * 
     * @param maxAgeInMinutes Maximum age in minutes
     * @return true if the rate is still valid
     */
    public boolean isValid(int maxAgeInMinutes) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(maxAgeInMinutes);
        return timestamp.isAfter(cutoffTime);
    }
    
    /**
     * Creates the inverse exchange rate.
     * 
     * @return A new ExchangeRate representing the inverse conversion
     */
    public ExchangeRate inverse() {
        BigDecimal inverseRate = BigDecimal.ONE.divide(rate, RATE_SCALE, RATE_ROUNDING_MODE);
        return new ExchangeRate(toCurrency, fromCurrency, inverseRate, timestamp, source);
    }
    
    private void validateCurrencies(Currency fromCurrency, Currency toCurrency) {
        if (fromCurrency == null) {
            throw new IllegalArgumentException("From currency cannot be null");
        }
        if (toCurrency == null) {
            throw new IllegalArgumentException("To currency cannot be null");
        }
        if (fromCurrency.equals(toCurrency)) {
            throw new IllegalArgumentException("From and to currencies cannot be the same");
        }
    }
    
    private void validateRate(BigDecimal rate) {
        if (rate == null) {
            throw new IllegalArgumentException("Rate cannot be null");
        }
        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Rate must be positive");
        }
    }
    
    private void validateTimestamp(LocalDateTime timestamp) {
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp cannot be null");
        }
    }
    
    private void validateSource(String source) {
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Source cannot be null or empty");
        }
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ExchangeRate that = (ExchangeRate) obj;
        return Objects.equals(fromCurrency, that.fromCurrency) &&
               Objects.equals(toCurrency, that.toCurrency) &&
               Objects.equals(rate, that.rate) &&
               Objects.equals(timestamp, that.timestamp) &&
               Objects.equals(source, that.source);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(fromCurrency, toCurrency, rate, timestamp, source);
    }
    
    @Override
    public String toString() {
        return String.format("ExchangeRate{%s->%s: %s at %s from %s}", 
                           fromCurrency.getCode(), 
                           toCurrency.getCode(), 
                           rate.toPlainString(), 
                           timestamp, 
                           source);
    }
}