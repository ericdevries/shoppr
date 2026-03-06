package com.jdriven.shoprr.infra.search;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jdriven.shoprr.domain.model.Category;
import com.jdriven.shoprr.domain.model.Price;
import com.jdriven.shoprr.domain.model.Product;
import com.jdriven.shoprr.domain.model.ProductAttribute;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.model.ProductName;
import com.jdriven.shoprr.domain.port.out.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElasticProductAdapterTest {

    @Mock ElasticProductSearchRepository elasticRepo;
    @Mock ProductRepository productRepository;

    ElasticProductAdapter adapter;

    private static final UUID PRODUCT_UUID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID CATEGORY_UUID = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @BeforeEach
    void setUp() {
        adapter = new ElasticProductAdapter(elasticRepo, productRepository);
    }

    private Product testProduct() {
        return Product.reconstitute(
            new ProductId(PRODUCT_UUID),
            new ProductName("Sony Walkman"),
            new Category(CATEGORY_UUID, "Vintage Hardware"),
            new Price(new BigDecimal("95.90")),
            List.of(
                new ProductAttribute("Media", "Cassette"),
                new ProductAttribute("Weight", "100g")
            )
        );
    }

    @Test
    void index_savesDocumentWithCorrectFields() {
        var product = testProduct();
        when(productRepository.findById(PRODUCT_UUID.toString())).thenReturn(Optional.of(product));

        adapter.index(new ProductId(PRODUCT_UUID));

        var captor = ArgumentCaptor.forClass(ProductDocument.class);
        verify(elasticRepo).save(captor.capture());
        var doc = captor.getValue();

        assertThat(doc.id()).isEqualTo(PRODUCT_UUID);
        assertThat(doc.name()).isEqualTo("Sony Walkman");
        assertThat(doc.category()).isEqualTo("Vintage Hardware");
        assertThat(doc.categoryId()).isEqualTo(CATEGORY_UUID);
        assertThat(doc.price()).isEqualByComparingTo(new BigDecimal("95.90"));
        assertThat(doc.attributes()).hasSize(2);
        assertThat(doc.attributes().getFirst().name()).isEqualTo("Media");
        assertThat(doc.attributes().getFirst().value()).isEqualTo("Cassette");
    }

    @Test
    void index_buildsSearchableTextFromNameCategoryAndAttributes() {
        var product = testProduct();
        when(productRepository.findById(PRODUCT_UUID.toString())).thenReturn(Optional.of(product));

        adapter.index(new ProductId(PRODUCT_UUID));

        var captor = ArgumentCaptor.forClass(ProductDocument.class);
        verify(elasticRepo).save(captor.capture());
        var searchableText = captor.getValue().searchableText();

        assertThat(searchableText).contains("Sony Walkman");
        assertThat(searchableText).contains("Vintage Hardware");
        assertThat(searchableText).contains("Media");
        assertThat(searchableText).contains("Cassette");
        assertThat(searchableText).contains("Weight");
        assertThat(searchableText).contains("100g");
    }

    @Test
    void index_throwsWhenProductNotFound() {
        when(productRepository.findById(PRODUCT_UUID.toString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.index(new ProductId(PRODUCT_UUID)))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void search_returnsProductsFromRepository() {
        var doc = new ProductDocument(PRODUCT_UUID, "Sony Walkman", "Vintage Hardware",
            CATEGORY_UUID, new BigDecimal("95.90"), List.of(), "Sony Walkman Vintage Hardware");
        var product = testProduct();
        when(elasticRepo.findBySearchableText("walkman")).thenReturn(List.of(doc));
        when(productRepository.findAllById(List.of(new ProductId(PRODUCT_UUID)))).thenReturn(List.of(product));

        var result = adapter.search("walkman");

        assertThat(result).containsExactly(product);
    }

    @Test
    void search_returnsEmptyListWhenNoResults() {
        when(elasticRepo.findBySearchableText("nomatch")).thenReturn(List.of());

        var result = adapter.search("nomatch");

        assertThat(result).isEmpty();
        verify(productRepository, never()).findAllById(any());
    }
}
