package com.cezicola.currencyconverter.application.service;

import com.cezicola.currencyconverter.application.dto.ConversionRequestDto;
import com.cezicola.currencyconverter.application.dto.ConversionResponseDto;
import com.cezicola.currencyconverter.application.dto.ExchangeRateDto;
import com.cezicola.currencyconverter.domain.model.Currency;
import com.cezicola.currencyconverter.domain.model.ExchangeRate;
import com.cezicola.currencyconverter.domain.model.Money;
import com.cezicola.currencyconverter.domain.service.CurrencyConversionService;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Application service for currency conversion operations.
 * 
 * This service acts as a facade over the domain services,
 * handling DTO conversions and coordinating business operations.
 * It enforces input validation and provides a clean API for
 * the infrastructure layer.
 */
@Service
@Validated
public class CurrencyConversionApplicationService {
    
    private final CurrencyConversionService domainService;
    
    public CurrencyConversionApplicationService(CurrencyConversionService domainService) {
        this.domainService = domainService;
    }
    
    /**
     * Converts currency based on the provided request.
     * 
     * @param request The conversion request with validated parameters
     * @return Conversion response with result details
     */
    public ConversionResponseDto convertCurrency(@Valid ConversionRequestDto request) {
        // Convert DTOs to domain objects
        Currency fromCurrency = Currency.of(request.fromCurrency());
        Currency toCurrency = Currency.of(request.toCurrency());
        Money money = Money.of(request.amount(), fromCurrency);
        
        // Perform domain operation
        Money convertedMoney = domainService.convertCurrency(money, toCurrency);
        ExchangeRate exchangeRate = domainService.getExchangeRate(fromCurrency, toCurrency);
        
        // Convert back to DTO
        return ConversionResponseDto.of(
            request.fromCurrency(),
            request.toCurrency(),
            request.amount(),
            convertedMoney.getAmount(),
            exchangeRate.getRate(),
            LocalDateTime.now(),
            exchangeRate.getSource()
        );
    }
    
    /**
     * Gets the current exchange rate between two currencies.
     * 
     * @param fromCurrency Source currency code
     * @param toCurrency Target currency code
     * @return Exchange rate information
     */
    public ExchangeRateDto getExchangeRate(String fromCurrency, String toCurrency) {
        Currency from = Currency.of(fromCurrency);
        Currency to = Currency.of(toCurrency);
        
        ExchangeRate exchangeRate = domainService.getExchangeRate(from, to);
        
        return ExchangeRateDto.of(
            fromCurrency,
            toCurrency,
            exchangeRate.getRate(),
            exchangeRate.getTimestamp(),
            exchangeRate.getSource()
        );
    }
    
    /**
     * Gets all available exchange rates for a base currency.
     * 
     * @param baseCurrency The base currency code
     * @return List of exchange rates
     */
    public List<ExchangeRateDto> getAllRatesForCurrency(String baseCurrency) {
        Currency currency = Currency.of(baseCurrency);
        ExchangeRate[] rates = domainService.getAllRatesForCurrency(currency);
        
        return Arrays.stream(rates)
                .map(rate -> ExchangeRateDto.of(
                    rate.getFromCurrency().getCode(),
                    rate.getToCurrency().getCode(),
                    rate.getRate(),
                    rate.getTimestamp(),
                    rate.getSource()
                ))
                .toList();
    }
}