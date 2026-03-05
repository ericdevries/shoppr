package com.jdriven.shoprr.domain.model;

import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductIdTest {

    @Test
    void createsWithExplicitUuid() {
        var uuid = UUID.randomUUID();
        var id = new ProductId(uuid);
        assertEquals(uuid, id.id());
    }

    @Test
    void createGeneratesUniqueIds() {
        var id1 = ProductId.create();
        var id2 = ProductId.create();
        assertNotEquals(id1, id2);
    }

    @Test
    void rejectsNull() {
        assertThrows(NullPointerException.class, () -> new ProductId(null));
    }

    @Test
    void equalityBasedOnUuid() {
        var uuid = UUID.randomUUID();
        assertEquals(new ProductId(uuid), new ProductId(uuid));
    }
}
