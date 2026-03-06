package com.jdriven.shoprr.infra.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jdriven.shoprr.TestcontainersConfiguration;
import com.jdriven.shoprr.domain.model.Category;
import java.util.UUID;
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
class PostgresCategoryRepositoryTest {

    @Autowired
    private PostgresCategoryRepository repository;

    @Test
    void saveAndFindById() {
        var category = new Category(UUID.randomUUID(), "Electronics");
        repository.save(category);

        var found = repository.findById(category.id().toString());

        assertTrue(found.isPresent());
        assertEquals(category.id(), found.get().id());
        assertEquals(category.name(), found.get().name());
    }

    @Test
    void saveAndFindByName() {
        var category = new Category(UUID.randomUUID(), "Books");
        repository.save(category);

        var found = repository.findByName("Books");

        assertTrue(found.isPresent());
        assertEquals(category.id(), found.get().id());
        assertEquals("Books", found.get().name());
    }

    @Test
    void findByIdReturnsEmptyWhenNotFound() {
        var result = repository.findById(UUID.randomUUID().toString());

        assertFalse(result.isPresent());
    }

    @Test
    void findByNameReturnsEmptyWhenNotFound() {
        var result = repository.findByName("Nonexistent");

        assertFalse(result.isPresent());
    }

    @Test
    void findAllReturnsAllCategories() {
        repository.save(new Category(UUID.randomUUID(), "Toys"));
        repository.save(new Category(UUID.randomUUID(), "Sports"));

        var all = repository.findAll();

        assertTrue(all.size() >= 2);
        assertTrue(all.stream().anyMatch(c -> c.name().equals("Toys")));
        assertTrue(all.stream().anyMatch(c -> c.name().equals("Sports")));
    }

    @Test
    void saveUpdatesExistingCategory() {
        var id = UUID.randomUUID();
        repository.save(new Category(id, "Old Name"));
        repository.save(new Category(id, "New Name"));

        var found = repository.findById(id.toString());

        assertTrue(found.isPresent());
        assertEquals("New Name", found.get().name());
    }
}
