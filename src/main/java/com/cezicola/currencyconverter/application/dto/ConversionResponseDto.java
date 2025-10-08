package com.cezicola.currencyconverter.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for currency conversion operations.
 * 
 * Contains the result of a conversion including original amount,
 * converted amount, exchange rate used, and timestamp.
 */
public record ConversionResponseDto(
    String fromCurrency,
    String toCurrency,
    BigDecimal originalAmount,
    BigDecimal convertedAmount,
    BigDecimal exchangeRate,
    LocalDateTime timestamp,
    String rateSource
) {
    
    /**
     * Static factory method for creating conversion responses.
     * 
     * @param fromCurrency Source currency code
     * @param toCurrency Target currency code
     * @param originalAmount Original amount before conversion
     * @param convertedAmount Amount after conversion
     * @param exchangeRate Exchange rate used for conversion
     * @param timestamp When the conversion was performed
     * @param rateSource Source of the exchange rate
     * @return A new ConversionResponseDto instance
     */
    public static ConversionResponseDto of(String fromCurrency, String toCurrency,
                                          BigDecimal originalAmount, BigDecimal convertedAmount,
                                          BigDecimal exchangeRate, LocalDateTime timestamp,
                                          String rateSource) {
        return new ConversionResponseDto(fromCurrency, toCurrency, originalAmount,
                                       convertedAmount, exchangeRate, timestamp, rateSource);
    }
}