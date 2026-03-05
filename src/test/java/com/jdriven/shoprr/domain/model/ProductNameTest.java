package com.jdriven.shoprr.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductNameTest {

    @Test
    void createsWithValidName() {
        var name = new ProductName("Widget");
        assertEquals("Widget", name.name());
    }

    @Test
    void rejectsNull() {
        assertThrows(NullPointerException.class, () -> new ProductName(null));
    }

    @Test
    void rejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> new ProductName("   "));
    }

    @Test
    void rejectsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new ProductName(""));
    }

    @Test
    void equalityBasedOnName() {
        assertEquals(new ProductName("Widget"), new ProductName("Widget"));
    }
}
