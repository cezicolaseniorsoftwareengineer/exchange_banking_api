package com.cezicola.currencyconverter.domain.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Currency value object.
 */
class CurrencyTest {

    @Test
    void shouldCreateValidCurrency() {
        Currency currency = Currency.of("USD");
        assertEquals("USD", currency.getCode());
    }

    @Test
    void shouldCreateCurrencyFromLowercase() {
        Currency currency = Currency.of("usd");
        assertEquals("USD", currency.getCode());
    }

    @Test
    void shouldThrowExceptionForNullCode() {
        assertThrows(IllegalArgumentException.class, () -> Currency.of(null));
    }

    @Test
    void shouldThrowExceptionForEmptyCode() {
        assertThrows(IllegalArgumentException.class, () -> Currency.of(""));
    }

    @Test
    void shouldThrowExceptionForInvalidCode() {
        assertThrows(IllegalArgumentException.class, () -> Currency.of("US"));
        assertThrows(IllegalArgumentException.class, () -> Currency.of("USDD"));
        assertThrows(IllegalArgumentException.class, () -> Currency.of("12A"));
    }

    @Test
    void shouldSupportEquality() {
        Currency usd1 = Currency.of("USD");
        Currency usd2 = Currency.of("USD");
        Currency brl = Currency.of("BRL");

        assertEquals(usd1, usd2);
        assertNotEquals(usd1, brl);
    }

    @Test
    void shouldSupportHashCode() {
        Currency usd1 = Currency.of("USD");
        Currency usd2 = Currency.of("USD");

        assertEquals(usd1.hashCode(), usd2.hashCode());
    }

    @Test
    void shouldProvideCommonCurrencies() {
        assertEquals("USD", Currency.USD.getCode());
        assertEquals("BRL", Currency.BRL.getCode());
        assertEquals("EUR", Currency.EUR.getCode());
        assertEquals("GBP", Currency.GBP.getCode());
    }
}