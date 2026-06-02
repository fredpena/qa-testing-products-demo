package com.example.qatesting.product;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("ProductController - Pruebas de Integración HTTP")
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ProductControllerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18.1")
            .withDatabaseName("testcontainers_db")
            .withUsername("tc_user")
            .withPassword("tc_password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Nested
    @DisplayName("GET /api/products")
    class FindAllTests {

        @Test
        @DisplayName("Debe retornar 200 con lista vacía")
        void shouldReturn200WithEmptyList() throws Exception {
            mockMvc.perform(get("/api/products"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @DisplayName("Debe retornar 200 con los productos guardados en BD")
        void shouldReturn200WithSavedProducts() throws Exception {
            productRepository.save(new Product("Laptop", new BigDecimal("999.99"), 10));
            productRepository.save(new Product("Mouse", new BigDecimal("29.99"), 3));

            mockMvc.perform(get("/api/products"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2));
        }
    }

    @Nested
    @DisplayName("GET /api/products/{id}")
    class FindByIdTests {

        @Test
        @DisplayName("Debe retornar 200 con el producto cuando existe")
        void shouldReturn200WhenProductExists() throws Exception {
            Product saved = productRepository.save(new Product("Laptop", new BigDecimal("999.99"), 10));

            mockMvc.perform(get("/api/products/{id}", saved.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(saved.getId()))
                    .andExpect(jsonPath("$.name").value("Laptop"))
                    .andExpect(jsonPath("$.price").value(999.99))
                    .andExpect(jsonPath("$.stock").value(10))
                    .andExpect(jsonPath("$.lowStock").value(false));
        }

        @Test
        @DisplayName("Debe retornar 404 cuando el producto no existe")
        void shouldReturn404WhenProductNotFound() throws Exception {
            mockMvc.perform(get("/api/products/9999"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/products/low-stock")
    class LowStockTests {

        @Test
        @DisplayName("Debe retornar solo productos con stock menor a 5")
        void shouldReturnOnlyLowStockProducts() throws Exception {
            productRepository.save(new Product("Mouse", new BigDecimal("29.99"), 2));
            productRepository.save(new Product("Laptop", new BigDecimal("999.99"), 15));

            mockMvc.perform(get("/api/products/low-stock"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].name").value("Mouse"))
                    .andExpect(jsonPath("$[0].lowStock").value(true));
        }

        @Test
        @DisplayName("Debe retornar lista vacía cuando no hay bajo inventario")
        void shouldReturnEmptyListWhenNoLowStock() throws Exception {
            productRepository.save(new Product("Laptop", new BigDecimal("999.99"), 10));

            mockMvc.perform(get("/api/products/low-stock"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }

    @Nested
    @DisplayName("POST /api/products")
    class CreateProductTests {

        @Test
        @DisplayName("Debe crear producto y retornar 201 con los datos guardados")
        void shouldCreateProductAndReturn201() throws Exception {
            ProductRequest request = new ProductRequest("Teclado", new BigDecimal("149.99"), 20);

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.name").value("Teclado"))
                    .andExpect(jsonPath("$.price").value(149.99))
                    .andExpect(jsonPath("$.stock").value(20))
                    .andExpect(jsonPath("$.lowStock").value(false));
        }

        @Test
        @DisplayName("Debe marcar lowStock=true cuando stock es menor a 5")
        void shouldMarkLowStockWhenStockBelow5() throws Exception {
            ProductRequest request = new ProductRequest("Cable USB", new BigDecimal("9.99"), 3);

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.lowStock").value(true));
        }

        @Test
        @DisplayName("Debe retornar 400 cuando el nombre está vacío")
        void shouldReturn400WhenNameIsBlank() throws Exception {
            ProductRequest request = new ProductRequest("", new BigDecimal("149.99"), 20);

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Debe retornar 400 cuando el precio es nulo")
        void shouldReturn400WhenPriceIsNull() throws Exception {
            ProductRequest request = new ProductRequest("Teclado", null, 20);

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }
}
