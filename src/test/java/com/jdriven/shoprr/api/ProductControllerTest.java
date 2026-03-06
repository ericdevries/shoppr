package com.jdriven.shoprr.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jdriven.shoprr.api.model.Category;
import com.jdriven.shoprr.api.model.Product;
import com.jdriven.shoprr.api.model.ProductAttribute;
import com.jdriven.shoprr.api.model.UpdatePriceRequest;
import com.jdriven.shoprr.application.ProductApplicationService;
import com.jdriven.shoprr.application.ProductQueryService;
import com.jdriven.shoprr.domain.model.Price;
import com.jdriven.shoprr.domain.model.ProductId;
import com.jdriven.shoprr.domain.model.ProductName;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock ProductApplicationService applicationService;
    @Mock ProductQueryService queryService;
    @Mock ProductMapper mapper;

    MockMvc mockMvc;
    ObjectMapper objectMapper = new ObjectMapper();

    private static final UUID PRODUCT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
            .standaloneSetup(new ProductController(applicationService, queryService, mapper))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();
    }

    private Product apiProduct() {
        return new Product()
            .id(PRODUCT_ID)
            .name("Sony Walkman")
            .price(new BigDecimal("95.90"))
            .category(new Category().id(UUID.randomUUID()).name("Vintage Hardware"))
            .attributes(List.of(
                new ProductAttribute("Media", "Cassette"),
                new ProductAttribute("Weight", "100g")
            ));
    }

    private com.jdriven.shoprr.domain.model.Product domainProduct() {
        return com.jdriven.shoprr.domain.model.Product.create(
            new ProductId(PRODUCT_ID),
            new ProductName("Sony Walkman"),
            new com.jdriven.shoprr.domain.model.Category(UUID.randomUUID(), "Vintage Hardware"),
            new Price(new BigDecimal("95.90")),
            List.of()
        );
    }

    @Test
    void createProduct_returns201WithProduct() throws Exception {
        var domain = domainProduct();
        var api = apiProduct();
        when(mapper.toCommand(any())).thenReturn(null);
        when(applicationService.createProduct(any())).thenReturn(domain);
        when(mapper.toApiModel(domain)).thenReturn(api);

        var body = """
            {
              "name": "Sony Walkman",
              "price": 95.90,
              "category": "Vintage Hardware",
              "attributes": []
            }
            """;

        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(PRODUCT_ID.toString()))
            .andExpect(jsonPath("$.name").value("Sony Walkman"));
    }

    @Test
    void createProduct_returns400WhenCategoryNotFound() throws Exception {
        when(mapper.toCommand(any())).thenReturn(null);
        when(applicationService.createProduct(any()))
            .thenThrow(new IllegalArgumentException("Category not found: Unknown"));

        var body = """
            {
              "name": "Sony Walkman",
              "price": 95.90,
              "category": "Unknown",
              "attributes": []
            }
            """;

        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void getProducts_returnsListOfProducts() throws Exception {
        var domain = domainProduct();
        when(queryService.findAll(10)).thenReturn(List.of(domain));
        when(mapper.toApiModel(domain)).thenReturn(apiProduct());

        mockMvc.perform(get("/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(PRODUCT_ID.toString()))
            .andExpect(jsonPath("$[0].name").value("Sony Walkman"));
    }

    @Test
    void getProductById_returnsProduct() throws Exception {
        var domain = domainProduct();
        when(queryService.findById(PRODUCT_ID.toString())).thenReturn(Optional.of(domain));
        when(mapper.toApiModel(domain)).thenReturn(apiProduct());

        mockMvc.perform(get("/products/{id}", PRODUCT_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(PRODUCT_ID.toString()))
            .andExpect(jsonPath("$.name").value("Sony Walkman"));
    }

    @Test
    void getProductById_returns404WhenNotFound() throws Exception {
        when(queryService.findById(PRODUCT_ID.toString())).thenReturn(Optional.empty());

        mockMvc.perform(get("/products/{id}", PRODUCT_ID))
            .andExpect(status().isNotFound());
    }

    @Test
    void searchProducts_returnsMatchingProducts() throws Exception {
        var domain = domainProduct();
        when(queryService.search("walkman")).thenReturn(List.of(domain));
        when(mapper.toApiModel(domain)).thenReturn(apiProduct());

        mockMvc.perform(get("/products/search").param("query", "walkman"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Sony Walkman"));
    }

    @Test
    void updatePrice_returnsUpdatedProduct() throws Exception {
        var domain = domainProduct();
        var api = apiProduct().price(new BigDecimal("79.99"));
        when(queryService.findById(PRODUCT_ID.toString())).thenReturn(Optional.of(domain));
        when(mapper.toApiModel(domain)).thenReturn(api);

        var request = new UpdatePriceRequest().price(new BigDecimal("79.99"));

        mockMvc.perform(put("/products/{id}/price", PRODUCT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.price").value(79.99));
    }

    @Test
    void updatePrice_returns404WhenNotFound() throws Exception {
        when(queryService.findById(PRODUCT_ID.toString())).thenReturn(Optional.empty());

        var request = new UpdatePriceRequest().price(new BigDecimal("79.99"));

        mockMvc.perform(put("/products/{id}/price", PRODUCT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isNotFound());
    }
}
