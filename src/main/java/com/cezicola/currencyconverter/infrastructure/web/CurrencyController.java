package com.cezicola.currencyconverter.infrastructure.web;

import com.cezicola.currencyconverter.application.dto.ConversionRequestDto;
import com.cezicola.currencyconverter.application.dto.ConversionResponseDto;
import com.cezicola.currencyconverter.application.dto.ExchangeRateDto;
import com.cezicola.currencyconverter.application.service.CurrencyConversionApplicationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.util.List;

/**
 * REST controller for currency conversion operations.
 * 
 * Provides endpoints for real-time currency conversion and exchange rate queries.
 * All endpoints include comprehensive validation, error handling, and API documentation.
 */
@RestController
@RequestMapping("/currency")
@Tag(name = "Currency Conversion", description = "Real-time currency conversion operations")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
public class CurrencyController {
    
    private final CurrencyConversionApplicationService conversionService;
    
    public CurrencyController(CurrencyConversionApplicationService conversionService) {
        this.conversionService = conversionService;
    }
    
    /**
     * Converts currency from one type to another.
     */
    @PostMapping("/convert")
    @Operation(summary = "Convert currency", 
               description = "Converts an amount from one currency to another using real-time exchange rates")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Conversion successful"),
        @ApiResponse(responseCode = "400", description = "Invalid input parameters"),
        @ApiResponse(responseCode = "404", description = "Exchange rate not available"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ConversionResponseDto> convertCurrency(
            @Valid @RequestBody ConversionRequestDto request) {
        
        ConversionResponseDto response = conversionService.convertCurrency(request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Converts currency using query parameters (alternative endpoint).
     */
    @GetMapping("/convert")
    @Operation(summary = "Convert currency (GET)", 
               description = "Converts currency using query parameters for simple integrations")
    public ResponseEntity<ConversionResponseDto> convertCurrencyGet(
            @Parameter(description = "Source currency code (3 letters)", example = "USD", required = true)
            @RequestParam @Pattern(regexp = "^[A-Z]{3}$") String from,
            
            @Parameter(description = "Target currency code (3 letters)", example = "BRL", required = true)
            @RequestParam @Pattern(regexp = "^[A-Z]{3}$") String to,
            
            @Parameter(description = "Amount to convert", example = "100.00", required = true)
            @RequestParam BigDecimal amount) {
        
        ConversionRequestDto request = ConversionRequestDto.of(from, to, amount);
        ConversionResponseDto response = conversionService.convertCurrency(request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Gets the current exchange rate between two currencies.
     */
    @GetMapping("/rate")
    @Operation(summary = "Get exchange rate", 
               description = "Retrieves the current exchange rate between two currencies")
    public ResponseEntity<ExchangeRateDto> getExchangeRate(
            @Parameter(description = "Source currency code", example = "USD", required = true)
            @RequestParam @Pattern(regexp = "^[A-Z]{3}$") String from,
            
            @Parameter(description = "Target currency code", example = "BRL", required = true)
            @RequestParam @Pattern(regexp = "^[A-Z]{3}$") String to) {
        
        ExchangeRateDto rate = conversionService.getExchangeRate(from, to);
        return ResponseEntity.ok(rate);
    }
    
    /**
     * Gets all available exchange rates for a base currency.
     */
    @GetMapping("/rates/{currency}")
    @Operation(summary = "Get all rates for currency", 
               description = "Retrieves all available exchange rates for a specific base currency")
    public ResponseEntity<List<ExchangeRateDto>> getAllRates(
            @Parameter(description = "Base currency code", example = "USD", required = true)
            @PathVariable @Pattern(regexp = "^[A-Z]{3}$") String currency) {
        
        List<ExchangeRateDto> rates = conversionService.getAllRatesForCurrency(currency);
        return ResponseEntity.ok(rates);
    }
}