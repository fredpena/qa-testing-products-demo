package com.example.qatesting.product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService - Pruebas Unitarias")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private ProductRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new ProductRequest("Laptop Dell", new BigDecimal("999.99"), 10);
    }

    @Nested
    @DisplayName("Detección de bajo inventario")
    class LowStockDetectionTests {

        @Test
        @DisplayName("Debe detectar bajo inventario cuando el stock es menor a 5")
        void shouldDetectLowStockWhenStockIsLessThanFive() {
            Product product = new Product("Teclado Mecánico", new BigDecimal("150.00"), 3);

            assertThat(product.isLowStock())
                    .as("El producto con stock=3 debería tener bajo inventario")
                    .isTrue();
        }

        @Test
        @DisplayName("Debe detectar bajo inventario cuando el stock es exactamente 4")
        void shouldDetectLowStockWhenStockIsExactlyFour() {
            Product product = new Product("Mouse Inalámbrico", new BigDecimal("45.00"), 4);

            assertThat(product.isLowStock()).isTrue();
        }

        @Test
        @DisplayName("NO debe detectar bajo inventario cuando el stock es exactamente 5")
        void shouldNotDetectLowStockWhenStockIsExactlyFive() {
            Product product = new Product("Monitor 4K", new BigDecimal("350.00"), 5);

            assertThat(product.isLowStock())
                    .as("Stock=5 NO es bajo inventario, la condición es stock < 5")
                    .isFalse();
        }

        @Test
        @DisplayName("NO debe detectar bajo inventario cuando el stock es mayor a 5")
        void shouldNotDetectLowStockWhenStockIsGreaterThanFive() {
            Product product = new Product("Laptop Dell", new BigDecimal("999.99"), 50);

            assertThat(product.isLowStock()).isFalse();
        }

        @Test
        @DisplayName("Debe detectar bajo inventario cuando el stock es 0")
        void shouldDetectLowStockWhenStockIsZero() {
            Product product = new Product("Auriculares", new BigDecimal("80.00"), 0);

            assertThat(product.isLowStock()).isTrue();
        }

        @Test
        @DisplayName("Debe retornar productos con bajo inventario desde el servicio")
        void shouldReturnLowStockProductsFromService() {
            Product lowStock1 = new Product("Teclado", new BigDecimal("80.00"), 2);
            Product lowStock2 = new Product("Mouse", new BigDecimal("30.00"), 0);

            when(productRepository.findByStockLessThan(5)).thenReturn(List.of(lowStock1, lowStock2));

            List<Product> result = productService.findLowStockProducts();

            assertThat(result).hasSize(2);
            assertThat(result).allMatch(Product::isLowStock);
            verify(productRepository, times(1)).findByStockLessThan(5);
        }
    }

    @Nested
    @DisplayName("Validación del nombre del producto")
    class ProductNameValidationTests {

        @Test
        @DisplayName("Debe lanzar excepción cuando el nombre es nulo")
        void shouldThrowExceptionWhenNameIsNull() {
            ProductRequest request = new ProductRequest(null, new BigDecimal("100.00"), 10);

            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("nombre");
        }

        @Test
        @DisplayName("Debe lanzar excepción cuando el nombre está vacío")
        void shouldThrowExceptionWhenNameIsEmpty() {
            ProductRequest request = new ProductRequest("", new BigDecimal("100.00"), 10);

            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("nombre");
        }

        @Test
        @DisplayName("Debe lanzar excepción cuando el nombre solo tiene espacios")
        void shouldThrowExceptionWhenNameIsBlank() {
            ProductRequest request = new ProductRequest("   ", new BigDecimal("100.00"), 10);

            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("nombre");
        }

        @Test
        @DisplayName("Debe trimear los espacios del nombre al crear el producto")
        void shouldTrimNameWhenCreatingProduct() {
            ProductRequest request = new ProductRequest("  Laptop Dell  ", new BigDecimal("999.99"), 10);
            Product savedProduct = new Product("Laptop Dell", new BigDecimal("999.99"), 10);
            savedProduct.setId(1L);
            when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

            Product result = productService.createProduct(request);

            assertThat(result.getName()).isEqualTo("Laptop Dell");
        }
    }

    @Nested
    @DisplayName("Validación del precio del producto")
    class ProductPriceValidationTests {

        @Test
        @DisplayName("Debe lanzar excepción cuando el precio es negativo")
        void shouldThrowExceptionWhenPriceIsNegative() {
            ProductRequest request = new ProductRequest("Laptop", new BigDecimal("-1.00"), 10);

            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("precio");

            assertThatThrownBy(() -> productService.createProduct(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("El request no puede ser nulo");
        }

        @Test
        @DisplayName("Debe lanzar excepción cuando el precio es nulo")
        void shouldThrowExceptionWhenPriceIsNull() {
            ProductRequest request = new ProductRequest("Laptop", null, 10);

            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("precio");
        }

        @Test
        @DisplayName("Debe permitir precio igual a 0")
        void shouldAllowZeroPrice() {
            ProductRequest request = new ProductRequest("Muestra Gratis", BigDecimal.ZERO, 5);
            Product savedProduct = new Product("Muestra Gratis", BigDecimal.ZERO, 5);
            savedProduct.setId(1L);
            when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

            Product result = productService.createProduct(request);

            assertThat(result.getPrice()).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("Validación del stock del producto")
    class ProductStockValidationTests {

        @Test
        @DisplayName("Debe lanzar excepción cuando el stock es negativo")
        void shouldThrowExceptionWhenStockIsNegative() {
            ProductRequest request = new ProductRequest("Laptop", new BigDecimal("999.99"), -1);

            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("stock");
        }

        @Test
        @DisplayName("Debe lanzar excepción cuando el stock es nulo")
        void shouldThrowExceptionWhenStockIsNull() {
            ProductRequest request = new ProductRequest("Laptop", new BigDecimal("999.99"), null);

            assertThatThrownBy(() -> productService.createProduct(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("stock");
        }

        @Test
        @DisplayName("Debe permitir stock igual a 0")
        void shouldAllowZeroStock() {
            ProductRequest request = new ProductRequest("Laptop Agotada", new BigDecimal("999.99"), 0);
            Product savedProduct = new Product("Laptop Agotada", new BigDecimal("999.99"), 0);
            savedProduct.setId(1L);
            when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

            Product result = productService.createProduct(request);

            assertThat(result.getStock()).isZero();
        }
    }

    @Nested
    @DisplayName("Creación exitosa de productos")
    class ProductCreationSuccessTests {

        @Test
        @DisplayName("Debe crear un producto válido correctamente")
        void shouldCreateValidProduct() {
            Product savedProduct = new Product("Laptop Dell", new BigDecimal("999.99"), 10);
            savedProduct.setId(1L);
            when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

            Product result = productService.createProduct(validRequest);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("Laptop Dell");
            assertThat(result.getPrice()).isEqualByComparingTo("999.99");
            assertThat(result.getStock()).isEqualTo(10);
            assertThat(result.isLowStock()).isFalse();
            verify(productRepository, times(1)).save(any(Product.class));
        }

        @Test
        @DisplayName("Debe encontrar un producto por ID")
        void shouldFindProductById() {
            Product existingProduct = new Product("Monitor 4K", new BigDecimal("350.00"), 8);
            existingProduct.setId(1L);
            when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));

            Product result = productService.findById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("Monitor 4K");
        }

        @Test
        @DisplayName("Debe lanzar excepción cuando el producto no existe")
        void shouldThrowExceptionWhenProductNotFound() {
            when(productRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.findById(999L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("999");
        }
    }
}
