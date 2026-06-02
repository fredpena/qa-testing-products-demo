package com.example.qatesting.product;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("ProductController - Pruebas de Capa Web")
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    private Product buildProduct(Long id, String name, BigDecimal price, int stock) {
        Product product = new Product(name, price, stock);
        product.setId(id);
        return product;
    }

    @Nested
    @DisplayName("GET /api/products")
    class FindAllTests {

        @Test
        @DisplayName("Debe retornar 200 con lista vacía cuando no hay productos")
        void shouldReturn200WithEmptyList() throws Exception {
            when(productService.findAll()).thenReturn(List.of());

            mockMvc.perform(get("/api/products")).andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON)).andExpect(jsonPath("$").isArray()).andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @DisplayName("Debe retornar 200 con los productos existentes")
        void shouldReturn200WithProductList() throws Exception {
            Product p1 = buildProduct(1L, "Laptop", new BigDecimal("999.99"), 10);
            Product p2 = buildProduct(2L, "Mouse", new BigDecimal("29.99"), 2);
            when(productService.findAll()).thenReturn(List.of(p1, p2));

            mockMvc.perform(get("/api/products")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$[0].name").value("Laptop")).andExpect(jsonPath("$[0].lowStock").value(false)).andExpect(jsonPath("$[1].name").value("Mouse")).andExpect(jsonPath("$[1].lowStock").value(true));
        }
    }

    @Nested
    @DisplayName("GET /api/products/{id}")
    class FindByIdTests {

        @Test
        @DisplayName("Debe retornar 200 con el producto cuando existe")
        void shouldReturn200WhenProductExists() throws Exception {
            Product product = buildProduct(1L, "Laptop", new BigDecimal("999.99"), 10);
            when(productService.findById(1L)).thenReturn(product);

            mockMvc.perform(get("/api/products/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1)).andExpect(jsonPath("$.name").value("Laptop")).andExpect(jsonPath("$.price").value(999.99)).andExpect(jsonPath("$.stock").value(10)).andExpect(jsonPath("$.lowStock").value(false));
        }

        @Test
        @DisplayName("Debe retornar 404 cuando el producto no existe")
        void shouldReturn404WhenProductNotFound() throws Exception {
            when(productService.findById(99L)).thenThrow(new IllegalArgumentException("Producto no encontrado con ID: 99"));

            mockMvc.perform(get("/api/products/99")).andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/products/low-stock")
    class LowStockTests {

        @Test
        @DisplayName("Debe retornar 200 con productos de bajo inventario")
        void shouldReturn200WithLowStockProducts() throws Exception {
            Product p1 = buildProduct(1L, "Mouse", new BigDecimal("29.99"), 2);
            Product p2 = buildProduct(2L, "Cable USB", new BigDecimal("9.99"), 0);
            when(productService.findLowStockProducts()).thenReturn(List.of(p1, p2));

            mockMvc.perform(get("/api/products/low-stock")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$[0].lowStock").value(true)).andExpect(jsonPath("$[1].lowStock").value(true));
        }

        @Test
        @DisplayName("Debe retornar 200 con lista vacía si no hay bajo inventario")
        void shouldReturn200WithEmptyListWhenNoLowStock() throws Exception {
            when(productService.findLowStockProducts()).thenReturn(List.of());

            mockMvc.perform(get("/api/products/low-stock")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        }
    }

    @Nested
    @DisplayName("POST /api/products")
    class CreateProductTests {

        @Test
        @DisplayName("Debe retornar 201 al crear un producto válido")
        void shouldReturn201WhenCreatingValidProduct() throws Exception {
            ProductRequest request = new ProductRequest("Laptop", new BigDecimal("999.99"), 10);
            Product saved = buildProduct(1L, "Laptop", new BigDecimal("999.99"), 10);
            when(productService.createProduct(any(ProductRequest.class))).thenReturn(saved);

            mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1)).andExpect(jsonPath("$.name").value("Laptop")).andExpect(jsonPath("$.price").value(999.99)).andExpect(jsonPath("$.stock").value(10));
        }

        @Test
        @DisplayName("Debe retornar 400 cuando el nombre está vacío")
        void shouldReturn400WhenNameIsBlank() throws Exception {
            ProductRequest request = new ProductRequest("", new BigDecimal("999.99"), 10);

            mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Debe retornar 400 cuando el precio es nulo")
        void shouldReturn400WhenPriceIsNull() throws Exception {
            ProductRequest request = new ProductRequest("Laptop", null, 10);

            mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Debe retornar 400 cuando el stock es negativo")
        void shouldReturn400WhenStockIsNegative() throws Exception {
            ProductRequest request = new ProductRequest("Laptop", new BigDecimal("999.99"), -1);

            mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isBadRequest());
        }
    }
}
