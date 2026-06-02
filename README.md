# QA Testing Products Demo

**Proyecto educativo para la asignatura de Quality Assurance**  
Pontificia Universidad Católica Madre y Maestra (PUCMM)

---

## Tabla de contenidos

1. [Introducción](#1-introducción)
2. [Objetivos de aprendizaje](#2-objetivos-de-aprendizaje)
3. [Requisitos previos](#3-requisitos-previos)
4. [Tecnologías utilizadas](#4-tecnologías-utilizadas)
5. [Estructura del proyecto](#5-estructura-del-proyecto)
6. [Explicación del dominio](#6-explicación-del-dominio)
7. [Instalación paso a paso](#7-instalación-paso-a-paso)
8. [Ejecución del proyecto](#8-ejecución-del-proyecto)
9. [Ejecución de PostgreSQL con Docker Compose](#9-ejecución-de-postgresql-con-docker-compose)
10. [Escenario 1 — Pruebas Unitarias](#10-escenario-1--pruebas-unitarias)
11. [AssertJ — Referencia de aserciones](#11-assertj--referencia-de-aserciones)
12. [Escenario 2 — Pruebas de la Capa Web con MockMvc](#12-escenario-2--pruebas-de-la-capa-web-con-mockmvc)
13. [Escenario 3 — Pruebas de Integración con PostgreSQL](#13-escenario-3--pruebas-de-integración-con-postgresql)
14. [Escenario 4 — Pruebas con Testcontainers](#14-escenario-4--pruebas-con-testcontainers)
15. [Comparación entre los cuatro tipos de pruebas](#15-comparación-entre-los-cuatro-tipos-de-pruebas)
16. [Errores comunes y cómo resolverlos](#16-errores-comunes-y-cómo-resolverlos)
17. [Preguntas para discusión en clase](#17-preguntas-para-discusión-en-clase)
18. [Ejercicios propuestos para estudiantes](#18-ejercicios-propuestos-para-estudiantes)
19. [Retos opcionales](#19-retos-opcionales)
20. [Conclusión](#20-conclusión)

---

## 1. Introducción

Este proyecto fue diseñado para enseñar de forma progresiva los tres niveles de testing más importantes en el desarrollo de software moderno con Java y Spring Boot:

```
Nivel 1: Pruebas Unitarias         → rápidas, sin BD, sin Spring
Nivel 2: Pruebas de Integración    → con Spring y PostgreSQL local
Nivel 3: Pruebas con Testcontainers → PostgreSQL efímero en Docker
```

El dominio es simple: un sistema básico de gestión de productos. Esta simplicidad es intencional para que puedas enfocarte en aprender los conceptos de testing, no en entender el negocio.

> **Analogía del mundo real:** imagina que estás construyendo un sistema de inventario para una tienda. Antes de poner el sistema en producción, necesitas asegurarte de que funciona correctamente. Eso es exactamente lo que haremos con estos tres niveles de pruebas.

---

## 2. Objetivos de aprendizaje

Al finalizar esta práctica, el estudiante será capaz de:

- [ ] Explicar la diferencia entre pruebas unitarias, de integración y con Testcontainers
- [ ] Escribir pruebas unitarias con JUnit 5 y AssertJ usando el patrón Arrange-Act-Assert
- [ ] Usar Mockito para crear objetos simulados (mocks) en pruebas unitarias
- [ ] Configurar Spring Boot para pruebas de integración con PostgreSQL
- [ ] Usar `@DataJpaTest` y `TestEntityManager` para probar repositorios JPA
- [ ] Usar `@SpringBootTest` para pruebas de integración completas
- [ ] Configurar y usar Testcontainers para levantar PostgreSQL en Docker automáticamente
- [ ] Entender el rol de `@DynamicPropertySource` en Testcontainers
- [ ] Usar `MockMvc` para probar la capa HTTP sin levantar un servidor real
- [ ] Distinguir entre `@WebMvcTest` (capa web aislada) y `@SpringBootTest + @AutoConfigureMockMvc` (pila completa)
- [ ] Verificar códigos de estado HTTP y campos JSON con `jsonPath()`
- [ ] Identificar qué tipo de prueba usar en cada situación
- [ ] Reconocer errores comunes en cada tipo de prueba

---

## 3. Requisitos previos

### Software necesario

| Herramienta | Versión mínima | Para qué se usa |
|-------------|---------------|-----------------|
| Java (JDK) | 21+ | Compilar y ejecutar el código |
| Maven | 3.9+ | Gestionar dependencias y ejecutar tests |
| Docker | 24+ | Ejecutar PostgreSQL en contenedores |
| Docker Compose | 2.x | Levantar el entorno de desarrollo |
| Git | 2.x | Clonar el repositorio |

### Verificar instalaciones

```bash
# Verificar Java
java -version
# Debe mostrar: openjdk version "21.x.x" o superior

# Verificar Maven
mvn -version
# Debe mostrar: Apache Maven 3.9.x

# Verificar Docker
docker --version
# Debe mostrar: Docker version 24.x.x o superior

# Verificar Docker Compose
docker compose version
# Debe mostrar: Docker Compose version v2.x.x

# Verificar que Docker está corriendo
docker ps
# Debe mostrar la lista de contenedores (vacía si no hay ninguno)
```

### Conocimientos previos recomendados

- Programación orientada a objetos en Java
- Conceptos básicos de bases de datos relacionales (tablas, consultas SQL)
- Conceptos básicos de REST APIs (GET, POST, JSON)

> Si no tienes experiencia con Docker, no te preocupes. Este documento explica cada comando paso a paso.

---

## 4. Tecnologías utilizadas

### Java y Spring Boot

```
Java 21         → Lenguaje de programación (versión LTS más reciente)
Spring Boot 3.3 → Framework que simplifica la configuración de aplicaciones Java
Spring Data JPA → Abstracción para acceder a bases de datos relacionales
Spring Web      → Para crear APIs REST con @RestController
```

### Testing

```
JUnit 5   → Framework de testing para Java (anotaciones como @Test, @BeforeEach)
AssertJ   → Librería de aserciones fluidas y legibles (assertThat)
Mockito   → Framework para crear objetos simulados (mocks)
```

### Base de datos

```
PostgreSQL     → Base de datos relacional de producción
Hibernate      → ORM (Object-Relational Mapper) que traduce Java a SQL
Docker         → Plataforma de contenedores
Testcontainers → Librería para levantar contenedores en tests
```

### ¿Por qué estas tecnologías?

- **JUnit 5 vs JUnit 4:** JUnit 5 (también llamado JUnit Jupiter) es la versión moderna. Tiene mejores extensiones, `@Nested` para organizar tests, y `@DisplayName` para descripciones legibles.
- **AssertJ vs JUnit assertions:** `assertThat(valor).isEqualTo(x)` es mucho más legible que `assertEquals(x, valor)`. Los mensajes de error también son más descriptivos.
- **Testcontainers vs H2:** H2 es una base de datos en memoria para tests, pero no simula perfectamente PostgreSQL. Testcontainers usa PostgreSQL real, eliminando divergencias.

---

## 5. Estructura del proyecto

```text
qa-testing-products-demo/
├── README.md                              ← Este archivo
├── pom.xml                                ← Dependencias Maven
├── docker-compose.yml                     ← PostgreSQL para desarrollo local
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/example/qatesting/
    │   │       ├── QaTestingApplication.java       ← Punto de entrada de Spring Boot
    │   │       └── product/
    │   │           ├── Product.java                ← Entidad JPA (tabla en BD)
    │   │           ├── ProductRepository.java      ← Acceso a datos
    │   │           ├── ProductService.java         ← Lógica de negocio
    │   │           ├── ProductController.java      ← API REST
    │   │           ├── ProductRequest.java         ← DTO de entrada
    │   │           └── ProductResponse.java        ← DTO de salida
    │   │
    │   └── resources/
    │       ├── application.properties              ← Config principal
    │       └── application-test.properties         ← Config para tests
    │
    └── test/
        └── java/
            └── com/example/qatesting/
                ├── calculator/
                │   └── CalculatorTest.java                        ← Nivel 0: sin mocks ni Spring
                └── product/
                    ├── ProductServiceTest.java                    ← Nivel 1: unitarias con mocks
                    ├── ProductControllerTest.java                 ← Nivel 2: @WebMvcTest (HTTP)
                    ├── ProductRepositoryIntegrationTest.java      ← Nivel 3: @DataJpaTest + BD
                    ├── ProductRepositoryTestcontainersTest.java   ← Nivel 4: Testcontainers
                    └── ProductControllerIntegrationTest.java      ← Nivel 5: HTTP + Testcontainers
```

### ¿Por qué esta estructura?

Spring Boot espera que el código fuente esté en `src/main/java` y los tests en `src/test/java`. Los paquetes deben coincidir para que Spring pueda escanear los componentes correctamente.

La separación en carpetas (`product/`) agrupa todo lo relacionado a un módulo de negocio. Esto se llama **arquitectura por funcionalidad** (feature-based), opuesta a la arquitectura por capa (controller/, service/, repository/).

---

## 6. Explicación del dominio

### El Producto

El sistema maneja un objeto `Product` con cuatro atributos:

| Atributo | Tipo | Descripción |
|----------|------|-------------|
| `id` | `Long` | Identificador único, generado por la base de datos |
| `name` | `String` | Nombre del producto, obligatorio |
| `price` | `BigDecimal` | Precio en pesos, no puede ser negativo |
| `stock` | `Integer` | Cantidad disponible, no puede ser negativo |

> **¿Por qué `BigDecimal` para el precio y no `double`?**  
> `double` tiene problemas de precisión con decimales. Por ejemplo, `0.1 + 0.2` en Java con `double` da `0.30000000000000004`. Para valores monetarios siempre se usa `BigDecimal`.

### Reglas de negocio

```
1. El nombre es obligatorio (no nulo, no vacío, no solo espacios)
2. El precio no puede ser negativo (pero sí puede ser 0)
3. El stock no puede ser negativo (pero sí puede ser 0)
4. Si stock < 5, el producto se considera de BAJO INVENTARIO
```

### ¿Qué es el bajo inventario?

El umbral de 5 unidades es una regla de negocio. Si una tienda tiene menos de 5 unidades de un producto, necesita hacer un pedido urgente. Esta regla se implementa en el método `isLowStock()` de la entidad `Product`:

```java
public boolean isLowStock() {
    return this.stock != null && this.stock < 5;
}
```

Nota: `stock == 5` NO es bajo inventario. La condición es **estrictamente menor que 5**.

---

## 7. Instalación paso a paso

### Paso 1: Clonar el repositorio

```bash
git clone <url-del-repositorio>
cd qa-testing-products-demo
```

### Paso 2: Verificar la estructura

```bash
ls -la
# Debes ver: pom.xml, docker-compose.yml, src/, README.md
```

### Paso 3: Compilar el proyecto (sin ejecutar tests)

```bash
mvn compile
```

Si todo está bien, verás:
```
[INFO] BUILD SUCCESS
```

### Paso 4: Instalar dependencias sin ejecutar tests

```bash
mvn install -DskipTests
```

Esto descarga todas las dependencias del `pom.xml` y compila el proyecto.

---

## 8. Ejecución del proyecto

### Iniciar la aplicación completa

Primero debes tener PostgreSQL corriendo (ver siguiente sección). Luego:

```bash
mvn spring-boot:run
```

La aplicación arrancará en `http://localhost:8080`.

### Probar la API REST

Con la aplicación corriendo, puedes hacer peticiones HTTP:

```bash
# Crear un producto
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Laptop Dell", "price": 999.99, "stock": 10}'

# Listar todos los productos
curl http://localhost:8080/api/products

# Buscar producto por ID
curl http://localhost:8080/api/products/1

# Listar productos con bajo inventario
curl http://localhost:8080/api/products/low-stock
```

### Respuesta esperada al crear un producto

```json
{
  "id": 1,
  "name": "Laptop Dell",
  "price": 999.99,
  "stock": 10,
  "lowStock": false
}
```

Nota el campo `lowStock`: es calculado automáticamente por la aplicación. No viene de la base de datos; Spring lo calcula a partir del stock.

---

## 9. Ejecución de PostgreSQL con Docker Compose

### ¿Qué es Docker Compose?

Docker Compose permite definir y ejecutar múltiples contenedores Docker con un solo comando. En este proyecto lo usamos para levantar PostgreSQL sin tener que instalarlo en tu máquina.

> **Analogía:** Docker es como una caja sellada que contiene todo lo que necesita un programa para correr (incluyendo el sistema operativo). Docker Compose orquesta múltiples cajas.

### Levantar PostgreSQL

```bash
# Iniciar PostgreSQL en segundo plano (-d = detached mode)
docker compose up -d
```

Verás algo como:
```
[+] Running 2/2
 ✔ Network qa-testing-products-demo_default  Created
 ✔ Container qa-testing-postgres             Started
```

### Verificar que PostgreSQL está corriendo

```bash
# Ver contenedores activos
docker compose ps

# Salida esperada:
# NAME                  IMAGE              STATUS
# qa-testing-postgres   postgres:18.1 running (healthy)
```

```bash
# Ver logs de PostgreSQL
docker compose logs postgres

# Salida esperada al final:
# LOG:  database system is ready to accept connections
```

### Conectarse a PostgreSQL desde la terminal

```bash
# Conectarse al contenedor y ejecutar psql
docker exec -it qa-testing-postgres psql -U qa_user -d qa_products_db

# Una vez dentro de psql:
\dt          # listar tablas
\d products  # ver estructura de la tabla products
SELECT * FROM products;  # ver datos
\q           # salir
```

### Detener PostgreSQL

```bash
# Detener los contenedores (los datos persisten)
docker compose down

# Detener y eliminar los datos (volumen)
docker compose down -v
```

> **Importante:** `docker compose down` detiene el contenedor pero los datos persisten en el volumen `postgres_data`. `docker compose down -v` elimina también los datos. Úsalo con cuidado.

### Reiniciar limpio

Si quieres empezar con una base de datos vacía:

```bash
docker compose down -v   # eliminar datos
docker compose up -d     # crear de nuevo
```

---

## 10. Escenario 1 — Pruebas Unitarias

### ¿Qué es una prueba unitaria?

Una **prueba unitaria** verifica el comportamiento de una unidad pequeña y aislada de código —típicamente un método— sin depender de bases de datos, servidores ni servicios externos.

> **Analogía:** imagina que quieres probar si una calculadora suma correctamente. No necesitas conectarla a internet para eso; solo presionas los botones y verificas el resultado. Eso es una prueba unitaria.

### Nivel 0 — `CalculatorTest`: el punto de partida

Antes de entrar a mocks y servicios, el ejemplo más básico posible: una clase con cuatro operaciones aritméticas y un test por cada comportamiento relevante.

```java
// Calculator.java
public class Calculator {

    public double add(double a, double b)      { return a + b; }
    public double subtract(double a, double b) { return a - b; }
    public double multiply(double a, double b) { return a * b; }

    public double divide(double a, double b) {
        if (b == 0) throw new ArithmeticException("No se puede dividir entre cero");
        return a / b;
    }
}
```

Los tests siguen el patrón **Arrange-Act-Assert** en su forma más pura: sin mocks, sin Spring, sin base de datos.

```java
@Test
@DisplayName("Debe sumar dos números positivos")
void shouldAddTwoPositiveNumbers() {
    // Arrange
    Calculator calculator = new Calculator();

    // Act
    double result = calculator.add(3, 2);

    // Assert
    assertThat(result).isEqualTo(5);
}

@Test
@DisplayName("Debe lanzar ArithmeticException al dividir entre cero")
void shouldThrowArithmeticExceptionWhenDividingByZero() {
    Calculator calculator = new Calculator();

    assertThatThrownBy(() -> calculator.divide(10, 0))
            .isInstanceOf(ArithmeticException.class)
            .hasMessage("No se puede dividir entre cero");
}
```

Los tests están organizados en grupos con `@Nested`:

| Grupo | Tests | Qué verifica |
|-------|-------|-------------|
| `AddTests` | 4 | positivos, negativo, dos negativos, sumar cero |
| `SubtractTests` | 3 | positivos, mismo número, sustraendo mayor |
| `MultiplyTests` | 4 | positivos, por cero, por -1, dos negativos |
| `DivideTests` | 4 | positivos, decimal, mismo número, división por cero |

```bash
# Ejecutar solo CalculatorTest
mvn test -Dtest=CalculatorTest
```

Salida esperada:
```
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Nivel 1 — `ProductServiceTest`: prueba unitaria con Mock

La diferencia respecto a `CalculatorTest` es que `ProductService` tiene una **dependencia** (`ProductRepository`) que normalmente necesita una base de datos. Mockito reemplaza esa dependencia por un objeto falso programable.

### ¿Qué NO es una prueba unitaria?

- Una prueba que abre una conexión a la base de datos
- Una prueba que hace una petición HTTP
- Una prueba que depende del estado de otra prueba
- Una prueba que tarda más de un segundo en ejecutarse

### ¿Cuándo usar pruebas unitarias?

Úsalas para probar:
- Métodos con lógica de negocio (cálculos, validaciones, decisiones)
- Casos límite (valores en los bordes: 0, -1, nulo, vacío)
- Manejo de errores (¿qué pasa cuando algo falla?)

No las uses para probar:
- Que los datos llegan a la base de datos
- Que las consultas SQL son correctas
- Que la API responde correctamente

### El patrón Arrange-Act-Assert (AAA)

Todo buen test tiene tres partes:

```java
@Test
void shouldDetectLowStock() {
    // ARRANGE — preparar los datos
    Product product = new Product("Teclado", new BigDecimal("80.00"), 3);

    // ACT — ejecutar lo que queremos probar
    boolean result = product.isLowStock();

    // ASSERT — verificar el resultado
    assertThat(result).isTrue();
}
```

| Fase | Pregunta | Ejemplo |
|------|----------|---------|
| ARRANGE | ¿Qué datos necesito? | Crear un producto con stock=3 |
| ACT | ¿Qué método ejecuto? | Llamar a `isLowStock()` |
| ASSERT | ¿Cuál es el resultado esperado? | Debe retornar `true` |

### ¿Qué es un Mock?

Un **mock** es un objeto falso que simula el comportamiento de un objeto real. En los tests del servicio (`ProductService`), necesitamos el repositorio, pero NO queremos que se conecte a la base de datos. Usamos Mockito para crear un mock del repositorio.

```java
// Este mock NO accede a ninguna base de datos
@Mock
private ProductRepository productRepository;

// Le programamos un comportamiento:
when(productRepository.findById(1L)).thenReturn(Optional.of(miProducto));
```

> **Analogía:** un actor de cine que interpreta a un doctor no tiene que saber medicina real. El actor (mock) simula el comportamiento esperado del doctor (repositorio) para que la escena (test) funcione.

### Código completo de la prueba unitaria

El archivo `ProductServiceTest.java` ya está en el proyecto. Aquí explicamos el test más importante línea por línea:

```java
@Test
@DisplayName("Debe crear un producto válido correctamente")
void shouldCreateValidProduct() {

    // LÍNEA 1: Creamos el objeto que simula ser devuelto por la base de datos
    // La base de datos asigna el ID, por eso lo ponemos manualmente en el mock
    Product savedProduct = new Product("Laptop Dell", new BigDecimal("999.99"), 10);
    savedProduct.setId(1L);

    // LÍNEA 2: Configuramos el mock del repositorio
    // "Cuando se llame save() con CUALQUIER Product, retorna savedProduct"
    // any(Product.class) = aceptar cualquier instancia de Product como argumento
    when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

    // LÍNEA 3: Ejecutamos el método del servicio que queremos probar
    // El servicio llama internamente a productRepository.save(), que es el mock
    Product result = productService.createProduct(validRequest);

    // LÍNEA 4: Verificamos que el resultado no es nulo
    assertThat(result).isNotNull();

    // LÍNEA 5: Verificamos que el ID es correcto
    assertThat(result.getId()).isEqualTo(1L);

    // LÍNEA 6: Verificamos el nombre
    assertThat(result.getName()).isEqualTo("Laptop Dell");

    // LÍNEA 7: isEqualByComparingTo compara BigDecimal por valor numérico
    // (999.99 == 999.990, aunque tengan distinta escala)
    assertThat(result.getPrice()).isEqualByComparingTo("999.99");

    // LÍNEA 8: Verificamos que el stock no es bajo inventario (10 >= 5)
    assertThat(result.isLowStock()).isFalse();

    // LÍNEA 9: Verificamos que el repositorio fue llamado exactamente 1 vez
    // Esto confirma que el servicio SÍ intentó guardar en la BD
    verify(productRepository, times(1)).save(any(Product.class));
}
```

### Ejecutar solo las pruebas unitarias

```bash
# Ejecutar ProductServiceTest.java
mvn test -Dtest=ProductServiceTest

# Ejecutar con output verbose
mvn test -Dtest=ProductServiceTest -pl . -am

# Ver el reporte en consola
mvn test -Dtest=ProductServiceTest 2>&1 | grep -E "Tests run|FAILED|ERROR"
```

Salida esperada:
```
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Reporte de tests

Maven genera un reporte HTML en `target/surefire-reports/`. Para verlo:

```bash
# Abrir el reporte (macOS)
open target/surefire-reports/com.example.qatesting.product.ProductServiceTest.html

# Ver el reporte en texto
cat target/surefire-reports/com.example.qatesting.product.ProductServiceTest.txt
```

---

## 11. AssertJ — Referencia de aserciones

AssertJ es la librería de aserciones usada en todos los tests del proyecto. Su ventaja frente a las aserciones nativas de JUnit es que los mensajes de error son mucho más descriptivos y la sintaxis es fluida (encadenable).

```java
// JUnit (menos legible)
assertEquals(5, result);
assertTrue(list.isEmpty());

// AssertJ (más legible, mejor mensaje de error)
assertThat(result).isEqualTo(5);
assertThat(list).isEmpty();
```

### Aserciones de igualdad y comparación

```java
// Igualdad exacta (usa .equals() internamente)
assertThat(result).isEqualTo(5);
assertThat(name).isEqualTo("Laptop Dell");

// Para BigDecimal: compara por valor numérico, ignorando la escala
// 999.99 == 999.990 con isEqualByComparingTo, pero NO con isEqualTo
assertThat(price).isEqualByComparingTo("999.99");
assertThat(price).isEqualByComparingTo(new BigDecimal("999.99"));
```

> `isEqualTo` con `BigDecimal` puede fallar si las escalas difieren (`999.99` vs `999.990`).
> Siempre usa `isEqualByComparingTo` para comparar valores monetarios.

### Aserciones booleanas

```java
assertThat(product.isLowStock()).isTrue();
assertThat(product.isLowStock()).isFalse();
```

### Aserciones de nulidad

```java
assertThat(result).isNotNull();
assertThat(result).isNull();
```

### Aserciones numéricas

```java
assertThat(id).isPositive();       // > 0
assertThat(id).isNegative();       // < 0
assertThat(stock).isZero();        // == 0
assertThat(count).isGreaterThan(0);
assertThat(count).isLessThan(10);
assertThat(count).isBetween(1, 5);
```

### Aserciones sobre String

```java
assertThat(url).startsWith("jdbc:postgresql://");
assertThat(message).contains("nombre");
assertThat(name).isEqualTo("Laptop Dell");
assertThat(name).isBlank();
assertThat(name).isNotBlank();
```

### Aserciones sobre colecciones y listas

```java
// Tamaño
assertThat(list).hasSize(3);
assertThat(list).isEmpty();
assertThat(list).isNotEmpty();

// Contenido (el orden importa)
assertThat(list).containsExactly("A", "B", "C");

// Contenido (el orden NO importa)
assertThat(list).containsExactlyInAnyOrder("Auriculares", "Webcam");

// Al menos estos elementos (puede haber más)
assertThat(list).contains("Laptop");

// Extraer un campo de cada elemento y verificar todos
assertThat(products)
        .extracting(Product::getStock)
        .allMatch(stock -> stock < 5);

// Extraer nombres y verificarlos
assertThat(products)
        .extracting(Product::getName)
        .containsExactlyInAnyOrder("Agotado", "Crítico", "Bajo");
```

### Aserciones sobre Optional

```java
assertThat(optional).isPresent();         // Optional tiene valor
assertThat(optional).isEmpty();           // Optional está vacío
assertThat(optional).contains(product);   // Optional contiene este valor
```

### Aserciones de excepciones

```java
// Verificar que se lanza una excepción
assertThatThrownBy(() -> calculator.divide(10, 0))
        .isInstanceOf(ArithmeticException.class)
        .hasMessage("No se puede dividir entre cero");

// Verificar tipo y que el mensaje contiene una subcadena
assertThatThrownBy(() -> productService.createProduct(request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("nombre");
```

### Agregar contexto al fallo con `.as()`

Cuando un test falla, el mensaje por defecto puede no ser suficiente. `.as()` añade contexto:

```java
assertThat(product.isLowStock())
        .as("Stock=5 NO es bajo inventario, la condición es stock < 5")
        .isFalse();

assertThat(saved.getId())
        .as("El ID debe ser asignado por la base de datos, no debe ser nulo")
        .isNotNull();
```

Sin `.as()` el mensaje de error sería simplemente `expected: false but was: true`.
Con `.as()` sería `[Stock=5 NO es bajo inventario, la condición es stock < 5] expected: false but was: true`.

### Tabla resumen

| Aserción | Qué verifica | Ejemplo en el proyecto |
|----------|-------------|----------------------|
| `isEqualTo(x)` | Igualdad exacta | `assertThat(result).isEqualTo(5)` |
| `isEqualByComparingTo(x)` | Igualdad numérica (BigDecimal) | `assertThat(price).isEqualByComparingTo("999.99")` |
| `isTrue()` / `isFalse()` | Valor booleano | `assertThat(product.isLowStock()).isTrue()` |
| `isNotNull()` / `isNull()` | Presencia de valor | `assertThat(saved.getId()).isNotNull()` |
| `isZero()` | Igual a cero | `assertThat(result.getStock()).isZero()` |
| `isPositive()` | Mayor que cero | `assertThat(saved.getId()).isPositive()` |
| `hasSize(n)` | Tamaño de colección | `assertThat(list).hasSize(3)` |
| `isEmpty()` | Colección u Optional vacío | `assertThat(list).isEmpty()` |
| `isPresent()` | Optional con valor | `assertThat(optional).isPresent()` |
| `contains(x)` | Contiene elemento | `assertThat(list).contains("Laptop")` |
| `containsExactlyInAnyOrder(...)` | Mismos elementos, cualquier orden | `assertThat(names).containsExactlyInAnyOrder("A", "B")` |
| `startsWith(x)` | Cadena empieza con | `assertThat(url).startsWith("jdbc:")` |
| `hasMessageContaining(x)` | Mensaje de excepción contiene | `...hasMessageContaining("nombre")` |
| `allMatch(predicate)` | Todos cumplen condición | `assertThat(stocks).allMatch(s -> s < 5)` |
| `extracting(fn)` | Extrae campo de cada elemento | `assertThat(products).extracting(Product::getName)` |
| `.as("mensaje")` | Contexto en caso de fallo | `assertThat(x).as("explicación").isTrue()` |

---

## 12. Escenario 2 — Pruebas de la Capa Web con MockMvc

### ¿Qué es MockMvc?

**MockMvc** es una herramienta de Spring Test que permite enviar peticiones HTTP a tus controladores sin levantar un servidor real. Cada llamada simula exactamente lo que haría un cliente HTTP: pasa por los filtros, la deserialización JSON, la validación de beans, el controlador y la serialización de la respuesta.

> **Analogía:** es como un cliente HTTP invisible dentro del proceso de la JVM. No abre un socket de red, pero el controlador no sabe la diferencia.

### ¿Por qué dos enfoques para el controlador?

| Enfoque | Anotación | Qué levanta | Servicio |
|---------|-----------|-------------|---------|
| Aislado | `@WebMvcTest` | Solo la capa web | Mock (`@MockBean`) |
| Integración | `@SpringBootTest + @AutoConfigureMockMvc` | Todo el contexto | Real (con BD) |

Usa `@WebMvcTest` para verificar rutas, validaciones y serialización JSON de forma rápida. Usa `@SpringBootTest + @AutoConfigureMockMvc` cuando quieres probar el flujo HTTP completo con base de datos real.

---

### Nivel 2 — `ProductControllerTest`: capa web aislada

`@WebMvcTest(ProductController.class)` carga únicamente la capa web de Spring: filtros, `DispatcherServlet`, `@ControllerAdvice` y el controlador indicado. No levanta servicios ni repositorios. Por eso el servicio se reemplaza con un `@MockBean`.

```java
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean                       // reemplaza el bean real en el contexto web
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;
}
```

#### ¿Qué prueba?

- Que las **rutas** responden con el código HTTP correcto
- Que la **validación de beans** (`@NotBlank`, `@NotNull`, `@Min`) dispara 400
- Que la **serialización JSON** incluye los campos correctos
- Que el controlador devuelve 404 cuando el servicio lanza `IllegalArgumentException`

#### Ejemplo completo

```java
@Test
@DisplayName("Debe retornar 200 con los productos existentes")
void shouldReturn200WithProductList() throws Exception {
    // ARRANGE — programar el mock del servicio
    Product p1 = new Product("Laptop", new BigDecimal("999.99"), 10);
    p1.setId(1L);
    Product p2 = new Product("Mouse", new BigDecimal("29.99"), 2);
    p2.setId(2L);
    when(productService.findAll()).thenReturn(List.of(p1, p2));

    // ACT + ASSERT — lanzar la petición y verificar la respuesta
    mockMvc.perform(get("/api/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].name").value("Laptop"))
            .andExpect(jsonPath("$[0].lowStock").value(false))
            .andExpect(jsonPath("$[1].name").value("Mouse"))
            .andExpect(jsonPath("$[1].lowStock").value(true));
}
```

#### Verificar validación de beans

Cuando `@Valid` falla, Spring lanza `MethodArgumentNotValidException` → HTTP 400. No es necesario configurar el mock porque la petición ni llega al servicio.

```java
@Test
@DisplayName("Debe retornar 400 cuando el nombre está vacío")
void shouldReturn400WhenNameIsBlank() throws Exception {
    ProductRequest request = new ProductRequest("", new BigDecimal("999.99"), 10);

    mockMvc.perform(post("/api/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
}
```

#### Referencia de matchers de MockMvc

| Matcher | Qué verifica | Ejemplo |
|---------|-------------|---------|
| `status().isOk()` | HTTP 200 | GET exitoso |
| `status().isCreated()` | HTTP 201 | POST exitoso |
| `status().isNotFound()` | HTTP 404 | Recurso no encontrado |
| `status().isBadRequest()` | HTTP 400 | Validación fallida |
| `content().contentType(...)` | Content-Type del response | `MediaType.APPLICATION_JSON` |
| `jsonPath("$.campo")` | Campo en el JSON raíz | `jsonPath("$.name").value("Laptop")` |
| `jsonPath("$[0].campo")` | Campo en elemento de array | `jsonPath("$[0].id").value(1)` |
| `jsonPath("$.length()")` | Tamaño del array raíz | `jsonPath("$.length()").value(2)` |
| `jsonPath("$").isArray()` | El raíz es un array | — |
| `jsonPath("$.id").isNumber()` | El campo es un número | — |

#### Ejecutar solo este test

```bash
mvn test -Dtest=ProductControllerTest
```

Salida esperada:
```
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

### Nivel 5 — `ProductControllerIntegrationTest`: HTTP + Testcontainers

Combina `@SpringBootTest` (todo el contexto), `@AutoConfigureMockMvc` (MockMvc sobre el servidor real) y `@Testcontainers` (PostgreSQL efímero). Es la prueba de mayor alcance: recorre la pila completa desde la petición HTTP hasta la base de datos.

```java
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

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();   // BD limpia antes de cada test
    }
}
```

#### ¿Qué prueba que `ProductControllerTest` no puede?

- Que el **ID generado por la BD** aparece en la respuesta
- Que el campo `lowStock` se calcula correctamente con datos reales
- Que el endpoint `/low-stock` filtra correctamente en PostgreSQL
- Que los datos persisten y son recuperables vía HTTP

```java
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
```

#### Ejecutar este test

```bash
export DOCKER_HOST=unix://$HOME/.docker/run/docker.sock
mvn verify -Dit.test=ProductControllerIntegrationTest -DfailIfNoTests=false
```

---

## 13. Escenario 3 — Pruebas de Integración con PostgreSQL

### ¿Qué es una prueba de integración?

Una **prueba de integración** verifica que múltiples componentes funcionan correctamente juntos. En nuestro caso, probamos que:

- Spring puede cargar el contexto de la aplicación
- JPA/Hibernate puede mapear las entidades a tablas de PostgreSQL
- El repositorio puede ejecutar consultas SQL reales
- Los datos se persisten y recuperan correctamente

> **Analogía:** si las pruebas unitarias prueban cada pieza de LEGO por separado, las pruebas de integración prueban que las piezas encajan correctamente entre sí.

### Diferencia clave con pruebas unitarias

| Aspecto | Prueba Unitaria | Prueba de Integración |
|---------|----------------|----------------------|
| Base de datos | Mock (falsa) | PostgreSQL real |
| Spring Context | No se levanta | Se levanta |
| Velocidad | Milisegundos | Segundos |
| Qué prueba | Lógica de negocio | Persistencia + consultas |
| Aislamiento | Completo (mock) | Por transacción (rollback) |

### ¿Qué rol juega cada tecnología?

**Spring Context:** gestiona todos los componentes (beans) de la aplicación. Sin él, no hay inyección de dependencias, no hay repositorio, no hay servicio.

**JPA/Hibernate:** es el traductor entre el mundo Java (objetos) y el mundo SQL (tablas). Cuando haces `productRepository.save(product)`, Hibernate genera el SQL `INSERT INTO products...` y lo ejecuta.

**PostgreSQL:** es el motor de base de datos que recibe el SQL, lo ejecuta y persiste los datos.

```
Tu código Java
     ↓
Spring JPA (interfaz)
     ↓
Hibernate (implementación) → genera SQL
     ↓
JDBC (driver)
     ↓
PostgreSQL (ejecuta el SQL)
```

### Cómo funciona el aislamiento con @Transactional

`@DataJpaTest` envuelve cada test en una transacción. Al finalizar cada test, se hace **rollback** automático: los datos se revierten. Esto garantiza que los tests no se afecten entre sí.

```
Test 1 inicia
   → INSERT INTO products... (dentro de la transacción)
   → Las verificaciones pasan
Test 1 termina → ROLLBACK → La BD queda limpia

Test 2 inicia (BD está limpia)
   → INSERT INTO products... (nueva transacción)
   → Las verificaciones pasan
Test 2 termina → ROLLBACK → La BD queda limpia
```

### Anotaciones importantes

#### @DataJpaTest

Levanta un contexto de Spring reducido, solo con las partes de JPA:
- No levanta el servidor web (sin @RestController)
- No levanta el servicio (sin @Service)
- Sí levanta los repositorios y la configuración JPA
- Hace rollback automático de cada test

#### TestEntityManager

Es una versión de `EntityManager` diseñada para tests. Permite persistir entidades directamente sin pasar por el repositorio.

```java
// Persistir y forzar el SQL inmediatamente
Product product = entityManager.persistAndFlush(new Product("Monitor", ...));

// Limpiar el caché de Hibernate (fuerza una consulta real a la BD)
entityManager.clear();
```

¿Por qué `flush()` y `clear()`?

Hibernate tiene un caché de primer nivel (la "sesión"). Cuando haces `save()`, Hibernate puede no enviar el SQL inmediatamente. `flush()` fuerza el envío. `clear()` borra el caché, lo que fuerza que la siguiente consulta vaya a la BD real (no al caché).

### Configurar la base de datos para tests

Las pruebas de integración en `ProductRepositoryIntegrationTest` usan Testcontainers internamente para mayor reproducibilidad. Si prefieres usar el PostgreSQL local de docker-compose:

1. Levanta PostgreSQL:
```bash
docker compose up -d
```

2. Usa el perfil `test` en tu clase de test:
```java
@ActiveProfiles("test")
```

El archivo `application-test.properties` contiene la configuración para conectarse al PostgreSQL local.

### Ejecutar solo las pruebas de integración

```bash
# Las pruebas de integración están configuradas en el plugin Failsafe
# Para ejecutarlas, usar el goal verify:
mvn verify -Dtest="!ProductServiceTest" -DfailIfNoTests=false

# O ejecutarlas directamente por nombre de clase:
mvn test -Dtest=ProductRepositoryIntegrationTest
```

> **Nota:** Las pruebas de integración tardan más porque arrancan un contexto de Spring y levantan un contenedor Docker.

---

## 14. Escenario 4 — Pruebas con Testcontainers

### ¿Qué es Testcontainers?

**Testcontainers** es una librería Java que permite levantar contenedores Docker dentro de los tests. En lugar de depender de un PostgreSQL instalado localmente, Testcontainers descarga y arranca automáticamente la imagen de Docker que especifiques.

> **Analogía:** imagina que necesitas probar un carro, pero no tienes una carretera real disponible. Testcontainers es como un simulador de conducción que crea la carretera exacta que necesitas, la usa para el test, y la destruye al terminar.

### ¿Qué problema resuelve?

El problema clásico en equipos de desarrollo:

> "En mi máquina funciona, pero en el servidor de CI falla."

Causas típicas:
- El servidor de CI no tiene PostgreSQL instalado
- La versión de PostgreSQL es diferente entre máquinas
- El puerto 5432 está ocupado por otra aplicación
- Hay datos residuales de pruebas anteriores

**Testcontainers elimina todos estos problemas** porque:
- Cada ejecución de tests inicia un contenedor limpio y específico
- La versión de PostgreSQL está definida en el código (`postgres:18.1`)
- El puerto se asigna aleatoriamente (nunca hay conflictos)
- El contenedor se destruye al finalizar los tests

### PostgreSQL local vs Testcontainers

| Característica | PostgreSQL Local (docker-compose) | Testcontainers |
|----------------|----------------------------------|----------------|
| Instalación | Manual | Automática |
| Datos anteriores | Pueden interferir | Base limpia siempre |
| Versión | La que tengas | La que especifiques en código |
| CI/CD | Necesita configuración extra | Funciona sin config |
| Puerto | Fijo (5432) | Aleatorio (sin conflictos) |
| Velocidad de inicio | Rápida (ya está corriendo) | Más lenta (debe iniciar) |
| Aislamiento | Compartido entre tests | Completamente aislado |

### Anotaciones de Testcontainers

#### @Testcontainers

```java
@Testcontainers
class MiTest {
    // Activa el soporte de JUnit 5 para Testcontainers
    // Escanea la clase en busca de campos @Container y los gestiona
}
```

#### @Container

```java
@Container
static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18.1")
        .withDatabaseName("testcontainers_db")
        .withUsername("tc_user")
        .withPassword("tc_password");
```

- `static`: el contenedor se comparte entre todos los tests de la clase (más eficiente)
- Sin `static`: se crea un contenedor nuevo por cada test (máximo aislamiento, más lento)

#### @DynamicPropertySource

Esta es la pieza que conecta Testcontainers con Spring Boot:

```java
@DynamicPropertySource
static void configureTestDatabase(DynamicPropertyRegistry registry) {
    // postgres.getJdbcUrl() retorna algo como:
    // jdbc:postgresql://localhost:49152/testcontainers_db
    // El puerto 49152 es ALEATORIO y cambia en cada ejecución
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
}
```

**¿Por qué es necesario?** Porque no podemos hardcodear el puerto en `application.properties`. El puerto es asignado aleatoriamente por Docker cuando el contenedor inicia. `@DynamicPropertySource` inyecta la URL real ANTES de que Spring Boot arranque.

### Ciclo de vida del contenedor

```
Paso 1: JUnit detecta @Container
        ↓
Paso 2: Testcontainers descarga la imagen (si no está en caché local)
        ↓
Paso 3: Docker inicia el contenedor PostgreSQL
        ↓
Paso 4: @DynamicPropertySource inyecta la URL real en Spring
        ↓
Paso 5: Spring Boot arranca y se conecta al PostgreSQL del contenedor
        ↓
Paso 6: Hibernate crea las tablas (ddl-auto=create-drop)
        ↓
Paso 7: Se ejecutan TODOS los tests de la clase
        ↓
Paso 8: Testcontainers detiene y elimina el contenedor
```

### ¿Qué se necesita tener instalado?

Solo necesitas **Docker corriendo** en tu máquina. Testcontainers hace el resto automáticamente.

```bash
# Verificar que Docker está corriendo
docker info

# Si no está corriendo (macOS):
open -a Docker  # Abre Docker Desktop
```

### Cómo se usaría en CI/CD

En GitHub Actions, GitLab CI, Jenkins, etc., solo necesitas tener Docker disponible en el runner:

```yaml
# .github/workflows/tests.yml
name: Tests
on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest   # Ubuntu ya tiene Docker instalado
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
      - name: Run all tests
        run: mvn verify
        # Testcontainers descarga PostgreSQL automáticamente
        # No necesitas configurar nada más
```

### Ejecutar las pruebas con Testcontainers

```bash
# La primera vez descarga la imagen de Docker (puede tardar)
mvn test -Dtest=ProductRepositoryTestcontainersTest

# En macOS con Docker Desktop 25+ es necesario exportar el socket:
export DOCKER_HOST=unix:///Users/TU_USUARIO/.docker/run/docker.sock
mvn test -Dtest=ProductRepositoryTestcontainersTest

# Ejecutar todas las pruebas (unitarias + integración + Testcontainers)
mvn verify
```

> **Nota para macOS con Docker Desktop 29+:** Docker Desktop en versiones recientes
> usa un socket en una ruta no estándar. Si los tests fallan con un error de
> "Docker environment not found", ejecuta:
> ```bash
> export DOCKER_HOST=unix://$HOME/.docker/run/docker.sock
> ```
> El `pom.xml` ya configura `api.version=1.47` a través de Surefire para
> garantizar compatibilidad con Docker Desktop 29.x.

Durante la ejecución verás mensajes de Testcontainers:

```
[INFO] Container postgres:18.1 started in PT5.126S
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## 15. Comparación entre los cuatro tipos de pruebas

```
                    PIRÁMIDE DE TESTING
                           /\
                          /  \
                         / E2E\     ← Pruebas end-to-end (navegador, etc.)
                        /------\
                       / Integra\   ← Pruebas de integración (BD real)
                      /----------\
                     /  Unitarias  \ ← Pruebas unitarias (sin BD)
                    /--------------\
                    
Más lentas, costosas,                    Más rápidas, baratas,
menos en cantidad                        más en cantidad
```

### Tabla comparativa completa

| Característica | Unitarias | Capa Web (`@WebMvcTest`) | Integración | Testcontainers |
|----------------|-----------|--------------------------|-------------|----------------|
| **Archivos** | `CalculatorTest` `ProductServiceTest` | `ProductControllerTest` | `ProductRepositoryIntegrationTest` | `ProductRepositoryTestcontainersTest` `ProductControllerIntegrationTest` |
| **Qué prueba** | Lógica de negocio | HTTP + validación bean | Repositorio + BD | Flujo completo |
| **Base de datos** | Mock / ninguna | Mock (`@MockBean`) | PostgreSQL efímero | PostgreSQL efímero |
| **Spring Context** | No | Solo capa web | Solo JPA | Completo |
| **Anotación principal** | `@ExtendWith(MockitoExtension)` | `@WebMvcTest` | `@DataJpaTest` | `@SpringBootTest` |
| **MockMvc** | No | Sí | No | Sí (`@AutoConfigureMockMvc`) |
| **Velocidad** | ~50ms | ~500ms | ~5-10s | ~10-15s |
| **Docker necesario** | No | No | Sí (Testcontainers) | Sí (Testcontainers) |
| **Cuándo usarlas** | Validaciones, cálculos | Rutas HTTP, JSON | Consultas SQL, JPA | Integración completa |
| **Cantidad recomendada** | Muchas (60%) | Algunas (15%) | Algunas (15%) | Pocas (10%) |

### ¿Cuál debo usar?

**Usa pruebas unitarias cuando:**
- Estás probando lógica de negocio (validaciones, cálculos)
- Quieres retroalimentación rápida mientras desarrollas
- El método no depende de la base de datos ni de HTTP

**Usa `@WebMvcTest` cuando:**
- Quieres probar rutas, códigos HTTP y serialización JSON
- Quieres verificar que las validaciones de beans devuelven 400
- No necesitas que el servicio tenga una BD detrás

**Usa pruebas de integración cuando:**
- Quieres probar que las consultas SQL son correctas
- Quieres verificar el mapeo JPA de las entidades
- Quieres probar la interacción entre componentes

**Usa Testcontainers cuando:**
- Quieres la máxima confiabilidad (sin diferencias entre ambientes)
- Estás configurando un pipeline de CI/CD
- Quieres probar el flujo HTTP completo con BD real

---

## 16. Errores comunes y cómo resolverlos

### Error 1: `Connection refused` al ejecutar tests de integración

**Síntoma:**
```
org.postgresql.util.PSQLException: Connection refused. Check that the hostname and port are correct.
```

**Causa:** PostgreSQL no está corriendo.

**Solución:**
```bash
# Verificar si el contenedor está corriendo
docker compose ps

# Si no está, iniciarlo
docker compose up -d

# Verificar que respondió correctamente
docker compose logs postgres | tail -5
```

### Error 2: `Port already in use` al levantar Docker

**Síntoma:**
```
Error: port is already allocated. Bind for 0.0.0.0:5432 failed.
```

**Causa:** El puerto 5432 está siendo usado por otro proceso.

**Solución:**
```bash
# Encontrar qué proceso usa el puerto 5432
lsof -i :5432

# Detener el proceso o cambiar el puerto en docker-compose.yml
# De: "5432:5432"
# A: "5433:5432"  (usar puerto 5433 en el host)
```

### Error 3: `Could not load ApplicationContext` en tests

**Síntoma:**
```
Failed to load ApplicationContext for [AnnotationConfigWebApplicationContext]
```

**Causa:** Spring no puede arrancar. Puede ser que la base de datos no está disponible o hay un error de configuración.

**Solución:**
```bash
# Ver el error completo
mvn test -Dtest=ProductRepositoryIntegrationTest -e

# Verificar application-test.properties tiene los datos correctos
```

### Error 4: `Docker not running` en Testcontainers

**Síntoma:**
```
Could not find a valid Docker environment. Please check output of 'docker info'.
```

**Causa:** Docker no está corriendo en tu máquina.

**Solución:**
```bash
# macOS: abrir Docker Desktop
open -a Docker

# Esperar hasta que Docker esté listo
docker info

# Luego volver a ejecutar los tests
mvn test -Dtest=ProductRepositoryTestcontainersTest
```

### Error 5: Tests pasan localmente pero fallan en CI

**Síntoma:** los tests pasan en tu máquina pero fallan en el pipeline de CI.

**Causa probable:** los tests dependen de datos que existen en tu BD local pero no en CI.

**Solución:** revisar que los tests sean completamente independientes:
- Cada test debe crear sus propios datos en el `@BeforeEach`
- Cada test debe limpiar sus datos al terminar (o depender del rollback)
- Nunca asumir que hay datos precargados en la BD

### Error 6: `AssertionError: expected true but was false`

**Síntoma:** el test falla en la verificación pero el código parece correcto.

**Causa probable:** error en la lógica o en los datos de prueba.

**Solución: añadir mensajes descriptivos a las aserciones:**
```java
// Malo: no dice por qué falló
assertThat(result).isTrue();

// Bueno: explica el contexto
assertThat(result)
    .as("El producto con stock=3 debe tener bajo inventario (3 < 5)")
    .isTrue();
```

### Error 7: `client version 1.32 is too old` con Docker Desktop 29+

**Síntoma:**
```
BadRequestException: client version 1.32 is too old. Minimum supported API version is 1.44
```

**Causa:** Docker Desktop 29.x subió la versión mínima requerida de API a 1.44. La librería
docker-java que usa Testcontainers intentaba negociar con 1.32 por defecto.

**Solución:** Ya está resuelta en el `pom.xml` del proyecto. Si ejecutas los tests directamente
con Maven (no vía un IDE), asegúrate de que el socket de Docker sea visible:

```bash
export DOCKER_HOST=unix://$HOME/.docker/run/docker.sock
mvn test -Dtest=ProductRepositoryTestcontainersTest
```

### Error 8: `LazyInitializationException` en tests

**Síntoma:**
```
org.hibernate.LazyInitializationException: could not initialize proxy
```

**Causa:** intentando acceder a una relación lazy fuera de una sesión JPA activa.

**Solución:** añadir `@Transactional` al test o usar `FetchType.EAGER` en la entidad (con precaución).

---

## 17. Preguntas para discusión en clase

### Preguntas conceptuales

1. **¿Por qué es importante que las pruebas unitarias sean rápidas?** ¿Qué impacto tiene la velocidad de los tests en el ciclo de desarrollo?

2. **¿Qué ventajas tiene usar mocks en lugar de la base de datos real?** ¿En qué situaciones los mocks podrían ser contraproducentes?

3. **Si pudieras solo usar un tipo de prueba (unitaria, integración o Testcontainers), ¿cuál elegirías y por qué?** ¿Qué dejarías de probar?

4. **¿Qué problema específico resuelve `@DynamicPropertySource`?** ¿Qué pasaría si no existiera y tuviéramos que hardcodear el puerto en el archivo de propiedades?

5. **¿Por qué es importante el aislamiento entre tests?** ¿Qué podría salir mal si un test modifica datos que usa otro test?

### Preguntas de análisis de código

6. **En `ProductServiceTest`, ¿qué pasaría si no usamos `verify()` al final del test?** ¿Seguiría siendo un buen test?

7. **¿Por qué usamos `isEqualByComparingTo()` para `BigDecimal` en lugar de `isEqualTo()`?**

8. **En los tests de integración, ¿por qué llamamos `entityManager.flush()` y `entityManager.clear()` después de guardar?** ¿Qué pasaría si no lo hacemos?

9. **¿Cuál es la diferencia entre `@DataJpaTest` y `@SpringBootTest`?** ¿Cuándo usarías cada uno?

10. **En `ProductRepositoryTestcontainersTest`, el contenedor es `static`. ¿Qué impacto tiene esto en el aislamiento y en el rendimiento?**

### Preguntas de diseño

11. **¿Cómo cambiaría el diseño de los tests si el umbral de bajo inventario fuera configurable (no siempre 5)?**

12. **El proyecto tiene `ProductControllerTest` (`@WebMvcTest`) y `ProductControllerIntegrationTest` (`@SpringBootTest + @AutoConfigureMockMvc`).** ¿En qué escenario usarías uno y en cuál el otro? ¿Qué prueba cada uno que el otro no puede?

13. **¿Qué tests agregarías para el escenario donde hay concurrencia (dos usuarios crean un producto al mismo tiempo)?**

---

## 18. Ejercicios propuestos para estudiantes

### Nivel 1 — Básico

**Ejercicio 1.1: Agregar un test de caso límite**

En `ProductServiceTest`, agrega un test que verifique qué pasa cuando se llama `createProduct` con un `ProductRequest` nulo (`null`).

*Pista:* el servicio debería lanzar una `IllegalArgumentException` con el mensaje "El request no puede ser nulo".

---

**Ejercicio 1.2: Probar el método `findAll`**

En `ProductServiceTest`, agrega un test que verifique que `findAll()` retorna una lista vacía cuando no hay productos.

*Pista:* configura el mock para que `findAll()` retorne `List.of()`.

---

**Ejercicio 1.3: Verificar que el mock NO fue llamado**

Agrega un test que verifique que cuando el nombre del producto es inválido, el repositorio `save()` NUNCA fue llamado.

*Pista:* usa `verify(productRepository, never()).save(any())`.

---

### Nivel 2 — Intermedio

**Ejercicio 2.1: Agregar búsqueda por nombre**

1. Agrega al repositorio un método `findByNameContainingIgnoreCase(String name)`
2. Agrega al servicio un método `searchByName(String name)`
3. Escribe tests unitarios para el servicio (con mock)
4. Escribe tests de integración para el repositorio (con PostgreSQL)

---

**Ejercicio 2.2: Agregar el endpoint DELETE**

1. Agrega en el servicio un método `deleteProduct(Long id)`
2. Agrega en el controlador el endpoint `DELETE /api/products/{id}`
3. Escribe tests unitarios para el servicio
4. Verifica que el producto eliminado ya no existe en la BD

---

**Ejercicio 2.3: Agregar el endpoint UPDATE al controlador**

El proyecto tiene `ProductControllerTest` con 9 tests para los endpoints GET y POST.

1. Agrega en el servicio un método `updateProduct(Long id, ProductRequest request)`
2. Agrega en el controlador el endpoint `PUT /api/products/{id}` que retorna 200 con el producto actualizado o 404 si no existe
3. Agrega en `ProductControllerTest` tests para `PUT`:
   - Retorna 200 con datos actualizados (mock del servicio)
   - Retorna 404 si el servicio lanza `IllegalArgumentException`
4. Agrega en `ProductControllerIntegrationTest` un test que crea un producto via repositorio, lo actualiza via HTTP y verifica el nuevo valor en la respuesta

---

### Nivel 3 — Avanzado

**Ejercicio 3.1: Agregar paginación**

1. Modifica `ProductRepository` para extender `JpaRepository` y usar `Pageable`
2. Agrega al servicio `findAll(int page, int size)`
3. Agrega al controlador `GET /api/products?page=0&size=10`
4. Escribe tests para verificar que la paginación funciona correctamente

---

**Ejercicio 3.2: Implementar actualización de stock**

1. Agrega al servicio `updateStock(Long id, Integer newStock)`
2. El método debe validar que el nuevo stock no sea negativo
3. Escribe tests unitarios (con mock) para todas las validaciones
4. Escribe tests de integración para verificar que el stock se actualiza en la BD

---

**Ejercicio 3.3: Test de concurrencia**

Investiga cómo probar que la actualización de stock funciona correctamente cuando dos hilos intentan actualizarlo simultáneamente. ¿Qué mecanismo de la base de datos garantiza la consistencia?

---

## 19. Retos opcionales

### Reto 1: Integrar Flyway

En producción real no se usa `ddl-auto=create-drop`. Se usan herramientas de migración de base de datos. Investiga **Flyway** y:

1. Agrega la dependencia de Flyway al `pom.xml`
2. Crea un script `V1__Create_products_table.sql` en `src/main/resources/db/migration/`
3. Cambia `ddl-auto` a `validate` (solo valida, no crea)
4. Adapta los tests de integración para que sigan funcionando

---

### Reto 2: Cobertura de código con JaCoCo

Agrega el plugin **JaCoCo** al `pom.xml` para medir qué porcentaje del código está cubierto por tests.

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.12</version>
    <!-- configuración... -->
</plugin>
```

Ejecuta `mvn verify` y abre el reporte en `target/site/jacoco/index.html`.

Objetivo: lograr más del 80% de cobertura de código.

---

### Reto 3: GitHub Actions

Crea un archivo `.github/workflows/ci.yml` que ejecute automáticamente todos los tests cuando haces push al repositorio. El pipeline debe:

1. Usar Java 21
2. Ejecutar `mvn verify`
3. Publicar el reporte de tests como artefacto

---

### Reto 4: Tests de arquitectura con ArchUnit

**ArchUnit** permite escribir tests que verifican las reglas de arquitectura del código:

```java
@Test
void servicesShouldNotDependOnControllers() {
    noClasses()
        .that().resideInAPackage("..service..")
        .should().dependOnClassesThat()
        .resideInAPackage("..controller..")
        .check(importedClasses);
}
```

Instala ArchUnit y escribe reglas que garanticen:
- Los servicios no importan clases del controlador
- Los repositorios no importan clases del servicio
- Todas las clases de test tienen `@DisplayName`

---

## 20. Conclusión

### Lo que aprendiste

A lo largo de esta práctica, exploraste los tres niveles principales del testing moderno en Java:

| Nivel | Herramienta | Propósito |
|-------|-------------|-----------|
| Unitario | JUnit 5 + Mockito + AssertJ | Verificar lógica de negocio aislada |
| Capa Web | `@WebMvcTest` + MockMvc | Verificar HTTP, rutas y validación de beans |
| Integración | `@DataJpaTest` + `@SpringBootTest` | Verificar persistencia y consultas reales |
| Contenedores | Testcontainers | Garantizar reproducibilidad en cualquier entorno |

### El principio fundamental

> **Una prueba que no puede fallar no vale nada.**

Un buen test debe ser capaz de detectar cuando el código está roto. Antes de terminar cualquier prueba, pregúntate: ¿qué cambio en el código haría que este test fallara? Si no puedes responder, el test no está probando nada útil.

### La pirámide de testing en la práctica

La recomendación general es:
- **70% pruebas unitarias:** son baratas, rápidas y cubren la mayor parte de la lógica
- **20% pruebas de integración:** verifican que los componentes se integran correctamente
- **10% pruebas E2E/Testcontainers:** verifican el flujo completo del sistema

### Buenas prácticas a recordar

1. **Un test, una responsabilidad:** cada test debe verificar exactamente una cosa
2. **Nombres descriptivos:** el nombre del test debe describir qué falla cuando falla
3. **Independencia total:** cada test debe poder ejecutarse solo, en cualquier orden
4. **Datos propios:** cada test debe crear sus propios datos de prueba
5. **AssertJ sobre JUnit assertions:** los mensajes de error son más descriptivos
6. **Verificar el comportamiento, no la implementación:** no hagas un mock de todo

### Malas prácticas a evitar

1. **Tests que dependen de orden:** si el test B depende de que el test A corrió primero, hay un problema
2. **Mocks en exceso:** si mockeas hasta el `String`, no estás probando nada real
3. **`Thread.sleep()` en tests:** indica un test frágil; usa `awaitility` para esperas
4. **Ignorar tests fallidos con `@Disabled`:** arregla el test o elimínalo
5. **Tests sin aserciones:** un test que siempre pasa no agrega valor

### Próximos pasos

- Agrega los tests propuestos en los ejercicios
- Investiga BDD (Behavior-Driven Development) con Cucumber
- Explora pruebas de carga con JMeter o Gatling
- Lee sobre Contract Testing con Pact

---

*Documentación preparada para la asignatura de Quality Assurance — PUCMM*  
*Stack: Java 21 · Spring Boot 3.3 · JUnit 5 · AssertJ · Mockito · PostgreSQL · Testcontainers*
