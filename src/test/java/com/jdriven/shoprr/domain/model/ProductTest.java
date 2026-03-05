package com.jdriven.shoprr.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.jdriven.shoprr.domain.event.PriceUpdatedEvent;
import com.jdriven.shoprr.domain.event.ProductCreatedEvent;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProductTest {

    private static final ProductId ID = new ProductId(UUID.randomUUID());
    private static final ProductName NAME = new ProductName("Widget");
    private static final Category CATEGORY = new Category(UUID.randomUUID(), "Electronics");
    private static final Price PRICE = new Price(new BigDecimal("9.99"));

    @Test
    void createEmitsProductCreatedEvent() {
        var product = Product.create(ID, NAME, CATEGORY, PRICE, List.of());

        assertEquals(1, product.getEvents().size());
        assertInstanceOf(ProductCreatedEvent.class, product.getEvents().getFirst());

        var event = (ProductCreatedEvent) product.getEvents().getFirst();
        assertEquals(ID, event.productId());
        assertNotNull(event.eventTime());
    }

    @Test
    void createStoresFields() {
        var attributes = List.of(new ProductAttribute("color", "blue"));
        var product = Product.create(ID, NAME, CATEGORY, PRICE, attributes);

        assertEquals(ID, product.getId());
        assertEquals(NAME, product.getName());
        assertEquals(CATEGORY, product.getCategory());
        assertEquals(PRICE, product.getPrice());
        assertEquals(attributes, product.getAttributes());
    }

    @Test
    void updatePriceChangesPrice() {
        var product = Product.create(ID, NAME, CATEGORY, PRICE, List.of());
        var newPrice = new Price(new BigDecimal("19.99"));

        product.updatePrice(newPrice);

        assertEquals(newPrice, product.getPrice());
    }

    @Test
    void updatePriceEmitsPriceUpdatedEvent() {
        var product = Product.create(ID, NAME, CATEGORY, PRICE, List.of());
        var newPrice = new Price(new BigDecimal("19.99"));

        product.updatePrice(newPrice);

        assertEquals(2, product.getEvents().size());
        assertInstanceOf(PriceUpdatedEvent.class, product.getEvents().get(1));

        var event = (PriceUpdatedEvent) product.getEvents().get(1);
        assertEquals(ID, event.productId());
        assertEquals(PRICE, event.oldPrice());
        assertEquals(newPrice, event.newPrice());
        assertNotNull(event.eventTime());
    }

    @Test
    void multipleUpdatesPriceAccumulatesEvents() {
        var product = Product.create(ID, NAME, CATEGORY, PRICE, List.of());

        product.updatePrice(new Price(new BigDecimal("15.00")));
        product.updatePrice(new Price(new BigDecimal("20.00")));

        assertEquals(3, product.getEvents().size());
    }
}
