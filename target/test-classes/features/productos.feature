# language: es
Característica: Gestión de Productos
  Como administrador del inventario
  Quiero gestionar productos a través de la API REST
  Para mantener el catálogo actualizado

  Escenario: Crear un producto exitosamente
    Dado que tengo los datos de un producto válido con nombre "Laptop Dell", precio "999.99" y stock 10
    Cuando envío la solicitud para crear el producto
    Entonces el sistema responde con estado 201
    Y el producto creado tiene nombre "Laptop Dell"
    Y el producto creado tiene precio "999.99"
    Y el producto creado tiene stock 10
    Y el indicador de bajo inventario es false

  Escenario: Crear un producto con bajo inventario
    Dado que tengo los datos de un producto válido con nombre "Cable USB", precio "9.99" y stock 3
    Cuando envío la solicitud para crear el producto
    Entonces el sistema responde con estado 201
    Y el indicador de bajo inventario es true

  Escenario: No se puede crear un producto con nombre vacío
    Dado que tengo los datos de un producto con nombre vacío, precio "100.00" y stock 5
    Cuando envío la solicitud para crear el producto
    Entonces el sistema responde con estado 400

  Escenario: No se puede crear un producto con precio negativo
    Dado que tengo los datos de un producto con nombre "Mouse", precio "-10.00" y stock 5
    Cuando envío la solicitud para crear el producto
    Entonces el sistema responde con estado 400

  Escenario: No se puede crear un producto con stock negativo
    Dado que tengo los datos de un producto con nombre "Teclado", precio "50.00" y stock -1
    Cuando envío la solicitud para crear el producto
    Entonces el sistema responde con estado 400

  Esquema del escenario: El umbral de bajo inventario es estrictamente menor a 5
    Dado que tengo los datos de un producto válido con nombre "Producto Test", precio "100.00" y stock <stock>
    Cuando envío la solicitud para crear el producto
    Entonces el sistema responde con estado 201
    Y el indicador de bajo inventario es <bajo_inventario>

    Ejemplos:
      | stock | bajo_inventario |
      | 0     | true            |
      | 4     | true            |
      | 5     | false           |
      | 10    | false           |

  Escenario: Obtener todos los productos
    Dado que existen 3 productos registrados en el sistema
    Cuando solicito la lista de todos los productos
    Entonces el sistema responde con estado 200
    Y la respuesta contiene 3 productos

  Escenario: Obtener un producto por ID existente
    Dado que existe un producto con ID 1, nombre "Monitor 4K", precio "350.00" y stock 8
    Cuando solicito el producto con ID 1
    Entonces el sistema responde con estado 200
    Y el producto retornado tiene nombre "Monitor 4K"

  Escenario: Producto no encontrado por ID
    Dado que no existe ningún producto con ID 999
    Cuando solicito el producto con ID 999
    Entonces el sistema responde con estado 404

  Escenario: Obtener productos con bajo inventario
    Dado que existen productos con bajo inventario en el sistema
    Cuando solicito los productos con bajo stock
    Entonces el sistema responde con estado 200
    Y todos los productos en la respuesta tienen stock menor a 5
