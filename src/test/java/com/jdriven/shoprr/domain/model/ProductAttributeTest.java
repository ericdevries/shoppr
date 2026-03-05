package com.jdriven.shoprr.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductAttributeTest {

    @Test
    void createsWithValidFields() {
        var attr = new ProductAttribute("color", "red");
        assertEquals("color", attr.name());
        assertEquals("red", attr.value());
    }

    @Test
    void rejectsNullName() {
        assertThrows(IllegalArgumentException.class, () -> new ProductAttribute(null, "red"));
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new ProductAttribute("  ", "red"));
    }

    @Test
    void rejectsNullValue() {
        assertThrows(IllegalArgumentException.class, () -> new ProductAttribute("color", null));
    }

    @Test
    void rejectsBlankValue() {
        assertThrows(IllegalArgumentException.class, () -> new ProductAttribute("color", "  "));
    }

    @Test
    void equalityBasedOnFields() {
        assertEquals(new ProductAttribute("color", "red"), new ProductAttribute("color", "red"));
    }
}
