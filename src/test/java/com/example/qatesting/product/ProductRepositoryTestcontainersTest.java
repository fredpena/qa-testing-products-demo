package com.example.qatesting.product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Testcontainers
@Transactional
@DisplayName("ProductRepository - Pruebas con Testcontainers")
class ProductRepositoryTestcontainersTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18.1")
            .withDatabaseName("testcontainers_db")
            .withUsername("tc_user")
            .withPassword("tc_password");

    // El puerto del contenedor es aleatorio; @DynamicPropertySource inyecta
    // la URL real en Spring antes de que el contexto arranque.
    @DynamicPropertySource
    static void configureTestDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Nested
    @DisplayName("Estado del contenedor PostgreSQL")
    class ContainerStateTests {

        @Test
        @DisplayName("El contenedor PostgreSQL debe estar corriendo")
        void containerShouldBeRunning() {
            assertThat(postgres.isRunning()).isTrue();
        }

        @Test
        @DisplayName("Debe tener una URL JDBC válida")
        void shouldHaveValidJdbcUrl() {
            assertThat(postgres.getJdbcUrl())
                    .startsWith("jdbc:postgresql://")
                    .contains("testcontainers_db");
        }
    }

    @Nested
    @DisplayName("Operaciones CRUD con PostgreSQL real")
    class CrudOperationsTests {

        @Test
        @DisplayName("Debe crear y persistir un producto correctamente")
        void shouldCreateAndPersistProduct() {
            ProductRequest request = new ProductRequest("Laptop HP EliteBook", new BigDecimal("1500.00"), 20);

            Product created = productService.createProduct(request);

            assertThat(created.getId()).isNotNull();
            assertThat(created.getName()).isEqualTo("Laptop HP EliteBook");
            assertThat(created.getPrice()).isEqualByComparingTo("1500.00");
            assertThat(created.getStock()).isEqualTo(20);
        }

        @Test
        @DisplayName("Debe recuperar el producto guardado desde la base de datos")
        void shouldRetrieveSavedProductFromDatabase() {
            ProductRequest request = new ProductRequest("Silla Gaming", new BigDecimal("350.00"), 8);
            Product created = productService.createProduct(request);

            Product retrieved = productService.findById(created.getId());

            assertThat(retrieved.getId()).isEqualTo(created.getId());
            assertThat(retrieved.getName()).isEqualTo("Silla Gaming");
        }

        @Test
        @DisplayName("Debe retornar todos los productos guardados")
        void shouldReturnAllSavedProducts() {
            productService.createProduct(new ProductRequest("Producto X", new BigDecimal("10.00"), 5));
            productService.createProduct(new ProductRequest("Producto Y", new BigDecimal("20.00"), 10));
            productService.createProduct(new ProductRequest("Producto Z", new BigDecimal("30.00"), 15));

            assertThat(productService.findAll()).hasSize(3);
        }
    }

    @Nested
    @DisplayName("Consultas de productos con bajo inventario")
    class LowStockTests {

        @Test
        @DisplayName("Debe identificar correctamente los productos con bajo inventario")
        void shouldIdentifyLowStockProducts() {
            productService.createProduct(new ProductRequest("Agotado",  new BigDecimal("50.00"),  0));
            productService.createProduct(new ProductRequest("Crítico",  new BigDecimal("100.00"), 2));
            productService.createProduct(new ProductRequest("Bajo",     new BigDecimal("150.00"), 4));
            productService.createProduct(new ProductRequest("Límite",   new BigDecimal("200.00"), 5));
            productService.createProduct(new ProductRequest("Normal",   new BigDecimal("250.00"), 50));

            List<Product> lowStockProducts = productService.findLowStockProducts();

            assertThat(lowStockProducts).hasSize(3);
            assertThat(lowStockProducts).extracting(Product::getStock).allMatch(s -> s < 5);
            assertThat(lowStockProducts).extracting(Product::getName)
                    .containsExactlyInAnyOrder("Agotado", "Crítico", "Bajo");
        }

        @Test
        @DisplayName("Debe retornar lista vacía cuando todos tienen stock suficiente")
        void shouldReturnEmptyListWhenNoLowStockProducts() {
            productService.createProduct(new ProductRequest("Producto A", new BigDecimal("100.00"), 10));
            productService.createProduct(new ProductRequest("Producto B", new BigDecimal("200.00"), 20));

            assertThat(productService.findLowStockProducts()).isEmpty();
        }

        @Test
        @DisplayName("isLowStock() debe ser consistente con la consulta del repositorio")
        void isLowStockShouldBeConsistentWithRepositoryQuery() {
            productService.createProduct(new ProductRequest("Stock 4", new BigDecimal("100.00"), 4));
            productService.createProduct(new ProductRequest("Stock 5", new BigDecimal("200.00"), 5));

            long byMethod = productService.findAll().stream().filter(Product::isLowStock).count();
            int byQuery  = productService.findLowStockProducts().size();

            assertThat(byQuery).isEqualTo((int) byMethod);
        }
    }

    @Nested
    @DisplayName("Validaciones de negocio con base de datos real")
    class BusinessValidationTests {

        @Test
        @DisplayName("Debe rechazar un producto con nombre vacío")
        void shouldRejectProductWithEmptyName() {
            assertThatThrownBy(() -> productService.createProduct(
                    new ProductRequest("", new BigDecimal("100.00"), 10)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("nombre");

            assertThat(productRepository.count()).isZero();
        }

        @Test
        @DisplayName("Debe rechazar un producto con precio negativo")
        void shouldRejectProductWithNegativePrice() {
            assertThatThrownBy(() -> productService.createProduct(
                    new ProductRequest("Laptop", new BigDecimal("-100.00"), 10)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("precio");

            assertThat(productRepository.count()).isZero();
        }

        @Test
        @DisplayName("Debe rechazar un producto con stock negativo")
        void shouldRejectProductWithNegativeStock() {
            assertThatThrownBy(() -> productService.createProduct(
                    new ProductRequest("Laptop", new BigDecimal("999.99"), -5)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("stock");

            assertThat(productRepository.count()).isZero();
        }

        @Test
        @DisplayName("Debe lanzar excepción al buscar un producto que no existe")
        void shouldThrowExceptionWhenProductNotFound() {
            assertThatThrownBy(() -> productService.findById(9999L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("9999");
        }
    }

    @Nested
    @DisplayName("Aislamiento entre tests")
    class TestIsolationTests {

        @Test
        @DisplayName("Primer test: guardar un producto")
        void firstTest_ShouldSaveProduct() {
            productService.createProduct(new ProductRequest("Producto Temporal", new BigDecimal("100.00"), 5));

            assertThat(productRepository.count()).isEqualTo(1);
        }

        @Test
        @DisplayName("Segundo test: la BD debe estar limpia gracias al @BeforeEach")
        void secondTest_DatabaseShouldBeClean() {
            assertThat(productRepository.count()).isZero();
        }
    }
}
