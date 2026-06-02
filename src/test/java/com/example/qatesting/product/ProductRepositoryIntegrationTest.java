package com.example.qatesting.product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("ProductRepository - Pruebas de Integración")
class ProductRepositoryIntegrationTest {

//    @Container
//    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18.1")
//            .withDatabaseName("qa_test_db")
//            .withUsername("test_user")
//            .withPassword("test_password");
//
//    @DynamicPropertySource
//    static void configureDataSource(DynamicPropertyRegistry registry) {
//        registry.add("spring.datasource.url", postgres::getJdbcUrl);
//        registry.add("spring.datasource.username", postgres::getUsername);
//        registry.add("spring.datasource.password", postgres::getPassword);
//        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
//    }

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void cleanDatabase() {
        productRepository.deleteAll();
        entityManager.flush();
    }

    @Nested
    @DisplayName("Guardar productos")
    class SaveProductTests {

        @Test
        @DisplayName("Debe guardar un producto y asignarle un ID")
        void shouldSaveProductAndAssignId() {
            Product product = new Product("Laptop Dell XPS", new BigDecimal("1299.99"), 15);

            Product saved = productRepository.save(product);

            assertThat(saved.getId()).isNotNull().isPositive();
            assertThat(saved.getName()).isEqualTo("Laptop Dell XPS");
            assertThat(saved.getPrice()).isEqualByComparingTo("1299.99");
            assertThat(saved.getStock()).isEqualTo(15);
        }

        @Test
        @DisplayName("Debe persistir el producto y recuperarlo desde la BD")
        void shouldPersistProductAndRetrieveFromDatabase() {
            Product product = new Product("Monitor Samsung", new BigDecimal("450.00"), 8);

            Product saved = productRepository.save(product);
            entityManager.flush();
            entityManager.clear();

            Optional<Product> retrieved = productRepository.findById(saved.getId());

            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getName()).isEqualTo("Monitor Samsung");
            assertThat(retrieved.get().getPrice()).isEqualByComparingTo("450.00");
        }
    }

    @Nested
    @DisplayName("Consultar productos")
    class FindProductTests {

        @Test
        @DisplayName("Debe encontrar un producto por ID")
        void shouldFindProductById() {
            Product product = entityManager.persistAndFlush(
                    new Product("Teclado Mecánico", new BigDecimal("150.00"), 20));

            Optional<Product> result = productRepository.findById(product.getId());

            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo("Teclado Mecánico");
        }

        @Test
        @DisplayName("Debe retornar Optional vacío cuando el producto no existe")
        void shouldReturnEmptyWhenProductNotFound() {
            Optional<Product> result = productRepository.findById(999L);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Debe retornar todos los productos guardados")
        void shouldReturnAllProducts() {
            entityManager.persistAndFlush(new Product("Producto A", new BigDecimal("100.00"), 10));
            entityManager.persistAndFlush(new Product("Producto B", new BigDecimal("200.00"), 20));
            entityManager.persistAndFlush(new Product("Producto C", new BigDecimal("300.00"), 30));

            List<Product> result = productRepository.findAll();

            assertThat(result).hasSize(3);
        }
    }

    @Nested
    @DisplayName("Consultas de bajo inventario")
    class LowStockQueryTests {

        @Test
        @DisplayName("Debe encontrar productos con stock menor a 5")
        void shouldFindProductsWithLowStock() {
            entityManager.persistAndFlush(new Product("Sin Stock", new BigDecimal("100.00"), 0));
            entityManager.persistAndFlush(new Product("Crítico", new BigDecimal("200.00"), 2));
            entityManager.persistAndFlush(new Product("Bajo", new BigDecimal("300.00"), 4));
            entityManager.persistAndFlush(new Product("Normal", new BigDecimal("400.00"), 5));
            entityManager.persistAndFlush(new Product("Abundante", new BigDecimal("500.00"), 100));

            List<Product> lowStockProducts = productRepository.findByStockLessThan(5);

            assertThat(lowStockProducts).hasSize(3);
            assertThat(lowStockProducts)
                    .extracting(Product::getStock)
                    .allMatch(stock -> stock < 5);
        }

        @Test
        @DisplayName("Debe encontrar productos con bajo inventario usando @Query")
        void shouldFindLowStockProductsWithExplicitQuery() {
            entityManager.persistAndFlush(new Product("Auriculares", new BigDecimal("80.00"), 1));
            entityManager.persistAndFlush(new Product("Webcam", new BigDecimal("90.00"), 3));
            entityManager.persistAndFlush(new Product("Micrófono", new BigDecimal("200.00"), 10));

            List<Product> result = productRepository.findLowStockProducts(5);

            assertThat(result).hasSize(2);
            assertThat(result)
                    .extracting(Product::getName)
                    .containsExactlyInAnyOrder("Auriculares", "Webcam");
        }

        @Test
        @DisplayName("Debe retornar lista vacía si no hay productos con bajo inventario")
        void shouldReturnEmptyListWhenNoLowStockProducts() {
            entityManager.persistAndFlush(new Product("Producto A", new BigDecimal("100.00"), 50));
            entityManager.persistAndFlush(new Product("Producto B", new BigDecimal("200.00"), 100));

            List<Product> result = productRepository.findByStockLessThan(5);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Conteo y existencia")
    class CountAndExistenceTests {

        @Test
        @DisplayName("Debe contar correctamente los productos guardados")
        void shouldCountSavedProducts() {
            entityManager.persistAndFlush(new Product("Producto 1", new BigDecimal("100.00"), 10));
            entityManager.persistAndFlush(new Product("Producto 2", new BigDecimal("200.00"), 20));

            assertThat(productRepository.count()).isEqualTo(2);
        }

        @Test
        @DisplayName("Debe verificar que un producto existe por ID")
        void shouldVerifyProductExistsById() {
            Product product = entityManager.persistAndFlush(
                    new Product("Silla Ergonómica", new BigDecimal("500.00"), 5));

            assertThat(productRepository.existsById(product.getId())).isTrue();
            assertThat(productRepository.existsById(999L)).isFalse();
        }
    }
}
