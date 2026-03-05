package com.jdriven.shoprr.domain.model;

import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    @Test
    void createsWithValidFields() {
        var id = UUID.randomUUID();
        var category = new Category(id, "Electronics");
        assertEquals(id, category.id());
        assertEquals("Electronics", category.name());
    }

    @Test
    void rejectsNullId() {
        assertThrows(NullPointerException.class, () -> new Category(null, "Electronics"));
    }

    @Test
    void rejectsNullName() {
        assertThrows(IllegalArgumentException.class, () -> new Category(UUID.randomUUID(), null));
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Category(UUID.randomUUID(), "   "));
    }

    @Test
    void rejectsEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new Category(UUID.randomUUID(), ""));
    }

    @Test
    void equalityBasedOnFields() {
        var id = UUID.randomUUID();
        assertEquals(new Category(id, "Books"), new Category(id, "Books"));
    }
}
