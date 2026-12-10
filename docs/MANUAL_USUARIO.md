# Manual de Usuario — Sistema de Gestión de Cafetería "Aroma & Código"

Este manual guía paso a paso a administradores, baristas y cajeros en la operación diaria del sistema web de la cafetería, el cambio dinámico de idioma y el uso del cliente REST independiente.

---

## 1. Inicio de Sesión y Registro de Personal

1. Abre tu navegador e ingresa a `http://localhost:8085/cafeteria-app/`.
2. En la pantalla **Iniciar Sesión**, introduce tu usuario y contraseña.
   - **Cuentas precargadas de prueba:**
     - Administrador: usuario `admin` | contraseña `password`
     - Barista: usuario `barista` | contraseña `password`
     - Cajero: usuario `cajero` | contraseña `password`
3. Si deseas crear una cuenta nueva de barista, haz clic en **"¿No tienes cuenta? Registra un barista"**, llena todos los campos (nombre, correo válido, teléfono de 8-20 caracteres, usuario y contraseña de al menos 6 caracteres) y presiona **Crear cuenta**.

---

## 2. Selector de Idioma (Internacionalización ES / EN)

En la esquina superior derecha de cualquier pantalla (incluido el inicio de sesión) se encuentra el selector **Idioma / Language**:

1. Despliega la lista y elige **Español** o **English**.
2. Haz clic en **Aplicar / Apply**.
3. Toda la interfaz (menú lateral, botones, etiquetas, encabezados de tabla y mensajes) se actualizará de inmediato y recordará tu idioma durante toda la sesión.

---

## 3. Módulo de Punto de Venta y Pedidos (`pos.xhtml`)

Permite registrar ventas con cálculo automático de descuentos, impuestos (IVA 16%), descuento de inventario y acumulación de puntos de fidelidad.

1. En la tarjeta **Nuevo Pedido**, elige un producto disponible del menú desplegable (verás su precio y stock actual).
2. Indica la **Cantidad** y, opcionalmente, **Notas de preparación** (por ejemplo: *"Leche de almendra, sin azúcar"*).
3. Haz clic en **Agregar al carrito**. Puedes añadir varios productos.
4. En la tarjeta **Carrito del Pedido**:
   - Selecciona un **Cliente** registrado (opcional) o deja *Cliente mostrador*.
   - Elige una **Promoción / Estrategia**:
     - `AUTO`: Aplica automáticamente 10% si el cliente es `FRECUENTE` o 20% si es `VIP`.
     - `HORA_FELIZ`: 15% de descuento únicamente en bebidas calientes o frías.
     - `COMBO`: 12% de descuento al llevar 3 o más artículos.
     - `FRECUENTE` / `VIP` / `NINGUNA`: Fuerza la promoción deseada.
   - Revisa la vista previa automática de **Subtotal**, **Descuento**, **IVA (16%)** y **Total a pagar**.
5. Haz clic en **Confirmar y Cobrar Pedido**. El sistema generará el folio único (`CAF-...`), descontará el stock automáticamente y sumará puntos de fidelidad al cliente.
6. En **Pedidos Recientes**, usa los botones de acción para avanzar cada orden:
   - **Preparar** (`EN_PREPARACION`)
   - **Completar** (`COMPLETADO`)
   - **Cancelar** (`CANCELADO` — restaura automáticamente el stock descontado).

---

## 4. Módulo de Catálogo de Productos (`productos.xhtml`)

1. **Crear producto:** Llena Código (ej. `CAF-015`), Nombre, Categoría, Precio mayor a cero, Stock inicial y Descripción, luego haz clic en **Guardar**.
2. **Filtrar por categoría:** Usa el selector superior y presiona **Filtrar**.
3. **Editar:** Haz clic en **Editar** sobre cualquier fila para cargar sus datos en el formulario superior y luego presiona **Actualizar**.
4. **Activar / Pausar:** Usa **Activar/Pausar** para habilitar o deshabilitar temporalmente un producto del Punto de Venta.
5. **Eliminar:** Haz clic en **Eliminar** y confirma el cuadro de diálogo.

---

## 5. Módulo de Control de Inventario de Insumos (`inventario.xhtml`)

Controla las materias primas (grano de café, leche, jarabes, vasos, etc.).

- **Banner de Alerta:** Si algún insumo tiene su stock actual menor o igual al stock mínimo, aparecerá un aviso amarillo en la parte superior y una insignia roja **`BAJO STOCK`** en su fila.
- **Registrar o editar insumo:** Utiliza el formulario izquierdo especificando unidad de medida (`GRAMOS`, `KILOGRAMOS`, `MILILITROS`, `LITROS`, `PIEZAS`), stock actual, stock mínimo, costo unitario y proveedor.
- **Movimientos rápidos (tarjeta derecha):** Selecciona el insumo, escribe la cantidad y haz clic en:
  - **Registrar Entrada (+):** Suma unidades al recibir un pedido de proveedor.
  - **Registrar Consumo (-):** Descuenta materia prima utilizada (valida que exista stock suficiente).

---

## 6. Módulo de Clientes y Fidelidad (`clientes.xhtml`)

1. Registra clientes con **Nombre**, **Correo electrónico válido**, **Teléfono** y nivel de **Membresía** (`REGULAR`, `FRECUENTE`, `VIP`).
2. Cada compra registrada en el Punto de Venta otorga **1 punto por cada $10 MXN** del total pagado.
3. Al alcanzar **100 puntos**, un cliente `REGULAR` asciende automáticamente a `FRECUENTE`; al llegar a **300 puntos**, asciende a `VIP`.

---

## 7. Módulo de Empleados y Baristas (`empleados.xhtml`)

1. Permite dar de alta nuevos usuarios con rol `ADMIN`, `BARISTA` o `CAJERO` y turno (`MATUTINO`, `VESPERTINO`, `MIXTO`).
2. Permite actualizar datos de contacto, rol y turno de empleados existentes o eliminar registros.

---

## 8. Módulo de Reportes (`reportes.xhtml`)

Presenta un resumen en tiempo real de la operación:
- **Tarjetas KPI:** Ingresos totales, pedidos registrados, ticket promedio, descuentos otorgados y productos disponibles.
- **Top 5 Productos Más Vendidos:** Ranking por unidades vendidas e ingresos generados.
- **Insumos que Requieren Reabastecimiento:** Listado prioritario de materias primas en nivel crítico.

---

## 9. Uso del Cliente REST Independiente (`rest-client/index.html`)

El proyecto incluye una aplicación web independiente que consume la API REST del servidor en tiempo real:

1. Asegura que el servidor Payara esté en ejecución (`http://localhost:8085/cafeteria-app/api`).
2. Abre `rest-client/index.html` en tu navegador (o ejecuta `python -m http.server 5500` dentro de `rest-client/` y entra a `http://localhost:5500`).
3. Verifica que la **URL Base API** apunte a `http://localhost:8085/cafeteria-app/api` y presiona **Conectar / Recargar**.
4. Desde el cliente REST podrás:
   - **Listar y filtrar productos** (`GET /api/productos`).
   - **Consultar el detalle JSON** de cualquier producto con **Ver detalle** (`GET /api/productos/{id}`).
   - **Registrar un producto nuevo** (`POST /api/productos`) o **editar uno existente** (`PUT /api/productos/{id}`).
   - **Eliminar un producto** (`DELETE /api/productos/{id}`).
   - **Enviar un pedido rápido** (`POST /api/pedidos`) y observar en vivo el código HTTP y la respuesta JSON en la consola integrada.
   - Cambiar el idioma de la interfaz del cliente REST entre **Español** e **English**.
