package com.jdriven.shoprr.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PriceTest {

    @Test
    void createsWithPositiveValue() {
        var price = new Price(new BigDecimal("9.99"));
        assertEquals(new BigDecimal("9.99"), price.price());
    }

    @Test
    void createsWithZero() {
        var price = new Price(BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, price.price());
    }

    @Test
    void rejectsNull() {
        assertThrows(NullPointerException.class, () -> new Price(null));
    }

    @Test
    void rejectsNegativeValue() {
        assertThrows(IllegalArgumentException.class, () -> new Price(new BigDecimal("-0.01")));
    }

    @Test
    void equalityBasedOnValue() {
        assertEquals(new Price(new BigDecimal("5.00")), new Price(new BigDecimal("5.00")));
    }
}
