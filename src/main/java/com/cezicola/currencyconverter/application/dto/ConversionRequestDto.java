package com.cezicola.currencyconverter.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

/**
 * Request DTO for currency conversion operations.
 * 
 * Contains validation rules for input parameters ensuring
 * proper currency codes and positive amounts.
 */
public record ConversionRequestDto(
    
    @NotBlank(message = "From currency cannot be blank")
    @Pattern(regexp = "^[A-Z]{3}$", message = "From currency must be a valid 3-letter ISO code")
    String fromCurrency,
    
    @NotBlank(message = "To currency cannot be blank")
    @Pattern(regexp = "^[A-Z]{3}$", message = "To currency must be a valid 3-letter ISO code")
    String toCurrency,
    
    @NotNull(message = "Amount cannot be null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be positive")
    BigDecimal amount
) {
    
    /**
     * Static factory method for creating conversion requests.
     * 
     * @param fromCurrency Source currency code
     * @param toCurrency Target currency code  
     * @param amount Amount to convert
     * @return A new ConversionRequestDto instance
     */
    public static ConversionRequestDto of(String fromCurrency, String toCurrency, BigDecimal amount) {
        return new ConversionRequestDto(fromCurrency, toCurrency, amount);
    }
}