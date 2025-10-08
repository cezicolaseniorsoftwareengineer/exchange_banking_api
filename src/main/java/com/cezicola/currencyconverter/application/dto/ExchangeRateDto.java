package com.cezicola.currencyconverter.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO representing an exchange rate.
 */
public record ExchangeRateDto(
    String fromCurrency,
    String toCurrency,
    BigDecimal rate,
    LocalDateTime timestamp,
    String source
) {
    
    public static ExchangeRateDto of(String fromCurrency, String toCurrency,
                                   BigDecimal rate, LocalDateTime timestamp, String source) {
        return new ExchangeRateDto(fromCurrency, toCurrency, rate, timestamp, source);
    }
}