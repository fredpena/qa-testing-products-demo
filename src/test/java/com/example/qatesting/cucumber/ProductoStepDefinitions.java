package com.example.qatesting.cucumber;

import com.example.qatesting.product.Product;
import com.example.qatesting.product.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class ProductoStepDefinitions {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductService productService;

    private String requestJson;
    private MvcResult resultado;

    @Before
    public void reiniciarEstado() {
        Mockito.reset(productService);
        requestJson = null;
        resultado = null;
    }

    // ── Dado (Given) ──────────────────────────────────────────────────────────

    @Dado("que tengo los datos de un producto válido con nombre {string}, precio {string} y stock {int}")
    public void tengoProductoValido(String nombre, String precio, int stock) throws Exception {
        Product productoGuardado = new Product(nombre, new BigDecimal(precio), stock);
        productoGuardado.setId(1L);
        when(productService.createProduct(any())).thenReturn(productoGuardado);

        Map<String, Object> datos = new HashMap<>();
        datos.put("name", nombre);
        datos.put("price", new BigDecimal(precio));
        datos.put("stock", stock);
        requestJson = objectMapper.writeValueAsString(datos);
    }

    @Dado("que tengo los datos de un producto con nombre vacío, precio {string} y stock {int}")
    public void tengoProductoConNombreVacio(String precio, int stock) throws Exception {
        Map<String, Object> datos = new HashMap<>();
        datos.put("name", "");
        datos.put("price", new BigDecimal(precio));
        datos.put("stock", stock);
        requestJson = objectMapper.writeValueAsString(datos);
    }

    @Dado("que tengo los datos de un producto con nombre {string}, precio {string} y stock {int}")
    public void tengoProductoConDatos(String nombre, String precio, int stock) throws Exception {
        Map<String, Object> datos = new HashMap<>();
        datos.put("name", nombre);
        datos.put("price", new BigDecimal(precio));
        datos.put("stock", stock);
        requestJson = objectMapper.writeValueAsString(datos);
    }

    @Dado("que existen {int} productos registrados en el sistema")
    public void existenProductosRegistrados(int cantidad) {
        List<Product> productos = IntStream.range(0, cantidad)
                .mapToObj(i -> {
                    Product p = new Product("Producto " + (i + 1), new BigDecimal("100.00"), 10 + i);
                    p.setId((long) (i + 1));
                    return p;
                })
                .toList();
        when(productService.findAll()).thenReturn(productos);
    }

    @Dado("que existe un producto con ID {long}, nombre {string}, precio {string} y stock {int}")
    public void existeProductoPorId(Long id, String nombre, String precio, int stock) {
        Product producto = new Product(nombre, new BigDecimal(precio), stock);
        producto.setId(id);
        when(productService.findById(id)).thenReturn(producto);
    }

    @Dado("que no existe ningún producto con ID {long}")
    public void noExisteProducto(Long id) {
        when(productService.findById(id))
                .thenThrow(new IllegalArgumentException("Producto no encontrado con ID: " + id));
    }

    @Dado("que existen productos con bajo inventario en el sistema")
    public void existenProductosConBajoInventario() {
        List<Product> bajoStock = List.of(
                new Product("Mouse", new BigDecimal("29.99"), 2),
                new Product("Cable USB", new BigDecimal("9.99"), 0)
        );
        when(productService.findLowStockProducts()).thenReturn(bajoStock);
    }

    // ── Cuando (When) ─────────────────────────────────────────────────────────

    @Cuando("envío la solicitud para crear el producto")
    public void envioSolicitudCrearProducto() throws Exception {
        resultado = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andReturn();
    }

    @Cuando("solicito la lista de todos los productos")
    public void solicitoTodosLosProductos() throws Exception {
        resultado = mockMvc.perform(get("/api/products")).andReturn();
    }

    @Cuando("solicito el producto con ID {long}")
    public void solicitoProductoPorId(Long id) throws Exception {
        resultado = mockMvc.perform(get("/api/products/{id}", id)).andReturn();
    }

    @Cuando("solicito los productos con bajo stock")
    public void solicitoProductosBajoStock() throws Exception {
        resultado = mockMvc.perform(get("/api/products/low-stock")).andReturn();
    }

    // ── Entonces / Y (Then / And) ─────────────────────────────────────────────

    @Entonces("el sistema responde con estado {int}")
    public void sistemaRespondeConEstado(int estadoEsperado) {
        assertThat(resultado.getResponse().getStatus()).isEqualTo(estadoEsperado);
    }

    @Y("el producto creado tiene nombre {string}")
    public void productoCreadoConNombre(String nombre) throws Exception {
        String json = resultado.getResponse().getContentAsString();
        assertThat(objectMapper.readTree(json).get("name").asText()).isEqualTo(nombre);
    }

    @Y("el producto creado tiene precio {string}")
    public void productoCreadoConPrecio(String precio) throws Exception {
        String json = resultado.getResponse().getContentAsString();
        BigDecimal precioRespuesta = new BigDecimal(objectMapper.readTree(json).get("price").asText());
        assertThat(precioRespuesta).isEqualByComparingTo(new BigDecimal(precio));
    }

    @Y("el producto creado tiene stock {int}")
    public void productoCreadoConStock(int stock) throws Exception {
        String json = resultado.getResponse().getContentAsString();
        assertThat(objectMapper.readTree(json).get("stock").asInt()).isEqualTo(stock);
    }

    @Y("el indicador de bajo inventario es {word}")
    public void indicadorDeBajoInventario(String esperado) throws Exception {
        String json = resultado.getResponse().getContentAsString();
        assertThat(objectMapper.readTree(json).get("lowStock").asBoolean())
                .isEqualTo(Boolean.parseBoolean(esperado));
    }

    @Y("la respuesta contiene {int} productos")
    public void respuestaContieneProductos(int cantidad) throws Exception {
        String json = resultado.getResponse().getContentAsString();
        assertThat(objectMapper.readTree(json).size()).isEqualTo(cantidad);
    }

    @Y("el producto retornado tiene nombre {string}")
    public void productoRetornadoConNombre(String nombre) throws Exception {
        String json = resultado.getResponse().getContentAsString();
        assertThat(objectMapper.readTree(json).get("name").asText()).isEqualTo(nombre);
    }

    @Y("todos los productos en la respuesta tienen stock menor a {int}")
    public void todosProductosTienenStockMenorA(int limite) throws Exception {
        String json = resultado.getResponse().getContentAsString();
        objectMapper.readTree(json).forEach(nodo ->
                assertThat(nodo.get("stock").asInt()).isLessThan(limite)
        );
    }
}
