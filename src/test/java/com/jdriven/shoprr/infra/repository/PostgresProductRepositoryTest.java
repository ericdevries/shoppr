package com.jdriven.shoprr.infra.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jdriven.shoprr.TestcontainersConfiguration;
import com.jdriven.shoprr.domain.model.Category;
import com.jdriven.shoprr.domain.model.Price;
import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductAttribute;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.model.ProductName;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PostgresProductRepositoryTest {

    @Autowired
    private PostgresProductRepository productRepository;

    @Autowired
    private PostgresCategoryRepository categoryRepository;

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category(UUID.randomUUID(), "Electronics");
        categoryRepository.save(category);
    }

    private Product aProduct() {
        return Product.create(
            new ProductId(UUID.randomUUID()),
            new ProductName("Laptop"),
            category,
            new Price(new BigDecimal("999.99")),
            List.of()
        );
    }

    @Test
    void saveAndFindById() {
        var product = aProduct();
        productRepository.save(product);

        var found = productRepository.findById(product.getId().id().toString());

        assertTrue(found.isPresent());
        assertEquals(product.getId(), found.get().getId());
        assertEquals(product.getName(), found.get().getName());
        assertEquals(product.getCategory().id(), found.get().getCategory().id());
        assertEquals(0, product.getPrice().price().compareTo(found.get().getPrice().price()));
    }

    @Test
    void findByIdReturnsEmptyWhenNotFound() {
        var result = productRepository.findById(UUID.randomUUID().toString());

        assertFalse(result.isPresent());
    }

    @Test
    void saveAndFindAll() {
        productRepository.save(Product.create(
            new ProductId(UUID.randomUUID()), new ProductName("Tablet"), category,
            new Price(new BigDecimal("499.00")), List.of()));
        productRepository.save(Product.create(
            new ProductId(UUID.randomUUID()), new ProductName("Phone"), category,
            new Price(new BigDecimal("799.00")), List.of()));

        var all = productRepository.findAll(null);

        assertTrue(all.size() >= 2);
        assertTrue(all.stream().anyMatch(p -> p.getName().name().equals("Tablet")));
        assertTrue(all.stream().anyMatch(p -> p.getName().name().equals("Phone")));
    }

    @Test
    void saveAndFindAllById() {
        var id1 = new ProductId(UUID.randomUUID());
        var id2 = new ProductId(UUID.randomUUID());
        productRepository.save(Product.create(id1, new ProductName("Mouse"), category,
            new Price(new BigDecimal("29.99")), List.of()));
        productRepository.save(Product.create(id2, new ProductName("Keyboard"), category,
            new Price(new BigDecimal("79.99")), List.of()));

        var found = productRepository.findAllById(List.of(id1, id2));

        assertEquals(2, found.size());
        assertTrue(found.stream().anyMatch(p -> p.getId().equals(id1)));
        assertTrue(found.stream().anyMatch(p -> p.getId().equals(id2)));
    }

    @Test
    void findAllByIdReturnsEmptyForEmptyInput() {
        var result = productRepository.findAllById(List.of());

        assertTrue(result.isEmpty());
    }

    @Test
    void saveWithAttributesPersistsAndRetrievesAttributes() {
        var attributes = List.of(
            new ProductAttribute("color", "silver"),
            new ProductAttribute("weight", "1.5kg")
        );
        var product = Product.create(
            new ProductId(UUID.randomUUID()), new ProductName("Camera"), category,
            new Price(new BigDecimal("349.00")), attributes);
        productRepository.save(product);

        var found = productRepository.findById(product.getId().id().toString());

        assertTrue(found.isPresent());
        var savedAttrs = found.get().getAttributes();
        assertEquals(2, savedAttrs.size());
        assertTrue(savedAttrs.stream().anyMatch(a -> a.name().equals("color") && a.value().equals("silver")));
        assertTrue(savedAttrs.stream().anyMatch(a -> a.name().equals("weight") && a.value().equals("1.5kg")));
    }

    @Test
    void saveUpdatesExistingProduct() {
        var id = new ProductId(UUID.randomUUID());
        productRepository.save(Product.create(id, new ProductName("Old Name"), category,
            new Price(new BigDecimal("100.00")), List.of()));

        var updated = Product.reconstitute(id, new ProductName("New Name"), category,
            new Price(new BigDecimal("150.00")), List.of());
        productRepository.save(updated);

        var found = productRepository.findById(id.id().toString());
        assertTrue(found.isPresent());
        assertEquals("New Name", found.get().getName().name());
        assertEquals(0, new BigDecimal("150.00").compareTo(found.get().getPrice().price()));
    }

    @Test
    void saveReplacesAttributesOnUpdate() {
        var id = new ProductId(UUID.randomUUID());
        productRepository.save(Product.create(id, new ProductName("Monitor"), category,
            new Price(new BigDecimal("300.00")),
            List.of(new ProductAttribute("resolution", "1080p"))));

        var updated = Product.reconstitute(id, new ProductName("Monitor"), category,
            new Price(new BigDecimal("300.00")),
            List.of(new ProductAttribute("resolution", "4K"), new ProductAttribute("size", "27in")));
        productRepository.save(updated);

        var found = productRepository.findById(id.id().toString());
        assertTrue(found.isPresent());
        var attrs = found.get().getAttributes();
        assertEquals(2, attrs.size());
        assertTrue(attrs.stream().anyMatch(a -> a.name().equals("resolution") && a.value().equals("4K")));
        assertTrue(attrs.stream().anyMatch(a -> a.name().equals("size") && a.value().equals("27in")));
    }
}
