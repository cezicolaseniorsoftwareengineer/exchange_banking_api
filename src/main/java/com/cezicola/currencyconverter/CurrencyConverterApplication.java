package com.cezicola.currencyconverter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Main application class for Currency Converter API.
 * 
 * This application provides real-time USD to BRL currency conversion
 * following hexagonal architecture principles with proper separation
 * of concerns between domain, application, and infrastructure layers.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class CurrencyConverterApplication {

    public static void main(String[] args) {
        SpringApplication.run(CurrencyConverterApplication.class, args);
    }
}